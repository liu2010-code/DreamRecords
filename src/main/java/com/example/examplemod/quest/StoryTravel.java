package com.example.examplemod.quest;

import com.example.examplemod.DreamGate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

final class StoryTravel {
    static boolean travel(ServerPlayer p, Ledger book) {
        if (!book.done("M01")) return StoryJournal.tell(p,"请先向四处古迹中的一位讲述者问渡。");
        var source = p.serverLevel();
        boolean wake = source.dimension() == DreamGate.DREAM;
        if (wake && !book.done("M02")) return StoryJournal.tell(p,"循湿脚印系好三根缆绳，渡亭就能引你主动醒来。");
        if (!wake && source.dimension() != Level.OVERWORLD) return StoryJournal.tell(p,"渡牌只在两岸之间引路。");
        if (!p.onGround() || p.isPassenger() || p.isInWaterOrBubble() || p.isInLava() || p.isFallFlying())
            return StoryJournal.tell(p,"先在干燥地面站稳，再翻开渡牌。");
        var target = p.server.getLevel(wake ? Level.OVERWORLD : DreamGate.DREAM);
        if (target == null) return StoryJournal.tell(p,"渡牌另一端暂时没有应答。");
        BlockPos wanted;
        if (wake) wanted = book.tag.contains("shore") ? BlockPos.of(book.tag.getLong("shore")) : target.getSharedSpawnPos();
        else wanted = (book.done("M02") ? Place.LAMP : checkpoint(book)).point(target);
        var landing = landing(p,target,wanted);
        if (landing == null) return StoryJournal.tell(p,"落脚处已被挡住。清开渡口或稍后再试。");
        var departure = p.blockPosition();
        if (p.changeDimension(new DimensionTransition(target, landing, Vec3.ZERO, p.getYRot(), 0,
                DimensionTransition.PLACE_PORTAL_TICKET)) == null) return false;
        if (!wake) book.tag.putLong("shore",departure.asLong());
        p.fallDistance = 0;
        StoryJournal.tell(p,wake ? "你在来时的人间岸上醒来。" : book.choice("M15","plan").equals("e1") && book.done("M15")
                ? "旧渡回忆 · 窗里透出第一缕早光。" : "湿脚印一路通向渡亭。");
        StoryJournal.open(p);
        return true;
    }

    private static Place checkpoint(Ledger book) {
        String step = book.tag.getString("M02");
        return switch (step) {
            case "back" -> Place.ROPE2;
            case "second" -> Place.ROPE1;
            default -> Place.LANDING;
        };
    }

    static boolean resume(ServerPlayer p, Ledger b) {
        if (!p.isAlive() || p.isSpectator() || !Place.LAMP.near(p) || !b.tag.contains("dreamCheckpoint")) return false;
        Place site = savedPlace(b,"dreamCheckpoint");
        if (site == null || site.isDock()) return false;
        return moveTo(p,site);
    }

    static Place savedPlace(Ledger b, String key) {
        String name = b.tag.getString(key);
        for (Place place : Place.values()) if (place.name().equals(name) && place.anchor == null) return place;
        return null;
    }

    static boolean moveTo(ServerPlayer p, Place site) {
        var level = p.serverLevel();
        level.getChunk(new BlockPos(site.x,0,site.z));
        var to = landing(p,level,site.point(level));
        if (to == null) return StoryJournal.tell(p,"水路暂时不通，落脚处需要清理。");
        p.teleportTo(to.x,to.y,to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.fallDistance = 0;
        return true;
    }

    static Vec3 landing(ServerPlayer p, ServerLevel level, BlockPos wanted) {
        if (!level.getWorldBorder().isWithinBounds(wanted)) wanted = level.getWorldBorder().clampToBounds(wanted.getX(), wanted.getY(), wanted.getZ());
        for (BlockPos column : BlockPos.spiralAround(wanted, 8, Direction.EAST, Direction.SOUTH)) {
            if (!level.getWorldBorder().isWithinBounds(column)) continue;
            level.getChunk(column);
            for (int offset : HEIGHTS) {
                var pos = column.above(offset);
                if (safe(p,level,pos)) return Vec3.atBottomCenterOf(pos);
            }
            var ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,column);
            if (safe(p,level,ground)) return Vec3.atBottomCenterOf(ground);
        }
        return null;
    }
    private static final int[] HEIGHTS = {0, 1, -1, 2, -2, 3, -3};
    private static boolean safe(ServerPlayer p, ServerLevel level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos.above()) || !level.getBlockState(pos.below()).isFaceSturdy(level,pos.below(),Direction.UP)) return false;
        var box = p.getBoundingBox().move(Vec3.atBottomCenterOf(pos).subtract(p.position()));
        return level.noCollision(p,box) && !level.containsAnyLiquid(box)
                && !level.getBlockState(pos).is(net.minecraft.tags.BlockTags.FIRE)
                && !level.getBlockState(pos.below()).is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK)
                && !level.getBlockState(pos.below()).is(net.minecraft.world.level.block.Blocks.CAMPFIRE)
                && !level.getBlockState(pos.below()).is(net.minecraft.world.level.block.Blocks.SOUL_CAMPFIRE);
    }
}

