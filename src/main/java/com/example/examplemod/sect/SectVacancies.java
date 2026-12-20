package com.example.examplemod.sect;

import static com.example.examplemod.DreamRecords.MODID;
import com.example.examplemod.DreamGate;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.HashMap;
import java.util.Map;

/** Only a death at an assigned office schedules a successor. Unloading a resident never creates a vacancy. */
@EventBusSubscriber(modid = MODID)
public final class SectVacancies extends SavedData {
    private record Post(Sect sect, Sect.Office office) {
        String key() { return sect.id + "/" + office.id; }
    }
    private static final Factory<SectVacancies> FACTORY = new Factory<>(SectVacancies::new, SectVacancies::load);
    private final Map<Post, Long> due = new HashMap<>();

    private static SectVacancies get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, MODID + "_sect_vacancies");
    }
    static void record(ServerLevel level, Sect sect, Sect.Office office) {
        var roster = get(level);
        roster.due.put(new Post(sect, office), level.getGameTime() + 2400);
        roster.setDirty();
    }

    @SubscribeEvent public static void fillPosts(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !level.dimension().equals(DreamGate.DREAM)
                || level.getGameTime() % 100 != 0) return;
        var roster = get(level);
        roster.due.entrySet().removeIf(entry -> {
            var post = entry.getKey();
            var pos = post.sect.position(post.office);
            if (entry.getValue() > level.getGameTime() || !level.isPositionEntityTicking(pos)
                    || !level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.above())
                    || !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) return false;
            if (!level.addFreshEntity(SectResident.atPost(level, post.sect, post.office))) return false;
            roster.setDirty();
            return true;
        });
    }

    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        due.forEach((post, time) -> tag.putLong(post.key(), time));
        return tag;
    }
    private static SectVacancies load(CompoundTag tag, HolderLookup.Provider registries) {
        var roster = new SectVacancies();
        for (var sect : Sect.values()) for (var office : Sect.Office.values()) {
            var post = new Post(sect, office);
            if (tag.contains(post.key())) roster.due.put(post, tag.getLong(post.key()));
        }
        return roster;
    }
}
