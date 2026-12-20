package com.example.examplemod.worldgen;

import java.nio.file.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Isolated dedicated-server smoke test; excluded from production source sets. */
@EventBusSubscriber(modid = "dreamingofvisitingcoraltrees")
public final class GuandiQA {
    static boolean done;
    @SubscribeEvent public static void test(ServerTickEvent.Post event) throws Exception {
        if (done) return;
        done = true;
        var server = event.getServer();
        var level = server.overworld();
        var result = new StringBuilder();
        try {
            var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
            var holder = registry.getHolderOrThrow(ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.parse("dreamingofvisitingcoraltrees:guandi_temple")));
            var generator = level.getChunkSource().getGenerator();
            System.out.println("GUANDI_QA locating natural structure seed=" + level.getSeed());
            var found = generator.findNearestMapStructure(level, HolderSet.direct(holder), new BlockPos(2720, 80, 3120), 60, false);
            if (found == null) throw new AssertionError("No natural Guandi start within search radius");
            var startChunk = new ChunkPos(found.getFirst());
            var start = level.getChunk(startChunk.x, startChunk.z).getStartForStructure(holder.value());
            if (start == null || !start.isValid()) throw new AssertionError("Missing natural start");
            var box = start.getBoundingBox();
            if (box.getXSpan() != 160 || box.getZSpan() != 160) throw new AssertionError("Expected compact precinct");
            int x = box.minX(), z = box.minZ();
            int grade = start.getPieces().getFirst().createTag(new net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext(
                    level.getServer().getResourceManager(), level.registryAccess(), level.getStructureManager())).getInt("Grade");
            System.out.println("GUANDI_QA found " + new BlockPos(x, grade, z));
            // Visit every chunk, including all four extreme corners (reference radius regression).
            for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++)
                for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++) level.getChunk(cx, cz);
            int expected = 0, missing = 0, protectedBlocks = 0;
            // The existing foreign-block guard deliberately preserves pumpkin patch columns.
            var pumpkinColumns = new java.util.HashSet<Long>();
            for (int px = x; px <= box.maxX(); px++) for (int pz = z; pz <= box.maxZ(); pz++) {
                for (int py = grade - 12; py <= grade; py++) {
                    if (level.getBlockState(new BlockPos(px, py, pz)).is(Blocks.PUMPKIN)) {
                        pumpkinColumns.add(ChunkPos.asLong(px, pz));
                        break;
                    }
                }
            }
            var examples = new StringBuilder();
            for (int tz = 0; tz < 5; tz++) for (int tx = 0; tx < 5; tx++) {
                var template = level.getStructureManager().get(ResourceLocation.parse("dreamingofvisitingcoraltrees:compact/guandi/"+tx+"_"+tz)).orElseThrow();
                var data = template.save(new net.minecraft.nbt.CompoundTag());
                var palette = data.getList("palette", 10);
                for (var item : data.getList("blocks", 10)) {
                    var block = (net.minecraft.nbt.CompoundTag)item;
                    var pos = block.getList("pos", 3);
                    var at = new BlockPos(x+tx*32+pos.getInt(0), grade+pos.getInt(1), z+tz*32+pos.getInt(2));
                    var id = palette.getCompound(block.getInt("state")).getString("Name");
                    var wanted = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
                    expected++;
                    if (!level.getBlockState(at).is(wanted)) {
                        if (pumpkinColumns.contains(ChunkPos.asLong(at.getX(), at.getZ()))) { protectedBlocks++; continue; }
                        if (missing < 12) examples.append(at).append(" expected=").append(id).append(" actual=").append(level.getBlockState(at)).append(';');
                        missing++;
                    }
                }
            }
            result.append("Template block census: ").append(expected-missing-protectedBlocks).append('/').append(expected).append("; retained pumpkin-column blocks=").append(protectedBlocks).append("; unexpected mismatches=").append(missing).append(" ").append(examples).append('\n');
            if (missing != 0) throw new AssertionError("Incomplete natural template: " + missing + " mismatches");
            var engine = level.getChunkSource().getLightEngine();
            var lighting = new java.util.ArrayList<java.util.concurrent.CompletableFuture<?>>();
            for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++)
                for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++) lighting.add(engine.waitForPendingTasks(cx, cz));
            var settled = java.util.concurrent.CompletableFuture.allOf(lighting.toArray(java.util.concurrent.CompletableFuture[]::new));
            server.managedBlock(() -> { engine.tryScheduleUpdate(); return settled.isDone(); });
            int torches = 0, lit = 0;
            for (int dz = 3; dz < 160; dz += 6) for (int dx = 3; dx < 160; dx += 6) {
                for (int dy = 1; dy <= SiteScale.GUANDI.length(73); dy++) {
                    var at = new BlockPos(x+dx, grade+dy, z+dz);
                    if (level.getBlockState(at).is(Blocks.TORCH)) {
                        torches++;
                        if (level.getBrightness(LightLayer.BLOCK, at.above()) > 0) lit++;
                    }
                }
            }
            if (torches < 100 || lit < 100) throw new AssertionError("Missing effective illumination "+lit+"/"+torches);
            result.append("PASS torches=").append(torches).append(" with blockLight above > 0: ").append(lit).append('\n');
            int walkable = 0, dark = 0, minimum = 15;
            for (int dz = 0; dz < 160; dz++) for (int dx = 0; dx < 160; dx++) {
                var feet = new BlockPos(x+dx, grade+SiteScale.GUANDI.length(3)+1, z+dz);
                var at = level.getBlockState(feet);
                var floor = level.getBlockState(feet.below());
                if (!floor.is(Blocks.SMOOTH_STONE) && !floor.is(Blocks.POLISHED_ANDESITE)
                        && !floor.is(Blocks.STONE_BRICKS) && !floor.is(Blocks.DARK_OAK_PLANKS)) continue;
                if ((!at.isAir() && !at.is(Blocks.TORCH)) || !level.getBlockState(feet.above()).isAir()
                        || !level.getBlockState(feet.below()).isFaceSturdy(level, feet.below(), Direction.UP)) continue;
                int light = level.getBrightness(LightLayer.BLOCK, feet.above());
                walkable++; minimum = Math.min(minimum, light); if(light==0)dark++;
            }
            result.append("Main floor eye-height blockLight census: cells=").append(walkable).append(" min=").append(minimum).append(" zero=").append(dark).append('\n');
            if (dark > 0) throw new AssertionError("Unlit main-floor cells: " + dark);
            int[][] signs = {{117,40,64},{117,19,153},{117,15,210},{208,26,78},{204,23,124},{200,15,210},{117,2,269}};
            for (int[] s : signs) {
                var p = new BlockPos(x+SiteScale.GUANDI.cell(s[0]), grade+SiteScale.GUANDI.length(s[1]), z+SiteScale.GUANDI.cell(s[2]));
                if (!(level.getBlockEntity(p) instanceof SignBlockEntity sign)
                        || sign.getFrontText().getMessage(1, false).getString().isBlank()) throw new AssertionError("Missing sign at " + p);
            }
            // Place a foreign block entity and verify neither landscaping nor template replaces it.
            var protectedPos = new BlockPos(x+120, grade+1, z+120);
            level.setBlockAndUpdate(protectedPos, Blocks.CHEST.defaultBlockState());
            var cp = new ChunkPos(protectedPos);
            var clip = new BoundingBox(cp.getMinBlockX(), level.getMinBuildHeight(), cp.getMinBlockZ(),
                    cp.getMaxBlockX(), level.getMaxBuildHeight()-1, cp.getMaxBlockZ());
            start.getPieces().getFirst().postProcess(level, level.structureManager(), generator, level.random, clip, cp, BlockPos.ZERO);
            if (!level.getBlockState(protectedPos).is(Blocks.CHEST) || level.getBlockEntity(protectedPos) == null)
                throw new AssertionError("Foreign chest overwritten");
            result.append("PASS seed=").append(level.getSeed()).append(" start=").append(startChunk)
                    .append(" origin=").append(new BlockPos(x, grade, z)).append("; 100 chunks, seven signs, chest protection.\n");
            // Save/reload codec and piece data use the same serializer as chunk storage.
            var context = new net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext(
                    server.getResourceManager(), level.registryAccess(), level.getStructureManager());
            var copy = new GuandiPiece(start.getPieces().getFirst().createTag(context));
            if (!copy.getBoundingBox().equals(box)) throw new AssertionError("Piece bounds not preserved");
            result.append("PASS piece NBT round-trip.\n");
            // Synthetic steep mountain in this disposable world: carve a chamber, retain roof.
            int sx = x + 16, sz = z + 16;
            var mountainChunk = new ChunkPos(new BlockPos(sx, grade, sz));
            for (int mz = sz; mz < sz+16; mz++) for (int mx = sx; mx < sx+16; mx++)
                for (int my = grade-4; my <= grade+110; my++) level.setBlock(new BlockPos(mx,my,mz), Blocks.STONE.defaultBlockState(), 2);
            var mountainClip = new BoundingBox(sx, level.getMinBuildHeight(), sz, sx+15, level.getMaxBuildHeight()-1, sz+15);
            copy.postProcess(level, level.structureManager(), generator, level.random, mountainClip, mountainChunk, BlockPos.ZERO);
            if (!level.getBlockState(new BlockPos(sx+8, grade+SiteScale.GUANDI.length(76), sz+8)).isAir()) throw new AssertionError("Cavern not excavated");
            if (!level.getBlockState(new BlockPos(sx+8, grade+SiteScale.GUANDI.length(100), sz+8)).is(Blocks.STONE)) throw new AssertionError("Mountain roof removed");
            if (!level.getBlockState(new BlockPos(sx+8, grade-1, sz+8)).blocksMotion()) throw new AssertionError("Missing foundation");
            result.append("PASS synthetic mountain cavern, retained roof and solid foundation.\n");
        } catch (Throwable t) { result.append("FAIL ").append(t); t.printStackTrace(); }
        finally { Files.writeString(Path.of("result.txt"), result); server.halt(false); }
    }
}
