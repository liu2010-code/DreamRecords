package com.example.examplemod.storage;

import static com.example.examplemod.DreamRecords.MODID;
import com.example.examplemod.gametest.GameTestPlayers;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(MODID)
@PrefixGameTestTemplate(false)
public final class StorageRingGameTests {
    static RingMenu open(ServerPlayer p,InteractionHand hand) {
        var stack=p.getItemInHand(hand);
        stack.getItem().use(p.level(),p,hand);
        return (RingMenu)p.containerMenu;
    }
    private static ServerPlayer join(GameTestHelper h) {
        var p=GameTestPlayers.join(h);
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().clearContent();
        return p;
    }

    @GameTest(templateNamespace="minecraft",template="empty",batch="journal_ring")
    public static void openFromBackpack(GameTestHelper h) {
        var p = join(h);
        try {
            var ring = StorageRings.item(0).getDefaultInstance();
            p.getInventory().setItem(17, ring);
            h.assertTrue(!RingItem.open(p, 36) && !RingItem.open(p, 5), "Opened without a carried ring");
            h.assertTrue(RingItem.open(p, 17), "Backpack ring did not open");
            var menu = (RingMenu)p.containerMenu;
            h.assertTrue(menu.quickMoveStack(p, menu.visible + 8).isEmpty(), "Shift-click moved the open ring");
            p.getInventory().setItem(9, new ItemStack(Items.EMERALD, 7));
            menu.quickMoveStack(p, menu.visible);
            p.closeContainer();
            RingItem.open(p, 17);
            menu = (RingMenu)p.containerMenu;
            h.assertTrue(menu.getSlot(0).getItem().getCount() == 7, "Reopening lost deposited items");
            menu.quickMoveStack(p, 0);
            h.assertTrue(p.getInventory().countItem(Items.EMERALD) == 7, "Withdrawal failed");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace="minecraft",template="empty",batch="ring_transactions")
    public static void transfersAndReplay(GameTestHelper h) {
        var p=join(h);
        try {
            var ring=StorageRings.item(0).getDefaultInstance();
            p.setItemInHand(InteractionHand.MAIN_HAND,ring);
            var menu=open(p,InteractionHand.MAIN_HAND);
            p.getInventory().setItem(9,new ItemStack(Items.EMERALD,50));
            p.getInventory().setItem(10,new ItemStack(Items.EMERALD,32));
            menu.receive(new RingClick(menu.session, 0, menu.visible, 0, ClickType.QUICK_MOVE), p);
            menu.receive(new RingClick(menu.session, 1, menu.visible+1, 0, ClickType.QUICK_MOVE), p);
            var ordinary = RingVaults.get(p.server).resolve(ring).pockets.get(0);
            h.assertTrue(!ordinary.mixed && ordinary.count().intValueExact()==82 && !menu.getSlot(1).hasItem(),
                    "Two deposits did not merge in a single ordinary slot");
            var pickup=new ServerboundContainerClickPacket(menu.containerId,menu.getStateId(),0,0,ClickType.PICKUP,
                    ItemStack.EMPTY,Int2ObjectMaps.emptyMap());
            p.connection.handleContainerClick(pickup);
            h.assertTrue(menu.getCarried().isEmpty() && ordinary.count().intValueExact()==82,
                    "Unsequenced inventory request changed storage");
            var pickupClick = new RingClick(menu.session, 2, 0, 0, ClickType.PICKUP);
            menu.receive(pickupClick, p);
            menu.receive(pickupClick, p);
            h.assertTrue(menu.getCarried().getCount()==64 && menu.getSlot(0).getItem().getCount()==18,"Repeated pickup was applied twice");
            p.closeContainer();
            menu=open(p,InteractionHand.MAIN_HAND);
            menu.receive(new RingClick(pickupClick.session(), 0, 0, 0, ClickType.PICKUP), p);
            h.assertTrue(menu.getCarried().isEmpty() && menu.getSlot(0).getItem().getCount()==18,
                    "Closed menu input applied to reopened ring");
            menu.quickMoveStack(p,0);
            menu.quickMoveStack(p,0);
            h.assertTrue(p.getInventory().countItem(Items.EMERALD)==82 && !menu.getSlot(0).hasItem(),"Withdrawal lost or duplicated items");
            menu.clicked(0,p.getInventory().selected,ClickType.SWAP,p);
            h.assertTrue(p.getMainHandItem()==ring && !menu.getSlot(0).hasItem(),"Anchor moved during number-key swap");
            p.getInventory().setItem(9,StorageRings.item(1).getDefaultInstance());
            h.assertTrue(menu.quickMoveStack(p,menu.visible).isEmpty() && menu.quickMoveStack(p,-1).isEmpty(),"Accepted nested ring or invalid slot");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace="minecraft",template="empty",batch="ring_custody")
    public static void custodyAndDeath(GameTestHelper h) {
        var owner=join(h);
        var recipient=join(h);
        try {
            var ring=StorageRings.item(1).getDefaultInstance();
            owner.setItemInHand(InteractionHand.OFF_HAND,ring);
            var menu=open(owner,InteractionHand.OFF_HAND);
            menu.getSlot(2).set(new ItemStack(Items.DIAMOND,13));
            h.assertTrue(!menu.stillValid(recipient) && menu.quickMoveStack(recipient,2).isEmpty(),"Unrelated player accessed storage");
            owner.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
            owner.getInventory().setItem(9,ring);
            h.assertTrue(!menu.stillValid(owner) && menu.quickMoveStack(owner,2).isEmpty(),"Moved ring kept its session");
            ItemEntity drop=owner.drop(owner.getInventory().removeItemNoUpdate(9),false);
            drop.setNoPickUpDelay();
            drop.playerTouch(recipient);
            recipient.getInventory().selected=recipient.getInventory().findSlotMatchingItem(ring);
            h.assertTrue(open(recipient,InteractionHand.MAIN_HAND).getSlot(2).getItem().getCount()==13,"Dropped ring lost contents");
            h.assertTrue(menu.quickMoveStack(owner,2).isEmpty(),"Old session could withdraw after transfer");
            var key=recipient.getMainHandItem().get(StorageRings.KEY.get());
            recipient.kill();
            var deathDrop=h.getLevel().getEntitiesOfClass(ItemEntity.class,recipient.getBoundingBox().inflate(4),
                    entity -> key.equals(entity.getItem().get(StorageRings.KEY.get())));
            h.assertTrue(deathDrop.size()==1,"Expected one death drop carrying the ring credential");
            deathDrop.getFirst().setNoPickUpDelay();
            deathDrop.getFirst().playerTouch(owner);
            owner.getInventory().selected=owner.getInventory().findSlotMatchingItem(ring);
            var recovered=open(owner,InteractionHand.MAIN_HAND);
            recovered.quickMoveStack(owner,2);
            h.assertTrue(owner.getInventory().countItem(Items.DIAMOND)==13,"Death changed item count");
            h.succeed();
        } finally {
            owner.server.getPlayerList().remove(owner);
            recipient.server.getPlayerList().remove(recipient);
        }
    }

    @GameTest(templateNamespace="minecraft",template="empty",batch="ring_upgrades")
    public static void identityAndUpgrades(GameTestHelper h) {
        var p=join(h);
        try {
            var ring=StorageRings.item(0).getDefaultInstance();
            p.setItemInHand(InteractionHand.MAIN_HAND,ring);
            var menu=open(p,InteractionHand.MAIN_HAND);
            menu.getSlot(17).set(new ItemStack(Items.NETHER_STAR,3));
            menu.receive(new RingClick(menu.session, 0, 0, 0, ClickType.PICKUP, RingClick.Mode.TOGGLE), p);
            h.assertTrue(menu.pocketLimit == 1 && menu.designatedBefore(menu.capacity) == 1, "First tier pocket missing");
            var key=ring.get(StorageRings.KEY.get());
            p.closeContainer();
            var second=StorageRings.item(0).getDefaultInstance();
            p.setItemInHand(InteractionHand.OFF_HAND,second);
            h.assertTrue(!open(p,InteractionHand.OFF_HAND).getSlot(17).hasItem() && !key.equals(second.get(StorageRings.KEY.get())),"Two rings shared storage");
            String[] materials={"wood_jade","moon_jade","voidstone","abyss_core"};
            for (int i=0;i<4;i++) {
                p.closeContainer();
                var smith=new SmithingMenu(1,p.getInventory());
                smith.getSlot(0).set(new ItemStack(Items.GOLD_NUGGET));
                smith.getSlot(1).set(p.getInventory().removeItemNoUpdate(p.getInventory().selected));
                var catalyst=BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(MODID,materials[i]));
                smith.getSlot(2).set(new ItemStack(catalyst));
                var output=smith.getSlot(3);
                h.assertTrue(output.hasItem() && output.mayPickup(p),"Upgrade recipe unavailable");
                ring=output.remove(1);
                output.onTake(p,ring);
                h.assertTrue(!smith.getSlot(1).hasItem() && !output.hasItem() && ring.is(StorageRings.item(i+1))
                        && key.equals(ring.get(StorageRings.KEY.get())),"Upgrade failed to consume inputs or preserve identity");
                p.setItemInHand(InteractionHand.MAIN_HAND,ring);
                menu=open(p,InteractionHand.MAIN_HAND);
                menu.receive(new RingClick(menu.session, 0, i+1, 0, ClickType.PICKUP, RingClick.Mode.TOGGLE), p);
                menu.receive(new RingClick(menu.session, 1, i+2, 0, ClickType.PICKUP, RingClick.Mode.TOGGLE), p);
                h.assertTrue(menu.pocketLimit == i+2 && menu.designatedBefore(menu.capacity) == i+2 &&
                        !menu.hasCountedStorage(i+2), "Smithing failed to unlock exactly one additional pocket");
                h.assertTrue(menu.capacity==StorageRings.capacity(i+1) && menu.getSlot(17).getItem().getCount()==3,"Upgrade lost stored items");
            }
            p.closeContainer();
            var store=RingVaults.get(p.server);
            store.resolve(second).setItem(50,new ItemStack(Items.GOLD_INGOT,7));
            menu=open(p,InteractionHand.OFF_HAND);
            h.assertTrue(menu.visible==51 && !menu.getSlot(50).mayPlace(new ItemStack(Items.GOLD_INGOT)),"Overflow must permit withdrawals only");
            menu.quickMoveStack(p,50);
            h.assertTrue(p.getInventory().countItem(Items.GOLD_INGOT)==7,"Could not recover overflow");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace="minecraft",template="empty",batch="ring_credentials")
    public static void creativeTransfers(GameTestHelper h) {
        var p=join(h);
        var other=join(h);
        var buffer=Unpooled.buffer();
        try {
            var ring=StorageRings.item(0).getDefaultInstance();
            p.setItemInHand(InteractionHand.MAIN_HAND,ring);
            open(p,InteractionHand.MAIN_HAND).getSlot(0).set(new ItemStack(Items.DIAMOND,5));
            p.closeContainer();
            var key=ring.get(StorageRings.KEY.get());
            RingKey.WIRE.encode(buffer,key);
            var view=RingKey.WIRE.decode(buffer);
            h.assertTrue(!view.authoritative() && !view.id().equals(key.id()),"Private credential appeared on the wire");
            var request=ring.copy();
            request.set(StorageRings.KEY.get(),view);
            p.setGameMode(GameType.CREATIVE);
            other.setGameMode(GameType.CREATIVE);
            var source=p.inventoryMenu.getSlot(36+p.getInventory().selected);
            p.connection.handleSetCreativeModeSlot(new ServerboundSetCreativeModeSlotPacket(source.index,ItemStack.EMPTY));
            p.connection.handleSetCreativeModeSlot(new ServerboundSetCreativeModeSlotPacket(9,request));
            h.assertTrue(p.getInventory().getItem(9)==ring && source.getItem().isEmpty(),"Creative move duplicated or lost the server item");
            other.connection.handleSetCreativeModeSlot(new ServerboundSetCreativeModeSlotPacket(9,request));
            var blank=other.getInventory().getItem(9);
            h.assertTrue(blank.is(StorageRings.item(0)), "Creative copy did not produce a ring");
            h.assertTrue(blank.get(StorageRings.KEY.get())==null && RingVaults.get(other.server).resolve(blank).isEmpty(),"Client projection granted storage access");
            h.succeed();
        } finally {
            buffer.release();
            p.server.getPlayerList().remove(p);
            other.server.getPlayerList().remove(other);
        }
    }

    @GameTest(templateNamespace="minecraft",template="empty",batch="ring_persistence")
    public static void mixedSlotsAndEquipment(GameTestHelper h) {
        var player = join(h);
        try {
            var ring = StorageRings.item(2).getDefaultInstance();
            player.setItemInHand(InteractionHand.MAIN_HAND, ring);
            var menu = open(player, InteractionHand.MAIN_HAND);
            var vault = RingVaults.get(player.server).resolve(ring);
            int slot = 4;
            long seq = 0;
            for (var item : java.util.List.of(Items.DIAMOND_SWORD, Items.DIAMOND_PICKAXE, Items.DIAMOND_CHESTPLATE)) {
                for (int i = 0; i < 3; i++) {
                    menu.setCarried(new ItemStack(item));
                    menu.clicked(slot, 0, ClickType.PICKUP, player);
                }
                var stock = vault.pockets.get(slot);
                h.assertTrue(stock != null && !stock.mixed && stock.types() == 1 && stock.count().intValueExact() == 3,
                        "Identical full-durability equipment did not stack");
                slot++;
            }
            menu.receive(new RingClick(menu.session, seq++, 4, 0, ClickType.PICKUP, RingClick.Mode.TOGGLE), player);
            menu.receive(new RingClick(menu.session, seq++, 17, 0, ClickType.PICKUP, RingClick.Mode.TOGGLE), player);
            var worn = new ItemStack(Items.DIAMOND_SWORD);
            worn.setDamageValue(7);
            var named = new ItemStack(Items.DIAMOND_SWORD);
            named.set(DataComponents.CUSTOM_NAME, Component.literal("named sword"));
            for (var variant : java.util.List.of(worn, named)) {
                menu.setCarried(variant.copy());
                menu.clicked(4, 1, ClickType.PICKUP, player);
            }
            var pocket = vault.pockets.get(4);
            h.assertTrue(pocket.mixed && pocket.types()==3, "Variants merged or conversion discarded equipment");
            menu.receive(new RingClick(menu.session, seq++, 4, 0, ClickType.PICKUP, RingClick.Mode.TOGGLE), player);
            h.assertTrue(pocket.mixed, "Disabled a mixed slot containing multiple types");
            menu.receive(new RingClick(menu.session, seq++, 4, 0, ClickType.PICKUP, RingClick.Mode.PREVIOUS), player);
            menu.clicked(4, 0, ClickType.PICKUP, player);
            h.assertTrue(ItemStack.matches(menu.getCarried(), worn), "Wrong damage or type after scrolling");
            menu.setCarried(ItemStack.EMPTY);
            menu.clicked(4, 0, ClickType.PICKUP, player);
            h.assertTrue(ItemStack.matches(menu.getCarried(), named), "Named variant lost its components");
            menu.setCarried(ItemStack.EMPTY);
            menu.receive(new RingClick(menu.session, seq++, 4, 0, ClickType.PICKUP, RingClick.Mode.TOGGLE), player);
            h.assertTrue(!pocket.mixed && pocket.count().intValueExact()==3, "Conversion lost the oversized stack");
            menu.quickMoveStack(player,4);
            h.assertTrue(player.getInventory().countItem(Items.DIAMOND_SWORD)==1 && pocket.count().intValueExact()==2,
                    "Equipment withdrawal produced an oversized inventory stack");
            for (int i=0; i<36; i++) if (i!=player.getInventory().selected) player.getInventory().setItem(i,new ItemStack(Items.STONE,64));
            h.assertTrue(menu.quickMoveStack(player,4).isEmpty() && pocket.count().intValueExact()==2, "Full inventory lost equipment");
            var restored = RingVaults.load(RingVaults.get(player.server).save(new CompoundTag(), h.getLevel().registryAccess()), h.getLevel().registryAccess()).resolve(ring);
            h.assertTrue(restored.pockets.get(17).mixed && restored.pockets.get(4).count().intValueExact()==2, "Slot settings or count lost on reload");
            var tag = pocket.save(h.getLevel().registryAccess());
            var huge = java.math.BigInteger.ONE.shiftLeft(90);
            tag.getList("Entries", net.minecraft.nbt.Tag.TAG_COMPOUND).getCompound(0).putByteArray("Quantity", huge.toByteArray());
            var large = RingPocket.load(tag,h.getLevel().registryAccess());
            large.add(new ItemStack(Items.DIAMOND_SWORD),1);
            large.remove(1);
            h.assertTrue(large.count().equals(huge) && large.batch().getCount()==1, "Large count overflowed");
            h.succeed();
        } finally { player.server.getPlayerList().remove(player); }
    }

    @GameTest(templateNamespace="minecraft",template="empty",batch="ring_persistence")
    public static void pocketTypeAndLegacyLimits(GameTestHelper h) {
        var p = join(h);
        try {
            var ring = StorageRings.item(0).getDefaultInstance();
            p.setItemInHand(InteractionHand.MAIN_HAND, ring);
            var menu = open(p, InteractionHand.MAIN_HAND);
            var vault = RingVaults.get(p.server).resolve(ring);
            menu.receive(new RingClick(menu.session, 0, 2, 0, ClickType.PICKUP, RingClick.Mode.TOGGLE), p);
            var pocket = vault.pockets.get(2);
            for (int i = 0; i < 64; i++) {
                var named = new ItemStack(Items.PAPER);
                named.set(DataComponents.CUSTOM_NAME, Component.literal("variant " + i));
                menu.setCarried(named);
                menu.clicked(2, 0, ClickType.PICKUP, p);
                h.assertTrue(menu.getCarried().isEmpty(), "A valid type was rejected");
            }
            var extra = new ItemStack(Items.EMERALD, 13);
            menu.setCarried(extra);
            menu.clicked(2, 0, ClickType.PICKUP, p);
            h.assertTrue(pocket.types()==64 && menu.getCarried().getCount()==13, "65th type consumed or accepted");
            menu.setCarried(ItemStack.EMPTY);
            p.getInventory().setItem(9, extra);
            menu.quickMoveStack(p, menu.visible);
            h.assertTrue(vault.getItem(0).getCount()==13 && pocket.types()==64, "Quick transfer failed to skip a full pocket");
            p.getInventory().setItem(9, pocket.item().copyWithCount(64));
            menu.quickMoveStack(p, menu.visible);
            h.assertTrue(pocket.count().intValueExact()==65 && pocket.types()==64, "Existing type could not grow");
            menu.quickMoveStack(p, 2);
            menu.quickMoveStack(p, 2);
            menu.setCarried(new ItemStack(Items.DIAMOND));
            menu.clicked(2, 0, ClickType.PICKUP, p);
            h.assertTrue(pocket.types()==64 && pocket.item().is(Items.DIAMOND), "Emptied type did not free a place");

            // Load the previous format with both an extra designated pocket and a 65th saved type.
            var registries = h.getLevel().registryAccess();
            var saved = pocket.save(registries);
            var entries = saved.getList("Entries", net.minecraft.nbt.Tag.TAG_COMPOUND);
            var oldEntry = entries.getCompound(0).copy();
            oldEntry.put("Item", new ItemStack(Items.GOLD_INGOT).save(registries));
            entries.add(oldEntry);
            saved.putInt("Selected", 64);
            vault.pockets.put(5, RingPocket.load(saved, registries));
            var restored = RingVaults.load(RingVaults.get(p.server).save(new CompoundTag(), registries), registries);
            h.assertTrue(restored.resolve(ring).pockets.get(5).types()==65, "Legacy entry lost on reload");
            menu.setCarried(new ItemStack(Items.GOLD_INGOT));
            menu.clicked(5, 0, ClickType.PICKUP, p);
            h.assertTrue(menu.getCarried().getCount()==1 && vault.pockets.get(5).count().intValueExact()==1,
                    "Legacy excess pocket accepted a deposit");
            menu.setCarried(ItemStack.EMPTY);
            menu.quickMoveStack(p, 5);
            h.assertTrue(p.getInventory().countItem(Items.GOLD_INGOT)==1 && vault.pockets.get(5).types()==64,
                    "Legacy excess contents could not be recovered");
            menu.receive(new RingClick(menu.session, 1, 5, 0, ClickType.PICKUP, RingClick.Mode.NEXT), p);
            h.assertTrue(vault.pockets.get(5).selected()==0, "Could not select entries in excess pocket");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace="minecraft", template="empty", batch="ring_persistence")
    public static void unreadablePocketSurvivesHealthyVaultWrites(GameTestHelper h) {
        var registries = h.getLevel().registryAccess();
        var store = new RingVaults();
        var damaged = StorageRings.item(0).getDefaultInstance();
        var healthy = StorageRings.item(0).getDefaultInstance();
        var pocket = new RingPocket();
        pocket.add(new ItemStack(Items.AMETHYST_SHARD), 12);
        store.resolve(damaged).pockets.put(1, pocket);
        store.resolve(healthy).setItem(2, new ItemStack(Items.EMERALD, 17));
        var snapshot = store.save(new CompoundTag(), registries);
        var broken = snapshot.getList("Rings", 10).stream().map(CompoundTag.class::cast)
                .filter(tag -> tag.getUUID("Id").equals(damaged.get(StorageRings.KEY.get()).id()))
                .findFirst().orElseThrow();
        broken.getList("Pockets", 10).getCompound(0).getList("Entries", 10)
                .getCompound(0).putByteArray("Quantity", new byte[0]);
        var loaded = RingVaults.load(snapshot, registries);
        h.assertTrue(loaded.resolve(damaged) == null, "Damaged vault opened");
        var cargo = loaded.resolve(healthy).removeItem(2, 7);
        h.assertTrue(cargo.is(Items.EMERALD) && cargo.getCount() == 7, "Healthy vault inaccessible");
        var saved = loaded.save(new CompoundTag(), registries);
        h.assertTrue(saved.getList("Rings", 10).contains(broken), "Lost original damaged record");
        var restarted = RingVaults.load(saved, registries);
        h.assertTrue(restarted.resolve(damaged) == null && restarted.resolve(healthy).getItem(2).getCount() == 10,
                "Healthy transaction or quarantined record changed after restart");
        h.succeed();
    }

    @GameTest(templateNamespace="minecraft",template="empty",batch="ring_persistence")
    public static void savedVaultPreservesSlotsAndComponents(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var store = new RingVaults();
        var ring = StorageRings.item(4).getDefaultInstance();
        var vault = store.resolve(ring);
        var cargo = new ItemStack(Items.DIAMOND, 17);
        cargo.set(DataComponents.CUSTOM_NAME, Component.literal("last slot"));
        vault.setItem(53, cargo);

        var restored = RingVaults.load(store.save(new CompoundTag(), registries), registries);
        var savedRing = ItemStack.parse(registries, ring.save(registries)).orElseThrow();
        var contents = restored.resolve(savedRing);
        helper.assertTrue(contents != null && contents.getItem(0).isEmpty()
                && ItemStack.matches(contents.getItem(53), cargo), "Saved slot, count or item name changed");
        contents.removeItem(53, 17);
        var afterWithdrawal = RingVaults.load(restored.save(new CompoundTag(), registries), registries);
        helper.assertTrue(afterWithdrawal.resolve(savedRing).isEmpty(), "Withdrawn cargo returned on reload");
        helper.succeed();
    }
}
