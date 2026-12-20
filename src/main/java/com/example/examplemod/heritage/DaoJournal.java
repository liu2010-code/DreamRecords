package com.example.examplemod.heritage;

import static com.example.examplemod.DreamRecords.MODID;
import static net.minecraft.commands.Commands.literal;

import com.example.examplemod.cultivation.Cultivation;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** The existing heritage journal remains the authoritative save, including in legacy worlds. */
@EventBusSubscriber(modid = MODID)
public final class DaoJournal {
    public enum Entry {
        EXPLORED("explored"), MET("met"), HIDDEN("hidden"), ACCEPTED("accepted"), REWARDED("rewarded"), HISTORY("history");
        final String key;
        Entry(String key) { this.key = key; }
        int bit(Landmark site) { return 1 << (site.ordinal() * 6 + ordinal()); }
    }

    public static final List<String> SCHOOLS = List.of("taixu", "danxia", "xuanwu", "tianyan", "youxu");
    private static final Supplier<AttachmentType<Integer>> ENTRIES = Cultivation.ATTACHMENTS.register("journal_entries",
            () -> AttachmentType.builder(() -> 0).sync((owner, viewer) -> owner == viewer, ByteBufCodecs.VAR_INT).build());
    private static final Supplier<AttachmentType<String>> SCHOOL = Cultivation.ATTACHMENTS.register("school",
            () -> AttachmentType.builder(() -> "").serialize(Codec.STRING).copyOnDeath()
                    .sync((owner, viewer) -> owner == viewer, ByteBufCodecs.STRING_UTF8).build());

    private DaoJournal() {}
    public static void register() {}
    public static boolean has(Player player, Landmark site, Entry entry) {
        return (player.getData(ENTRIES) & entry.bit(site)) != 0;
    }
    public static String school(Player player) { return player.getData(SCHOOL); }
    public static void recordSchool(ServerPlayer p, String id) { p.setData(SCHOOL,id); }

    static void refresh(ServerPlayer player) {
        int mask = 0;
        for (var site : Landmark.values()) for (var entry : Entry.values()) {
            if (Journal.has(player, site, entry.key)) mask |= entry.bit(site);
        }
        if (player.getData(ENTRIES) != mask) player.setData(ENTRIES, mask);
    }

    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) refresh(player);
    }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) refresh(player);
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent event) {
        var school = literal("school");
        // The dissolved Youxu order has a historical entry, but takes no disciples.
        for (String id : SCHOOLS.subList(0, 4)) {
            school.then(literal(id).executes(ctx -> {
                var player = ctx.getSource().getPlayerOrException();
                if (!player.isAlive() || player.isSpectator()) return 0;
                String mentor = com.example.examplemod.quest.StoryJournal.mentor(player);
                if (!mentor.isEmpty() && !mentor.equals(id)) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("渡工试师承已记入个人任务簿。可继续到其他宗门试学。"));
                    return 0;
                }
                player.setData(SCHOOL, id);
                return 1;
            }));
        }
        event.getDispatcher().register(literal("cultivation").then(school));
    }
}
