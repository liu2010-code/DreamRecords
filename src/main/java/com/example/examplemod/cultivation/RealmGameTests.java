package com.example.examplemod.cultivation;

import static com.example.examplemod.DreamRecords.*;
import com.example.examplemod.gametest.GameTestPlayers;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(MODID)
@PrefixGameTestTemplate(false)
public final class RealmGameTests {
    @GameTest(templateNamespace="minecraft",template="ling_grove",batch="realm_suppression")
    public static void suppression(GameTestHelper h) {
        var p = GameTestPlayers.join(h);
        var guard = RealmCombat.GUARDIAN.get().create(h.getLevel());
        try {
            place(h,p);
            for (int i=0; i<61; i++) p.tick();
            guard.moveTo(p.getX()+1,p.getY(),p.getZ());
            h.getLevel().addFreshEntity(guard);
            p.setItemInHand(InteractionHand.MAIN_HAND, QINGLONG_YANYUEDAO.toStack());
            float before = guard.getHealth();
            guard.hurt(p.damageSources().playerAttack(p), 30);
            h.assertTrue(guard.getHealth() == before && !guard.hasEffect(com.example.examplemod.QinglongBladeItem.ARMOR_REND),
                    "Condensation blade bypassed a foundation target");
            p.setItemInHand(InteractionHand.MAIN_HAND, WISP_TORCH.toStack());
            p.setItemInHand(InteractionHand.OFF_HAND, KAIYUAN_PRAYER_BEAD.toStack());
            KAIYUAN_PRAYER_BEAD.get().use(p.level(),p,InteractionHand.OFF_HAND);
            h.assertTrue(com.example.examplemod.GoldenBell.active(p),"Bell not raised");
            RealmRules.guard(p, 120, 0);
            p.invulnerableTime = 0;
            float hp = p.getHealth();
            p.hurt(p.damageSources().mobAttack(guard), 5);
            h.assertTrue(p.getHealth() < hp && com.example.examplemod.GoldenBell.broken(p)
                    && !com.example.examplemod.GoldenBell.active(p)
                    && !p.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE), "Higher realm failed to break wards");
            KAIYUAN_PRAYER_BEAD.get().use(p.level(),p,InteractionHand.OFF_HAND);
            h.assertTrue(!com.example.examplemod.GoldenBell.active(p), "Bell cooldown bypass");
            h.succeed();
        } finally {
            guard.discard();
            p.server.getPlayerList().remove(p);
        }
    }

    private static BlockPos place(GameTestHelper h, ServerPlayer p) {
        var floor = h.absolutePos(new BlockPos(0,5,0));
        h.getLevel().setBlockAndUpdate(floor, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
        p.setGameMode(GameType.SURVIVAL);
        p.moveTo(floor.getX()+.5,floor.getY()+1,floor.getZ()+.5,0,0);
        p.setOnGround(true);
        return floor;
    }

    @GameTest(templateNamespace="minecraft",template="empty",batch="realm_ritual")
    public static void ritual(GameTestHelper h) {
        var p = GameTestPlayers.dreamFixture(h);
        try {
            place(h,p);
            Cultivation.awardExperience(p,100);
            h.assertTrue(BreakthroughRitual.start(p)==0,"Missing offering accepted");
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(RAW_LING_STONE_ITEM.get(),2));
            h.assertTrue(BreakthroughRitual.start(p)==1 && BreakthroughRitual.start(p)==0,"Ritual admission");
            for (int i=1;i<=80;i++) { p.tickCount++; BreakthroughRitual.tick(new PlayerTickEvent.Post(p)); }
            h.assertTrue(Cultivation.get(p).rank().equals(Rank.FIRST) && Cultivation.get(p).experience()==100
                    && p.getMainHandItem().getCount()==1,"Failed trial changed cultivation");
            h.assertTrue(BreakthroughRitual.start(p)==1,"Retry failed");
            for (int i=1;i<=80;i++) {
                p.tickCount++;
                p.setXRot(-60);
                p.setShiftKeyDown(i>40);
                BreakthroughRitual.tick(new PlayerTickEvent.Post(p));
            }
            h.assertTrue(Cultivation.get(p).rank().index()==1 && p.getMainHandItem().isEmpty(),"Successful ritual did not advance");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace="minecraft",template="empty",batch="realm_flight")
    public static void flight(GameTestHelper h) {
        var p = GameTestPlayers.dreamFixture(h);
        try {
            var floor=place(h,p);
            p.setItemInHand(InteractionHand.MAIN_HAND,RealmCombat.FLYING_SWORD.toStack());
            h.assertTrue(!SwordFlight.toggle(p),"Condensation took off");
            Cultivation.awardExperience(p,Long.MAX_VALUE);
            for(int i=0;i<3;i++) {
                Cultivation.restoreQi(p,999);
                h.assertTrue(Cultivation.breakthrough(p)==Cultivation.Result.SUCCESS,"Fixture progression");
            }
            Cultivation.restoreQi(p,999);
            h.assertTrue(SwordFlight.toggle(p) && p.getVehicle() instanceof SwordFlight,"Foundation could not take off");
            var sword=(SwordFlight)p.getVehicle();
            h.assertTrue(!sword.shouldRiderSit(), "Rider must stand on takeoff");
            h.assertTrue(sword.interact(p,InteractionHand.MAIN_HAND).consumesAction() && sword.shouldRiderSit(),
                    "Interacting with the ridden blade must seat the rider");
            RealmCombat.FLYING_SWORD.get().use(p.level(),p,InteractionHand.MAIN_HAND);
            h.assertTrue(!sword.shouldRiderSit() && p.getVehicle()==sword, "Using the sword again must stand the rider up");
            h.assertTrue(SwordFlight.dash(p)==0,"Foundation used a dash");
            for(int y=1;y<5;y++) h.getLevel().setBlockAndUpdate(floor.offset(0,y,3), Blocks.STONE.defaultBlockState());
            p.setYRot(0);
            p.setXRot(0);
            int qi=Cultivation.get(p).qi();
            for(int i=0;i<40;i++) { sword.tickCount++; sword.tick(); }
            h.assertTrue(sword.getZ()>floor.getZ()+1 && sword.getZ()<floor.getZ()+3 && Cultivation.get(p).qi()<qi,
                    "Flight position "+sword.position()+" relative to "+floor+", qi "+Cultivation.get(p).qi()+"/"+qi);
            h.getLevel().setBlockAndUpdate(sword.blockPosition().atY(floor.getY()), Blocks.STONE.defaultBlockState());
            SwordFlight.land(p);
            for(int i=0;i<20 && sword.isAlive();i++) sword.tick();
            h.assertTrue(!p.isPassenger() && !sword.isAlive(),"Landing did not dismount and remove sword");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace="minecraft",template="empty",batch="realm_altitude")
    public static void creativeFlightHeight(GameTestHelper h) {
        var p = GameTestPlayers.dreamFixture(h);
        try {
            place(h,p);
            p.setItemInHand(InteractionHand.MAIN_HAND,RealmCombat.FLYING_SWORD.toStack());
            Cultivation.awardExperience(p,Long.MAX_VALUE);
            for (int i=0;i<3;i++) {
                Cultivation.restoreQi(p,999);
                h.assertTrue(Cultivation.breakthrough(p)==Cultivation.Result.SUCCESS,"Fixture progression");
            }
            Cultivation.restoreQi(p,999);
            h.assertTrue(SwordFlight.toggle(p),"Could not launch");
            var sword = (SwordFlight)p.getVehicle();
            int top = h.getLevel().getMaxBuildHeight();
            sword.setPos(p.getX(),top-3,p.getZ());
            p.setXRot(-90);
            for (int i=0;i<15;i++) { sword.tickCount++; sword.tick(); }
            h.assertTrue(sword.getY()>top-3 && sword.getY()<top-2,"Survival ceiling failed");
            p.setGameMode(GameType.CREATIVE);
            for (int i=0;i<25;i++) { sword.tickCount++; sword.tick(); }
            h.assertTrue(p.getVehicle()==sword && sword.getY()>top+2,"Creative flight stopped at build height");
            sword.discard();
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace="minecraft",template="empty",batch="realm_blocked")
    public static void obstructedFlight(GameTestHelper h) {
        var p = GameTestPlayers.dreamFixture(h);
        try {
            Cultivation.awardExperience(p, Long.MAX_VALUE);
            for (int i=0; i<3; i++) {
                Cultivation.restoreQi(p,999);
                h.assertTrue(Cultivation.breakthrough(p)==Cultivation.Result.SUCCESS,"Fixture progression");
            }
            var floor = place(h,p);
            p.setItemInHand(InteractionHand.MAIN_HAND,RealmCombat.FLYING_SWORD.toStack());
            for (int y=1; y<=6; y++) h.getLevel().setBlockAndUpdate(floor.offset(0,y,1), Blocks.OAK_LEAVES.defaultBlockState());
            Cultivation.restoreQi(p,999);
            int full = Cultivation.get(p).qi();
            for (int trial=0; trial<3; trial++) {
                place(h,p);
                Cultivation.restoreQi(p,999);
                h.assertTrue(SwordFlight.toggle(p), "Could not launch");
                var sword = (SwordFlight)p.getVehicle();
                for (int i=0; i<12; i++) { sword.tickCount++; sword.tick(); }
                var blocked = sword.position();
                for (int i=0; i<20; i++) { sword.tickCount++; sword.tick(); }
                h.assertTrue(blocked.equals(sword.position()) && p.isPassenger() && Cultivation.get(p).qi()==full-3,
                        "Hovering against leaves charged qi or moved");
                if (trial == 1) {
                    p.setYRot(180);
                    for (int i=0; i<10; i++) { sword.tickCount++; sword.tick(); }
                    h.assertTrue(sword.getZ()<blocked.z-1 && Cultivation.get(p).qi()==full-5,"Turn or resumed billing failed");
                    h.getLevel().setBlockAndUpdate(sword.blockPosition().atY(floor.getY()),Blocks.STONE.defaultBlockState());
                    h.assertTrue(SwordFlight.land(p)==1,"Manual landing rejected");
                } else if (trial == 2) {
                    Cultivation.spendQi(p,full-3);
                    p.setYRot(180);
                    for (int i=1; i<=3; i++) h.getLevel().setBlockAndUpdate(floor.offset(0,0,-i),Blocks.STONE.defaultBlockState());
                }
                int before = Cultivation.get(p).qi();
                for (int i=0; i<40 && sword.isAlive(); i++) { sword.tickCount++; sword.tick(); }
                h.assertTrue(!p.isPassenger() && !sword.isAlive() && Cultivation.get(p).qi()==before,
                        "Auto, manual or depleted landing failed in case " + trial);
            }
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    @GameTest(templateNamespace="minecraft",template="empty",batch="realm_maneuvers")
    public static void swordEscape(GameTestHelper h) {
        var pilot = GameTestPlayers.dreamFixture(h);
        var observer = GameTestPlayers.join(h);
        try {
            place(h,pilot);
            pilot.setItemInHand(InteractionHand.MAIN_HAND,RealmCombat.FLYING_SWORD.toStack());
            Cultivation.awardExperience(pilot,Long.MAX_VALUE);
            GameTestPlayers.ascensionRecords(pilot);
            for(int realm=1;realm<=6;realm++) {
                for(int phase=0;phase<3;phase++) {
                    Cultivation.restoreQi(pilot,999);
                    h.assertTrue(Cultivation.breakthrough(pilot)==Cultivation.Result.SUCCESS,"Fixture progression");
                }
                Cultivation.restoreQi(pilot,999);
                place(h,pilot);
                h.assertTrue(SwordFlight.toggle(pilot),"Realm "+realm+" could not mount");
                var blade=(SwordFlight)pilot.getVehicle();
                h.assertTrue(!observer.startRiding(blade) && SwordFlight.dash(observer)==0,"Observer controlled another player's sword");
                int before=Cultivation.get(pilot).qi();
                int cost=realm<3 ? 0 : realm<5 ? 5 : 9;
                h.assertTrue(SwordFlight.dash(pilot)==(cost==0 ? 0 : 1) && Cultivation.get(pilot).qi()==before-cost,
                        "Realm "+realm+" has incorrect maneuver or cost");
                h.assertTrue(SwordFlight.dash(pilot)==0,"Repeated dash succeeded");
                pilot.stopRiding();
                blade.discard();
                // Advance the fixture to the next independent unlock without waiting between cases.
                pilot.removeData(RealmCombat.DASH_READY);
            }
            h.succeed();
        } finally {
            pilot.server.getPlayerList().remove(observer);
            pilot.server.getPlayerList().remove(pilot);
        }
    }

    @GameTest(templateNamespace="minecraft",template="empty",batch="realm_parry")
    public static void counter(GameTestHelper h) {
        var p=GameTestPlayers.dreamFixture(h);
        var attacker=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());
        try {
            place(h,p);
            for(int i=0;i<61;i++) p.tick();
            attacker.moveTo(p.getX(),p.getY(),p.getZ()+1,180,0);
            h.getLevel().addFreshEntity(attacker);
            var body=com.example.examplemod.technique.Techniques.id("iron_frame");
            com.example.examplemod.technique.Techniques.learn(p,body);
            com.example.examplemod.technique.Techniques.equip(p,body,false);
            p.setItemInHand(InteractionHand.MAIN_HAND,RealmCombat.WARD_SWORD.toStack());
            int before = Cultivation.get(p).qi();
            h.assertTrue(RealmCombat.WARD_SWORD.get().use(p.level(),p,InteractionHand.MAIN_HAND).getResult()
                    == net.minecraft.world.InteractionResult.FAIL && Cultivation.get(p).qi() == before, "Low rank used guardian sword");
            Cultivation.awardExperience(p, 100000);
            for (int n = 0; n < 3; n++) {
                Cultivation.restoreQi(p, 10000);
                h.assertTrue(Cultivation.breakthrough(p) == Cultivation.Result.SUCCESS, "Foundation fixture");
            }
            int qi=Cultivation.get(p).qi();
            float hp=p.getHealth();
            RealmCombat.WARD_SWORD.get().use(p.level(),p,InteractionHand.MAIN_HAND);
            h.assertTrue(Cultivation.get(p).qi()==qi-4,"Missing parry cost");
            p.hurt(p.damageSources().mobAttack(attacker),4);
            h.assertTrue(p.getHealth()==hp && Cultivation.get(p).qi()==qi,"Frontal parry or body synergy failed");
            p.invulnerableTime=0;
            p.hurt(p.damageSources().mobAttack(attacker),4);
            h.assertTrue(p.getHealth()<hp,"Parry blocked a second attack");
            h.succeed();
        } finally {
            if(attacker!=null) attacker.discard();
            p.server.getPlayerList().remove(p);
        }
    }

    @GameTest(templateNamespace="minecraft",template="empty",batch="realm_guardian")
    public static void guardian(GameTestHelper h) {
        var p=GameTestPlayers.join(h);
        var boss=RealmCombat.GUARDIAN.get().create(h.getLevel());
        try {
            var floor=place(h,p);
            // Freshly joined server players have sixty ticks of vanilla spawn protection.
            for(int i=0;i<61;i++) p.tick();
            h.assertTrue(boss!=null,"Missing boss");
            boss.moveTo(p.getX(),p.getY(),p.getZ(),0,0);
            h.getLevel().addFreshEntity(boss);
            boss.setTarget(p);
            p.setPos(floor.getX()+.5,p.getY(),floor.getZ()+2.5);
            for(int i=0;i<105;i++) boss.customServerAiStep();
            h.assertTrue(p.getHealth()<p.getMaxHealth(),"Inner pulse did not strike");
            boss.setHealth(boss.getMaxHealth()*.5F);
            p.setHealth(p.getMaxHealth());
            for(int i=0;i<118;i++) boss.customServerAiStep();
            h.assertTrue(boss.phase()==2 && p.getHealth()==p.getMaxHealth(),"Inner area was not safe from outer pulse");
            boss.setHealth(boss.getMaxHealth()*.25F);
            p.setPos(boss.getX(),boss.getY(),boss.getZ()+4);
            p.invulnerableTime=0;
            for(int i=0;i<140;i++) boss.customServerAiStep();
            h.assertTrue(boss.phase()==3 && p.getHealth()<p.getMaxHealth(),"Twin pulse did not strike outer ring");
            h.succeed();
        } finally {
            if (boss!=null) boss.discard();
            p.server.getPlayerList().remove(p);
        }
    }
}
