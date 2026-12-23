package com.example.examplemod.arts;

import com.example.examplemod.cultivation.RealmPower;

import com.example.examplemod.cultivation.RealmRules;

import static com.example.examplemod.DreamRecords.MODID;
import static net.minecraft.commands.Commands.literal;
import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.heritage.Journal;
import com.example.examplemod.quest.ArtCommission;
import com.example.examplemod.sect.SectRecords;
import com.example.examplemod.technique.Technique;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = MODID)
public final class Formations {
    enum Mode { ATTACK, GUARD, GATHER, LINK, TRAVEL, SCHOOL }
    @SubscribeEvent public static void commands(RegisterCommandsEvent e) {
        var root = literal("zhen");
        for (var mode : Mode.values()) root.then(literal(mode.name().toLowerCase(java.util.Locale.ROOT))
                .executes(c -> activate(c.getSource().getPlayerOrException(), mode) ? 1 : 0));
        e.getDispatcher().register(root);
    }

    static boolean activate(ServerPlayer p, Mode mode) {
        var level = p.serverLevel();
        var pos = p.blockPosition().below();
        if (!p.isAlive() || p.isSpectator() || !p.getMainHandItem().is(Arts.mineral("ward_array"))
                || !level.getBlockState(pos).is(Blocks.LODESTONE)) return Arts.tell(p, "请站在磁石上，主手持镇潮阵盘。");
        var pages = Journal.pages(p);
        String dim = level.dimension().location().toString();
        if (mode == Mode.LINK || mode == Mode.TRAVEL) {
            if (Cultivation.get(p).rank().index() < 1) return Arts.tell(p, "传送阵需要炼气中期。");
            var pair = pages.getCompound("ArrayGates");
            if (mode == Mode.LINK) {
                if (!dim.equals(pair.getString("dim")) || pair.contains("b")) {
                    pair = new CompoundTag();
                    pair.putString("dim", dim);
                    pair.putLong("a", pos.asLong());
                } else {
                    if (pair.getLong("a") == pos.asLong()) return Arts.tell(p, "请到另一块磁石登记终点。");
                    pair.putLong("b", pos.asLong());
                }
                pages.put("ArrayGates", pair);
                Arts.tell(p, pair.contains("b") ? "两端阵基已连接。" : "起点已登记。");
                return true;
            }
            if (!dim.equals(pair.getString("dim")) || !pair.contains("b")
                    || pos.asLong() != pair.getLong("a") && pos.asLong() != pair.getLong("b"))
                return Arts.tell(p, "请先连接当前维度的两端阵基。");
            var dest = BlockPos.of(pair.getLong(pos.asLong() == pair.getLong("a") ? "b" : "a"));
            if (!level.getWorldBorder().isWithinBounds(dest) || !level.getBlockState(dest).is(Blocks.LODESTONE))
                return Arts.tell(p, "目标阵基失效。");
            var feet = dest.above().getBottomCenter();
            var box = p.getBoundingBox().move(feet.subtract(p.position()));
            if (!level.noCollision(p, box) || level.containsAnyLiquid(box) || !level.getBlockState(dest.above()).isAir()
                    || !level.getBlockState(dest.above(2)).isAir()) return Arts.tell(p, "目标落点被占用。");
            if (!Cultivation.spendQi(p, 6 - Arts.affinity(p, Technique.Category.ARRAY))) return Arts.tell(p, "灵气不足。");
            p.teleportTo(feet.x, feet.y, feet.z);
            p.fallDistance = 0;
        } else {
            if (mode == Mode.SCHOOL) {
                if (SectRecords.school(p).isEmpty()) return Arts.tell(p, "先正式拜师，再布置宗门共修阵。");
                if (Abodes.foreign(p, pos) || !level.mayInteract(p, pos)) return Arts.tell(p, "此处不能布置宗门共修阵。");
                if (VeinFields.strongest(level, pos, null) == null) return Arts.tell(p, "共修阵需要有效的天然灵脉。");
            }
            int power = 1 + Cultivation.get(p).rank().realm().ordinal() + Arts.affinity(p, Technique.Category.ARRAY);
            if (!Cultivation.spendQi(p, 8)) return Arts.tell(p, "布阵需要八点灵气。");
            var array = new CompoundTag();
            array.putString("dim", dim);
            array.putString("mode", mode.name());
            if (mode == Mode.SCHOOL) {
                array.putUUID("builder", p.getUUID());
                array.putString("school", SectRecords.school(p));
                Arts.tell(p, "共修阵已登记。阵主在场时，同门落地潜行可共修，每人每次消耗 1 储量。");
            }
            array.putLong("center", pos.asLong());
            int duration = com.example.examplemod.mineral.OreQuality.effective(p.getMainHandItem(), 2400);
            array.putLong("until", level.getGameTime() + duration);
            array.putInt("power", power);
            pages.put("FieldArray", array);
            if (mode == Mode.GATHER && VeinFields.strongest(level, pos, null) != null)
                Arts.tell(p, "聚灵阵已接入灵脉，阵内落地潜行时每两秒强化一次，每次消耗 1 储量。用 /lingmai 查看余量。");
            Arts.tell(p, "阵法已启动，在阵基周围生效 " + duration / 20 + " 秒。");
        }
        ArtCommission.FORMATION.complete(p);
        return true;
    }

