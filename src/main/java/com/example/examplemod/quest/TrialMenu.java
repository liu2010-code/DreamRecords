package com.example.examplemod.quest;

import com.example.examplemod.DreamRecords;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;

public final class TrialMenu extends AbstractContainerMenu {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU,DreamRecords.MODID);
    public static final Supplier<MenuType<TrialMenu>> TYPE = MENUS.register("voyage_trial",() -> new MenuType<>(TrialMenu::new,FeatureFlags.DEFAULT_FLAGS));
    private final SimpleContainerData state = new SimpleContainerData(4);
    // The client receives all four initial slots, including zeroes, as separate packets.
    private int received;
    private final Player owner;
    private final Story.Quest quest;
    private final Story.Step step;
    private final String answer;
    private final boolean practice;
    private final String saveKey;

    public TrialMenu(int id, Inventory inv) {
        this(id,inv,SceneTrial.SLEEVE,null,null,"",false);
    }

    private TrialMenu(int id, Inventory inv, SceneTrial trial, Story.Quest q, Story.Step s,String answer,boolean practice) {
        super(TYPE.get(),id);
        owner=inv.player; quest=q; step=s; this.answer=answer; this.practice=practice;
        saveKey=q==null ? "" : "trial."+q.id()+"."+s.id()+"."+trial.name();
        state.set(0,trial.ordinal());
        if (q!=null && !practice) {
            var saved=Ledger.of(owner).tag.getCompound(saveKey);
            state.set(1,Math.clamp(saved.getInt("stage"),0,trial.prompts.size()-1));
            state.set(2,saved.contains("offset") ? Math.clamp(saved.getInt("offset"),-2,2) : initialOffset(trial));
        } else state.set(2,initialOffset(trial));
        addDataSlots(state);
    }

    private static int initialOffset(SceneTrial trial) { return trial.mode==SceneTrial.Mode.ALIGN ? (trial==SceneTrial.SEAL ? -2 : 2) : 0; }
    SceneTrial trial() { return SceneTrial.values()[state.get(0)]; }
    @Override public void setData(int id, int value) {
        super.setData(id,value);
        received |= 1 << id;
    }
    boolean ready() { return received == (1 << state.getCount()) - 1; }
    int stage() { return state.get(1); }
    int offset() { return state.get(2); }
    boolean retry() { return state.get(3)!=0; }
    int buttonId(int index) { return stage()*24+(offset()+2)*4+index; }

    static boolean open(ServerPlayer p,SceneTrial trial,Story.Quest q,Story.Step s,String answer,boolean practice) {
        return p.openMenu(new SimpleMenuProvider((id,inv,player) -> new TrialMenu(id,inv,trial,q,s,answer,practice),
                Component.literal(trial.title))).isPresent();
    }

    @Override public boolean stillValid(Player p) {
        return p==owner && p.isAlive() && !p.isSpectator() && (p.level().isClientSide ||
                p instanceof ServerPlayer server && quest!=null && Ledger.of(p).current(quest)==step && step.place().near(server));
    }

    @Override public boolean clickMenuButton(Player player,int id) {
        if (!(player instanceof ServerPlayer p) || p.containerMenu!=this || !stillValid(p)) return false;
        int index=id-buttonId(0);
        var trial=trial();
        if (index<0 || index>=trial.labels(stage()).size()) return false;
        state.set(3,0);
        boolean align=trial.mode==SceneTrial.Mode.ALIGN;
        if (align && index<2 && stage()==0) {
            state.set(2,Math.clamp(offset()+(index==0 ? -1 : 1),-2,2));
        } else if (index!=trial.expected(stage()) || align && offset()!=0) {
            state.set(3,1);
            p.playNotifySound(SoundEvents.NOTE_BLOCK_BASS.value(),SoundSource.PLAYERS,.4f,.7f);
        } else {
            p.playNotifySound(SoundEvents.NOTE_BLOCK_CHIME.value(),SoundSource.PLAYERS,.5f,1f+stage()*.15f);
            if (stage()+1==trial.prompts.size()) {
                if (!practice && !StoryActions.finishTrial(p,quest,step,answer,trial)) return false;
                Ledger.of(p).tag.remove(saveKey);
                p.closeContainer();
                if (practice) {
                    StoryJournal.tell(p,"渡客稳稳抵台。可再试一门，或向师父行礼。");
                    StoryJournal.show(p,quest);
                }
                return true;
            }
            state.set(1,stage()+1);
        }
        if (!practice && !retry()) {
            var saved=new net.minecraft.nbt.CompoundTag();
            saved.putInt("stage",stage()); saved.putInt("offset",offset());
            Ledger.of(p).tag.put(saveKey,saved);
        }
        broadcastChanges();
        return true;
    }

    @Override public ItemStack quickMoveStack(Player p,int index) { return ItemStack.EMPTY; }
}

