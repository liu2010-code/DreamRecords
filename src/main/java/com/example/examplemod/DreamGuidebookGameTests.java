package com.example.examplemod;

import com.example.examplemod.gametest.GameTestPlayers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(DreamRecords.MODID)
@PrefixGameTestTemplate(false)
public class DreamGuidebookGameTests {
    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "guide")
    public static void delivery(GameTestHelper h) throws ReflectiveOperationException {
        var p = GameTestPlayers.join(h);
        try {
            var inv = p.getInventory();
            var saved = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
            if (!ModList.get().isLoaded("patchouli")) {
                h.assertTrue(!saved.getBoolean(DreamGuidebook.GIVEN), "Missing Patchouli marked book given");
            } else {
                var guide = inv.getItem(0);
                h.assertTrue(saved.getBoolean(DreamGuidebook.GIVEN) && !guide.isEmpty(), "No guide on login");
                var book = guide.getItem().getClass().getMethod("getBook", ItemStack.class);
                h.assertTrue(book.invoke(null, guide) != null, "Patchouli cannot resolve guide");
                DreamGuidebook.deliver(p);
                h.assertTrue(inv.countItem(guide.getItem()) == 1, "Duplicate guide");
                saved.remove(DreamGuidebook.GIVEN);
                p.getPersistentData().putBoolean("DreamRecordsMengyiGuideGiven", true);
                var broken = new ItemStack(guide.getItem());
                CustomData.update(DataComponents.CUSTOM_DATA, broken, t -> t.putString("patchouli:book", DreamGuidebook.BOOK.toString()));
                inv.setItem(0, broken);
                DreamGuidebook.deliver(p);
                h.assertTrue(book.invoke(null, broken) != null && inv.countItem(guide.getItem()) == 1, "Legacy repair failed");
                saved.remove(DreamGuidebook.GIVEN);
                for (int i = 0; i < 36; i++) inv.setItem(i, new ItemStack(Items.STONE, 64));
                DreamGuidebook.deliver(p);
                h.assertTrue(!saved.getBoolean(DreamGuidebook.GIVEN), "Full inventory lost guide");
                inv.setItem(5, ItemStack.EMPTY);
                DreamGuidebook.deliver(p);
                h.assertTrue(book.invoke(null, inv.getItem(5)) != null, "Retry failed");
            }
            h.succeed();
        } finally {
            p.getServer().getPlayerList().remove(p);
        }
    }
}
