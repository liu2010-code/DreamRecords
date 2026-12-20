package com.example.examplemod.worldgen.dream;

import com.example.examplemod.DreamGate;
import static com.example.examplemod.DreamRecords.MODID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Geometry is emitted by the terrain generator. Only the chest's chunk owns this one-time encounter. */
public final class UndergroundFixtures extends Feature<NoneFeatureConfiguration> {
    public UndergroundFixtures() { super(NoneFeatureConfiguration.CODEC); }

    public static boolean reserved(BlockPos p) {
        return UndergroundSite.near(p.getX(),p.getZ()).reserves(p.getX(),p.getY(),p.getZ());
    }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level=context.level();
        if (!level.getLevel().dimension().equals(DreamGate.DREAM)) return false;
        var chunk=new ChunkPos(context.origin());
        var site=UndergroundSite.near(chunk.getMiddleBlockX(),chunk.getMiddleBlockZ());
        if(site.region==null) return false;
        var pos=new BlockPos(site.cx+1,site.region.level+1,site.cz-11);
        if(!chunk.equals(new ChunkPos(pos)) || !level.ensureCanWrite(pos) || !level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.above())) return false;
        var floor=level.getBlockState(pos.below());
        if (!floor.isFaceSturdy(level,pos.below(),net.minecraft.core.Direction.UP)) return false;
        // Skip clipped shelves or sites that abut an older chamber. Require an actual carved ceiling.
        var column=new DreamColumn(pos.getX(),pos.getZ(),level.getLevel().getChunkSource().randomState());
        if(column.cavern==null || !column.at(pos.getY()).isAir()) return false;
        level.setBlock(pos,Blocks.CHEST.defaultBlockState(),2);
        if (!(level.getBlockEntity(pos) instanceof ChestBlockEntity chest)) return false;
        chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(MODID,"chests/underground/"+site.region.key)),context.random().nextLong());
        chest.setChanged();
        inhabit(level,site);
        return true;
    }

    private static void inhabit(WorldGenLevel level,UndergroundSite site) {
        var r=site.region;
        boolean aquatic=r==UndergroundSite.Region.GROVE || r==UndergroundSite.Region.CLOUD;
        if(!aquatic && level.getDifficulty()==Difficulty.PEACEFUL && r!=UndergroundSite.Region.SKY) return;
        var pos=new BlockPos(site.cx+4,r.level+(r==UndergroundSite.Region.GROVE ? -5 : aquatic ? -3 : 1),site.cz+(aquatic ? 5 : -8));
        if(!level.ensureCanWrite(pos)) return;
        if(aquatic ? !level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER) : !level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.above())) return;
        Mob mob=switch(r){case CLOUD->EntityType.GLOW_SQUID.create(level.getLevel());case GROVE->EntityType.AXOLOTL.create(level.getLevel());case ICE->EntityType.STRAY.create(level.getLevel());case PORT->EntityType.HUSK.create(level.getLevel());case SKY->EntityType.ALLAY.create(level.getLevel());case RIFT->EntityType.WITHER_SKELETON.create(level.getLevel());};
        if(mob==null) return;
        mob.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);
        mob.finalizeSpawn(level,level.getCurrentDifficultyAt(pos),MobSpawnType.STRUCTURE,null);
        if(r==UndergroundSite.Region.ICE) mob.setItemSlot(EquipmentSlot.MAINHAND,Items.BOW.getDefaultInstance());
        if(r==UndergroundSite.Region.RIFT) mob.setItemSlot(EquipmentSlot.MAINHAND,Items.STONE_SWORD.getDefaultInstance());
        mob.setCustomName(Component.translatable("cavern."+MODID+"."+r.key));
        mob.setPersistenceRequired();level.addFreshEntity(mob);
    }
}