    @SubscribeEvent public static void tick(PlayerTickEvent.Post e) {
        // Use a shared clock so overlapping arrays cannot charge a member at different login offsets.
        if (e.getEntity() instanceof ServerPlayer p && p.serverLevel().getGameTime() % 40 == 0) pulse(p);
    }

    /** A teammate's resistance buff is not proof of operating the field. */
    public static boolean guarding(ServerPlayer p, BlockPos center) {
        var f = Journal.pages(p).getCompound("FieldArray");
        var level = p.serverLevel();
        return Mode.GUARD.name().equals(f.getString("mode")) && f.getLong("center") == center.asLong()
                && level.dimension().location().toString().equals(f.getString("dim"))
                && level.getGameTime() < f.getLong("until") && area(center, f.getInt("power")).contains(p.position())
                && level.hasChunkAt(center) && level.getBlockState(center).is(Blocks.LODESTONE);
    }

    private static AABB area(BlockPos center, int power) { return new AABB(center).inflate(4 + power); }

    static boolean hasPersonalGather(ServerPlayer p) {
        var f = Journal.pages(p).getCompound("FieldArray");
        var level = p.serverLevel();
        if (!Mode.GATHER.name().equals(f.getString("mode")) || level.getGameTime() >= f.getLong("until")
                || !level.dimension().location().toString().equals(f.getString("dim"))) return false;
        var center = BlockPos.of(f.getLong("center"));
        return area(center, f.getInt("power")).contains(p.position()) && level.hasChunkAt(center)
                && level.getBlockState(center).is(Blocks.LODESTONE);
    }

    static void pulse(ServerPlayer p) {
        var pages = Journal.pages(p);
        if (!pages.contains("FieldArray") || !p.isAlive() || p.isSpectator()) return;
        var field = pages.getCompound("FieldArray");
        var level = p.serverLevel();
        if (level.getGameTime() >= field.getLong("until")) { pages.remove("FieldArray"); return; }
        if (!level.dimension().location().toString().equals(field.getString("dim"))) return;
        var center = BlockPos.of(field.getLong("center"));
        if (!level.hasChunkAt(center)) return;
        if (!level.getBlockState(center).is(Blocks.LODESTONE)) { pages.remove("FieldArray"); return; }
        int power = field.getInt("power");
        var area = area(center, power);
        level.sendParticles(ParticleTypes.ENCHANT, center.getX()+.5, center.getY()+1.1, center.getZ()+.5, 12, 1,.25,1,.1);
        switch (field.getString("mode")) {
            case "ATTACK" -> {
                for (var mob : level.getEntitiesOfClass(Mob.class, area, m -> m instanceof Enemy && !p.isAlliedTo(m) && RealmRules.tier(m) <= RealmRules.tier(p)))
                    mob.hurt(p.damageSources().indirectMagic(p,p), RealmPower.power(p, 2 + power));
            }
            case "GUARD" -> {
                for (var ally : level.getPlayers(a -> area.contains(a.position()) && (a == p || a.isAlliedTo(p))))
                    RealmRules.guard(ally, 60, RealmRules.tier(p));
            }
            case "SCHOOL" -> {
                String school = field.getString("school");
                if (!field.hasUUID("builder") || !field.getUUID("builder").equals(p.getUUID())
                        || school.isEmpty() || !school.equals(SectRecords.school(p)) || Abodes.foreign(p, center)) {
                    pages.remove("FieldArray");
                    return;
                }
                if (!area.contains(p.position())) return;
                for (var member : level.getPlayers(a -> a.isAlive() && !a.isSpectator() && a.onGround()
                        && a.isShiftKeyDown() && area.contains(a.position()) && school.equals(SectRecords.school(a)))) {
                    var extra = VeinPractice.sharedPulse(member, center);
                    if (extra == null) continue;
                    Cultivation.restoreQi(member, extra.qi());
                    Cultivation.awardExperience(member, extra.xp());
                }
            }
            case "GATHER" -> {
                if (area.contains(p.position()) && p.isShiftKeyDown() && p.onGround()) {
                    var extra = VeinPractice.gather(p, center);
                    if (extra == null) return; // already pulsed for this player this tick
                    Cultivation.restoreQi(p, power + extra.qi());
                    Cultivation.awardExperience(p, power + extra.xp());
                }
            }
        }
    }
}
