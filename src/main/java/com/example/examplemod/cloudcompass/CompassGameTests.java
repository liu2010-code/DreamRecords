package com.example.examplemod.cloudcompass;

import static com.example.examplemod.DreamRecords.*;
import static com.example.examplemod.cloudcompass.CompassSite.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.*;
import net.neoforged.neoforge.gametest.*;

import java.util.List;
import java.util.UUID;

@GameTestHolder(MODID)
@PrefixGameTestTemplate(false)
public final class CompassGameTests {
    private static ServerPlayer visitor(GameTestHelper h, BlockPos foot) {
        var p = com.example.examplemod.gametest.GameTestPlayers.join(h);
        p.setItemInHand(InteractionHand.MAIN_HAND, CLOUD_COMPASS.toStack());
        p.moveTo(foot.getX() + .5, foot.getY(), foot.getZ() + .5);
        p.setNoGravity(true);
        return p;
    }

    private static CompassMenu open(ServerPlayer p) {
        CLOUD_COMPASS.get().use(p.level(), p, InteractionHand.MAIN_HAND);
        return (CompassMenu) p.containerMenu;
    }

    @GameTest(templateNamespace = "minecraft", template = "empty")
    public static void cloudCompassRecipeAndSites(GameTestHelper h) {
        var l = h.getLevel();
        var items =
                List.of(
                        Items.GOLD_INGOT,
                        Items.AMETHYST_SHARD,
                        Items.GOLD_INGOT,
                        Items.AMETHYST_SHARD,
                        Items.ENDER_EYE,
                        Items.AMETHYST_SHARD,
                        Items.GOLD_INGOT,
                        Items.DIAMOND,
                        Items.GOLD_INGOT);
        var input = CraftingInput.of(3, 3, items.stream().map(ItemStack::new).toList());
        var recipe =
                l.getRecipeManager()
                        .getRecipeFor(RecipeType.CRAFTING, input, l)
                        .orElseThrow()
                        .value();
        h.assertTrue(
                recipe.assemble(input, l.registryAccess()).is(CLOUD_COMPASS.get()),
                "The exact 3x3 recipe must craft the compass");
        for (var site : ALL)
            h.assertTrue(
                    l.registryAccess()
                            .registryOrThrow(Registries.STRUCTURE)
                            .getHolder(site.key)
                            .isPresent(),
                    site.path);
        h.succeed();
    }

    @GameTest(templateNamespace = "minecraft", template = "empty")
    public static void cloudCompassIndividualSave(GameTestHelper h) {
        var l = h.getLevel();
        var data = CompassData.get(l);
        var id = UUID.randomUUID();
        var other = UUID.randomUUID();
        var a = new ChunkPos(-3, 5);
        var b = new ChunkPos(-5, 2);
        var foot = a.getMiddleBlockPosition(71);
        for (var site : ALL) {
            data.target(id, site, a);
            h.assertTrue(!data.visited(id, site, a), "Scan cannot unlock a site");
            data.visit(id, site, a, foot);
            data.visit(id, site, b, b.getMiddleBlockPosition(65));
        }
        data.select(id, CAOAN);
        data.cooldown(id, "Leap", 50, 75);
        var copy =
                CompassData.load(
                        data.save(new CompoundTag(), l.registryAccess()), l.registryAccess());
        for (var site : ALL) {
            h.assertTrue(
                    a.equals(copy.target(id, site))
                            && foot.equals(copy.nearestAnchor(id, site, foot)),
                    "Nearest personal anchor must survive serialization");
            h.assertTrue(
                    !copy.visited(other, site, a) && copy.nearestAnchor(other, site, foot) == null,
                    "Other players remain locked");
        }
        h.assertTrue(
                copy.selected(id) == CAOAN && copy.seconds(id, "Leap", 70) == 74,
                "Settings and cooldown must survive reload");
        h.succeed();
    }

