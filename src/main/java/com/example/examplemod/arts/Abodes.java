package com.example.examplemod.arts;

import static com.example.examplemod.DreamRecords.MODID;
import static net.minecraft.commands.Commands.literal;
import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.quest.ArtCommission;
import com.example.examplemod.technique.Technique;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = MODID)
public final class Abodes extends SavedData {
    private static final Factory<Abodes> FACTORY = new Factory<>(Abodes::new, Abodes::load);
    private record Plot(String dimension, BlockPos center) {
        boolean covers(ServerLevel level, BlockPos pos) {
            return dimension.equals(level.dimension().location().toString()) && Math.abs(pos.getX()-center.getX()) <= 3
                    && Math.abs(pos.getZ()-center.getZ()) <= 3 && pos.getY() >= center.getY() && pos.getY() <= center.getY()+4;
        }
        boolean overlaps(Plot other) {
            return dimension.equals(other.dimension) && Math.abs(center.getX()-other.center.getX()) <= 6
                    && Math.abs(center.getZ()-other.center.getZ()) <= 6 && Math.abs(center.getY()-other.center.getY()) <= 4;
        }
    }

    private final Map<UUID, Plot> plots = new HashMap<>();
    private final Map<UUID, SimpleContainer> vaults = new HashMap<>();
    private static Abodes get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, MODID + "_abodes");
    }

    @SubscribeEvent public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(literal("dongfu")
                .then(literal("claim").executes(c -> claim(c.getSource().getPlayerOrException()) ? 1 : 0))
                .then(literal("store").executes(c -> open(c.getSource().getPlayerOrException()) ? 1 : 0)));
    }

    static boolean claim(ServerPlayer p) {
        var level = p.serverLevel();
        var pos = p.blockPosition().below();
        var store = get(level);
        if (!p.isAlive() || p.isSpectator() || !level.getBlockState(pos).is(Blocks.LODESTONE)
                || !p.getMainHandItem().is(Arts.mineral("wood_jade")))
            return Arts.tell(p, "请站在磁石上，主手持青木灵晶。");
        var proposed = new Plot(level.dimension().location().toString(), pos);
        if (store.plots.containsKey(p.getUUID())) return Arts.tell(p, "已有洞府，拆除旧府碑后可以迁居。");
        if (store.plots.values().stream().anyMatch(proposed::overlaps)) return Arts.tell(p, "此处与已有洞府重叠。");
        p.getMainHandItem().consume(1, p);
        store.plots.put(p.getUUID(), proposed);
        store.setDirty();
        ArtCommission.ABODE.complete(p);
        return true;
    }

    private static Plot home(ServerPlayer p) {
        var plot = get(p.serverLevel()).plots.get(p.getUUID());
        if (plot == null || !plot.covers(p.serverLevel(), p.blockPosition())
                || !p.level().getBlockState(plot.center).is(Blocks.LODESTONE)) return null;
        return plot;
    }

    static BlockPos activeAnchor(ServerPlayer p) {
        var plot = home(p);
        return plot == null ? null : plot.center();
    }

    public static int practice(ServerPlayer p) {
        var plot = home(p);
        if (plot == null) return 0;
        int bonus = 1 + Cultivation.get(p).rank().realm().ordinal() + Arts.affinity(p, Technique.Category.HEART);
        for (var dir : Direction.Plane.HORIZONTAL) {
            var block = p.level().getBlockState(plot.center.relative(dir).above()).getBlock();
            if (block instanceof LanternBlock || block instanceof FlowerPotBlock && block != Blocks.FLOWER_POT) return bonus + 1;
        }
        return bonus;
    }

    private SimpleContainer vault(UUID id) {
        return vaults.computeIfAbsent(id, key -> new SimpleContainer(27) {
            @Override public void setChanged() { super.setChanged(); setDirty(); }
            @Override public boolean stillValid(Player player) {
                return player instanceof ServerPlayer p && p.isAlive() && !p.isSpectator() && key.equals(p.getUUID()) && home(p) != null;
            }
        });
    }

    static boolean open(ServerPlayer p) {
        if (p.isSpectator() || !p.isAlive() || home(p) == null) return Arts.tell(p, "请回自己的洞府打开私库。");
        var vault = get(p.serverLevel()).vault(p.getUUID());
        p.openMenu(new SimpleMenuProvider((id, inv, user) -> ChestMenu.threeRows(id, inv, vault), Component.literal("洞府私库")));
        return true;
    }

    static boolean foreign(ServerPlayer p, BlockPos pos) {
        return get(p.serverLevel()).plots.entrySet().stream().anyMatch(e -> !e.getKey().equals(p.getUUID())
                && e.getValue().covers(p.serverLevel(), pos));
    }

    @SubscribeEvent public static void breaking(BlockEvent.BreakEvent e) {
        if (e.getPlayer() instanceof ServerPlayer p && foreign(p, e.getPos())) e.setCanceled(true);
    }

    @SubscribeEvent public static void place(BlockEvent.EntityPlaceEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && foreign(p, e.getPos())) e.setCanceled(true);
    }

    @SubscribeEvent public static void interact(PlayerInteractEvent.RightClickBlock e) {
        if (e.getEntity() instanceof ServerPlayer p && foreign(p, e.getPos())) e.setCanceled(true);
    }

    // Called after the block has actually changed, including explosions and piston movement.
    @SubscribeEvent public static void neighbors(BlockEvent.NeighborNotifyEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level) || e.getState().is(Blocks.LODESTONE)) return;
        var store = get(level);
        if (store.plots.values().removeIf(plot -> plot.center.equals(e.getPos())
                && plot.dimension.equals(level.dimension().location().toString()))) store.setDirty();
    }

    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        var claims = new CompoundTag();
        plots.forEach((id, plot) -> {
            var entry = new CompoundTag();
            entry.putString("dimension", plot.dimension);
            entry.putLong("center", plot.center.asLong());
            claims.put(id.toString(), entry);
        });
        tag.put("plots", claims);
        var chests = new CompoundTag();
        vaults.forEach((id, vault) -> chests.put(id.toString(), ContainerHelper.saveAllItems(new CompoundTag(), vault.getItems(), registries)));
        tag.put("vaults", chests);
        return tag;
    }

    private static Abodes load(CompoundTag tag, HolderLookup.Provider registries) {
        var store = new Abodes();
        var claims = tag.getCompound("plots");
        for (var id : claims.getAllKeys()) {
            var entry = claims.getCompound(id);
            store.plots.put(UUID.fromString(id), new Plot(entry.getString("dimension"), BlockPos.of(entry.getLong("center"))));
        }
        var chests = tag.getCompound("vaults");
        for (var id : chests.getAllKeys())
            ContainerHelper.loadAllItems(chests.getCompound(id), store.vault(UUID.fromString(id)).getItems(), registries);
        return store;
    }
}