    @GameTest(
            templateNamespace = "minecraft",
            template = "ling_grove",
            batch = "compass_leap",
            timeoutTicks = 240)
    public static void cloudCompassLeap(GameTestHelper h) {
        var l = h.getLevel();
        var foot = h.absolutePos(new BlockPos(4, 5, 4));
        var p = visitor(h, foot);
        var data = CompassData.get(l);
        var id = p.getUUID();
        var target = new ChunkPos(foot.offset(5300, 0, 0));
        data.target(id, GUANDI, target);
        var trip = CompassTravel.plan(p, data, GUANDI, false);
        h.assertTrue(
                trip != null && trip.length() == 2500 && trip.price() == 5,
                "Long leap capped and priced");
        p.getInventory().add(new ItemStack(LING_STONE_ITEM.get(), 13));
        p.getInventory().add(new ItemStack(RAW_LING_STONE_ITEM.get(), 7));
        var menu = open(p);
        menu.clickMenuButton(p, 2 * ALL.length);
        h.assertTrue(
                !menu.loading && CompassTravel.energy(p) == 0, "Ordinary and raw spirit stones cannot power a leap");
        var chunk = new ChunkPos(trip.endpoint());
        var dest = chunk.getMiddleBlockPosition(foot.getY());
        // Flat test worlds have no normal terrain at this location. Give this chunk a safe surface.
        for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++)
            for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++)
                l.setBlockAndUpdate(
                        new BlockPos(x, dest.getY() - 1, z), Blocks.STONE.defaultBlockState());
        p.getInventory().add(new ItemStack(SPATIAL_SPIRIT_STONE.get(), 13));
        h.startSequence().thenIdle(4).thenExecute(
                () -> {
                    menu.clickMenuButton(p, 2 * ALL.length);
                    menu.clickMenuButton(p, 2 * ALL.length);
                }).thenWaitUntil(() -> h.assertTrue(!menu.loading, "Waiting for the first landing chunk"))
                .thenExecute(
                () -> {
                    h.assertTrue(
                            CompassTravel.energy(p) == 8 && p.containerMenu != menu,
                            "Exactly one successful leap charged five stones");
                    h.assertTrue(
                            !data.visited(id, GUANDI, target)
                                    && data.seconds(id, "Leap", l.getGameTime()) > 0,
                            "Leaping must not unlock recall");
                    var next = CompassTravel.plan(p, data, GUANDI, false);
                    h.assertTrue(
                            next != null && next.length() < 2500 && next.length() > 2300,
                            "Next leap leaves a walking trail");
                    var remaining =
                            CompassTravel.distance(
                                            p.getX(),
                                            p.getZ(),
                                            target.getMiddleBlockX(),
                                            target.getMiddleBlockZ())
                                    - next.length();
                    h.assertTrue(
                            Math.abs(remaining - 400) < .01,
                            "Preserve configured walking distance");
                    var again = open(p);
                    again.clickMenuButton(p, 2 * ALL.length);
                    h.assertTrue(
                            !again.loading && CompassTravel.energy(p) == 8,
                            "Cooldown must prevent a second debit");
                    var nextChunk = new ChunkPos(next.endpoint());
                    for (int x = nextChunk.getMinBlockX(); x <= nextChunk.getMaxBlockX(); x++)
                        for (int z = nextChunk.getMinBlockZ(); z <= nextChunk.getMaxBlockZ(); z++)
                            l.setBlockAndUpdate(
                                    new BlockPos(x, foot.getY() - 1, z),
                                    Blocks.STONE.defaultBlockState());
                    data.cooldown(id, "Leap", l.getGameTime(), 0);
                    h.runAfterDelay(4, () -> again.clickMenuButton(p, 2 * ALL.length));
                });
        h.succeedWhen(
                () -> {
                    h.assertTrue(
                            CompassTravel.energy(p) == 3,
                            "Two successful leaps consume the distance-based price each time");
                    h.assertTrue(
                            p.getInventory().countItem(LING_STONE_ITEM.get()) == 13
                                    && p.getInventory().countItem(RAW_LING_STONE_ITEM.get()) == 7,
                            "Leaps must only consume spatial spirit stones");
                    h.assertTrue(
                            CompassTravel.plan(p, data, GUANDI, false) == null,
                            "Final walking distance remains");
                });
    }

    @GameTest(
            templateNamespace = "minecraft",
            template = "ling_grove",
            batch = "compass_recall",
            timeoutTicks = 200)
    public static void cloudCompassVisitAndRecall(GameTestHelper h) {
        var l = h.getLevel();
        var foot = h.absolutePos(new BlockPos(7, 4, 7));
        var chunk = l.getChunkAt(foot);
        var startPos = chunk.getPos();
        var tag = new CompoundTag();
        int x = foot.getX() - 40, z = foot.getZ() - 40, y = foot.getY() - 1;
        tag.putIntArray("BB", new int[] {x, y, z, x + 159, y + 44, z + 150});
        tag.putInt("O", -1);
        var type =
                BuiltInRegistries.STRUCTURE_PIECE.get(
                        ResourceLocation.fromNamespaceAndPath(MODID, "kaiyuan_precinct"));
        var piece = type.load(StructurePieceSerializationContext.fromLevel(l), tag);
        var structure =
                l.registryAccess().registryOrThrow(Registries.STRUCTURE).getOrThrow(KAIYUAN.key);
        var start = new StructureStart(structure, startPos, 0, new PiecesContainer(List.of(piece)));
        chunk.setStartForStructure(structure, start);
        chunk.addReferenceForStructure(structure, startPos.toLong());
        for (int dx = -2; dx <= 2; dx++)
            for (int dz = -2; dz <= 2; dz++) {
                var at = foot.offset(dx, 0, dz);
                l.setBlockAndUpdate(at.below(), Blocks.STONE.defaultBlockState());
                l.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
                l.setBlockAndUpdate(at.above(), Blocks.AIR.defaultBlockState());
            }
        var p = visitor(h, foot);
        p.setNoGravity(false);
        p.setOnGround(true);
        var data = CompassData.get(l);
        data.select(p.getUUID(), KAIYUAN);
        h.assertTrue(
                CompassExploration.at(l, KAIYUAN, foot).isValid(), "Real piece/reference required");
        h.assertTrue(
                !((CompassFootprint) piece).containsCompassVisitor(foot.above(20)),
                "Air above site is outside the exploration footprint");
        h.assertTrue(CompassTravel.safe(l, p, foot), "Courtyard floor is safe");
        l.setBlockAndUpdate(foot.below(), Blocks.MAGMA_BLOCK.defaultBlockState());
        h.assertTrue(!CompassTravel.safe(l, p, foot), "Magma must fail safety check");
        l.setBlockAndUpdate(foot.below(), Blocks.STONE.defaultBlockState());
        h.runAfterDelay(
                26,
                () -> {
                    h.assertTrue(
                            data.visited(p.getUUID(), KAIYUAN, startPos),
                            "Standing inside the real footprint must unlock this instance");
                    p.moveTo(foot.getX() + 20.5, foot.getY(), foot.getZ() + .5);
                    p.getInventory().add(new ItemStack(SPATIAL_SPIRIT_STONE.get(), 3));
                    var m = open(p);
                    m.clickMenuButton(p, 3 * ALL.length + KAIYUAN.ordinal());
                    m.clickMenuButton(p, 3 * ALL.length + KAIYUAN.ordinal());
                });
        h.runAfterDelay(
                48,
                () -> {
                    h.assertTrue(
                            CompassTravel.energy(p) == 2 && p.blockPosition().equals(foot),
                            "Recall must use validated anchor and charge once");
                    chunk.getReferencesForStructure(structure).remove(startPos.toLong());
                    chunk.setStartForStructure(structure, StructureStart.INVALID_START);
                    data.cooldown(p.getUUID(), "Recall", l.getGameTime(), 0);
                    p.moveTo(foot.getX() + 20.5, foot.getY(), foot.getZ() + .5);
                    var blocked = open(p);
                    blocked.clickMenuButton(p, 3 * ALL.length + KAIYUAN.ordinal());
                });
        h.runAfterDelay(
                70,
                () -> {
                    h.assertTrue(
                            CompassTravel.energy(p) == 2 && !p.blockPosition().equals(foot),
                            "Invalidated return anchor must cancel without payment");
                    h.succeed();
                });
    }
}
