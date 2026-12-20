package com.example.examplemod.worldgen.dream;

import static com.example.examplemod.worldgen.dream.DreamAtlas.*;
import static com.example.examplemod.DreamRecords.LING_STONE;
import static com.example.examplemod.DreamRecords.LING_SOIL;
import static com.example.examplemod.DreamRecords.LING_GRASS_BLOCK;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/** Samples seeded relief once per column. The vertical scan uses just intervals and materials. */
final class DreamColumn {
    static final ResourceKey<NormalNoise.NoiseParameters> RELIEF = ResourceKey.create(Registries.NOISE,
            ResourceLocation.fromNamespaceAndPath("dreamrecords", "basin_relief"));
    int ground, water = -65, lakeTop = -65, islandBase = 320, islandTop = -65, caveFloor = 320, caveRoof = -65;
    int fallTop = -65, fallBottom = 320, bed = -64;
    Block surface = LING_GRASS_BLOCK.get(), soil = LING_SOIL.get(), rock = LING_STONE.get(), islandSkin = LING_GRASS_BLOCK.get();
    Block caveLining;
    Block islandRock = LING_STONE.get();
    boolean vaultPillar, vaultLight, vaultArch, vaultInlay, archLamp;
    Block islandSoil = LING_SOIL.get();
    int pendant, vein = -65, archDepth;
    final double crag, fleck;
    final UndergroundSite.Slice cavern;

    DreamColumn(int x, int z, RandomState random) {
        DreamAtlas a = DreamAtlas.at(x,z);
        NormalNoise noise = random.getOrCreateNoise(RELIEF);
        double rolling = noise.getValue(x * .47, 0, z * .47);
        double rough = noise.getValue(x * 1.9, 38, z * 1.9);
        crag = noise.getValue(x * 5.6, 83, z * 5.6);
        fleck = noise.getValue(x * 13, 121, z * 13);
        double ridge = Math.clamp(.65 + rolling, 0, 1.6);
        double h = 103 + 38 * rolling + 21 * ridge * ridge + 6 * rough;
        double riverLevel = 79 - Math.clamp(a.x() / 70, -23, 36);
        double shore = a.river() + 7 * rough + 3 * crag;
        double bank = smooth((shore - 13) / 74);
        h += 9 * crag + 3 * fleck + 22 * smooth((rough + .1) * 1.8);
        h = mix(riverLevel - 5 + 9 * smooth(shore / 27), h, bank);
        if (a.river() < 30) water = (int) Math.floor(riverLevel);
        // The entry has a dry terrace between the two mountain shoulders.
        h = mix(h, 91 + 1.5 * rolling, hill(a.x(),a.z(),0,0,115,95));
        // Broad alluvial plain on the outside of the first bend.
        h = mix(h, 85 + 3 * rolling + rough, hill(a.x(),a.z(),230,300,340,160) * bank);
        ground = (int) Math.floor(h);
        if (ground <= water + 1) { surface = Blocks.GRAVEL; soil = Blocks.CLAY; }
        double cloud = 1 - Math.max(Math.max(a.snow(),a.bamboo()), Math.max(a.abyss(),Math.max(a.ruins(),a.palace())));
        double ledgeRadius = radius(a.x(),a.z(),-235,22,75,50);
        double springBank = smooth(Math.abs(a.z() - 22) / 15);
        // Keep a continuous spring channel while breaking the sides into separate spurs.
        double texture = .34 * rough + .23 * crag + .08 * fleck;
        double ledge = 1 - ledgeRadius + texture * springBank;
        double outerIslands = (.52 * rolling + .45 * rough + .18 * crag - .27)
                * smooth((ledgeRadius - 1.1) / .55);
        double spire = Math.max(hill(a.x(),a.z(),-217,-52,21,25),
                hill(a.x(),a.z(),-193,93,15,19));
        outerIslands = Math.max(outerIslands, spire + .09 * crag - .12);
        double island = Math.max(ledge, outerIslands);
        island -= 2 * hill(a.x(),a.z(),0,0,128,105);
        island = island * cloud - (1 - cloud);
        if (island > 0) {
            double mass = Math.sqrt(island);
            double mid = 173 + 7 * rolling + springBank * (11 * rough + 5 * crag + 10 * smooth(spire * 1.7));
            double summit = hill(a.x(),a.z(),-254,8,37,34);
            double tooth = smooth(1 - Math.abs(crag + .45 * rough) * 3);
            islandTop = (int)(mid + mass * (12 + 32 * summit + springBank * (6 * crag + 2 * fleck)));
            islandBase = (int)(mid - 3 - mass * (14 + 22 * tooth + 16 * summit + 6 * fleck));
            vein = islandBase + 2 + (int)(3 * tooth);
            if (tooth > .74 && fleck > .12) pendant = 2 + (int)(11 * fleck);
            if (crag > .28 || summit > .4 || spire > .16) islandRock = Blocks.CALCITE;
            if (spire > .1 || summit > .16) {
                islandSoil = fleck > .12 ? Blocks.MOSS_BLOCK : Blocks.CALCITE;
                if (spire < .53 && summit < .52) islandSkin = islandSoil;
            }
            if (island < .045) islandSkin = Blocks.MOSS_BLOCK;
        }
        // A spring notch in the hanging ledge feeds a waterfall down to the valley.
        double lip = radius(a.x(),a.z(),-167,22,10,5);
        if (lip < 1 && islandTop > ground) {
            fallTop = islandTop;
            islandTop -= 2;
            fallBottom = islandTop + 1;
        }
        if (a.x() >= -168 && a.x() <= -160 && Math.abs(a.z() - 22) < 2.5) {
            fallTop = Math.max(islandTop + 1, 173 + (int)(7 * rolling));
            fallBottom = islandTop >= ground ? islandTop + 1 : ground + 1;
        }
        shapeRegions(a, rolling, rough);
        // A gently climbing moonstone walk links the shared landing and the main gate.
        if (z <= -6 && z >= -80 && Math.abs(x) < 38) {
            double distance = Math.abs(x - com.example.examplemod.sect.SectSites.walkX(z));
            double slope = com.example.examplemod.sect.SectSites.walkY(z);
            ground = (int)Math.round(mix(ground, slope, smooth((26 - distance) / 22) * smooth((-z - 5) / 9.0)));
            if (distance < 8) {
                ground = (int)Math.round(slope);
                water = fallTop = islandTop = -65;
                surface = distance < 2.5 ? (fleck > .18 ? Blocks.CALCITE : Blocks.SMOOTH_QUARTZ)
                        : Math.floorMod(z, 9) == 0 ? Blocks.PEARLESCENT_FROGLIGHT : Blocks.MOSS_BLOCK;
            }
        }
        shapeSectTerrace(x, z);
        shapeSanctuaryTerrace(x, z);
        cavern = UndergroundSite.near(x,z).slice(x,z,this,rough);
    }

    private void shapeSanctuaryTerrace(int x, int z) {
        var site = com.example.examplemod.exploration.Sanctuary.nearby(x, z, 36);
        if (site == null) return;
        int radius = Math.max(Math.abs(site.dx(x)), Math.abs(site.dz(z)));
        double weight = smooth((36 - radius) / 23.0);
        if (site == com.example.examplemod.exploration.Sanctuary.SKY) {
            islandTop = (int)Math.round(mix(islandTop, site.floor, weight));
            if (radius <= 13) islandBase = Math.min(islandBase, site.floor - 8);
        } else {
            ground = (int)Math.round(mix(ground, site.floor, weight));
        }
        if (radius <= 14) {
            if (radius <= 9) {
                surface = site == com.example.examplemod.exploration.Sanctuary.SNOW ? Blocks.SNOW_BLOCK : soil;
            }
            water = lakeTop = fallTop = -65;
            if (site != com.example.examplemod.exploration.Sanctuary.SKY) islandTop = -65;
        }
    }

    private void shapeSectTerrace(int x, int z) {
        var sect = com.example.examplemod.sect.SectSites.nearby(x, z);
        if (sect == null) return;
        int outside = com.example.examplemod.sect.SectSites.distance(sect, x, z);
        if (outside > 0) {
            double weight = smooth(1 - outside / (double)com.example.examplemod.sect.SectSites.MARGIN);
            ground = (int)Math.round(mix(ground, sect.floor, weight));
            if (outside > 6) return;
        } else ground = sect.floor;
        // Plant the courtyards ourselves so biome trees cannot grow through roofs.
        surface = Blocks.ANDESITE;
        soil = LING_SOIL.get();
        water = islandTop = lakeTop = fallTop = -65;
    }

    private void shapeRegions(DreamAtlas a, double rolling, double rough) {
        if (a.bamboo() > 0) {
            double creekLevel = 68 + Math.clamp((a.z() - 160) / 125, 0, 13);
            double hill = 103 + 25 * rolling + 12 * rough + 6 * crag + 2 * fleck;
            double bend = a.creek() + 8 * rough + 3 * crag;
            double karst = smooth((crag + .55 * rough - .09) * 1.85);
            // Broader wooded saddles separate the creek spires from the deep canopy.
            double forest = smooth((a.z() - 990) / 145);
            karst = mix(karst, .55 * smooth((rough + .3 * rolling) * 2), forest);
            double valley = mix(creekLevel - 4 + 7 * smooth(bend / 16), hill + 32 * karst,
                    smooth((bend - 10) / 65));
            // Fade the tributary into the main river at its mouth.
            double bank = smooth((a.river() - 10) / 58);
            ground = (int) mix(ground, valley, smooth(a.bamboo() * 4) * bank);
            if (a.creek() < 24 && a.bamboo() > .12 && bank > .3) water = (int)creekLevel;
            if (a.bamboo() > .17 && bend > 35 && karst > .08 && forest < .7) {
                soil = fleck > .08 ? Blocks.TUFF : LING_STONE.get();
                if (karst < .8) surface = fleck > -.05 ? Blocks.MOSS_BLOCK : soil;
            }
            if (water >= ground) { surface = Blocks.GRAVEL; soil = Blocks.CLAY; }
        }
        if (a.snow() > 0) snowfield(a, rolling, rough);
        if (a.ruins() > 0) ruinedHarbor(a, rolling, rough);
        if (a.palace() > 0) celestialShelf(a, rolling, rough);
        if (a.abyss() > 0) terminalBasin(a, rolling, rough);

    }

    private void snowfield(DreamAtlas a, double rolling, double rough) {
        double ridge = smooth(1 - Math.abs(rough + .48 * crag) * 2.3);
        double crest = Math.min(302, 215 + 37 * rolling + 37 * ridge + 17 * crag + 6 * fleck);
        double glacier = smooth(1 - (a.icePass() + 15 * rough + 8 * crag) / 128);
        double trough = 178 + .065 * (-a.x() - 900) + 6 * rolling;
        double elevation = mix(crest, trough + 5 * crag + 2 * fleck, glacier * .89);
        ground = (int)mix(ground, elevation, smooth(a.snow() * 2));
        if (a.snow() < .18 || ground < 144) return;
        surface = glacier > .76 ? Blocks.BLUE_ICE : Blocks.SNOW_BLOCK;
        if (glacier < .7 && ridge < .42 && crag + .4 * fleck > .08) surface = Blocks.CALCITE;
        if (glacier > .65 && crag + fleck > .16) surface = Blocks.PACKED_ICE;
        soil = glacier > .45 ? Blocks.PACKED_ICE : LING_STONE.get();
        // Cross-section of the meltwater gallery. The eastern tail breaches the ice face.
        double along = (a.x() + 900) / 315;
        double arch = 1 - along * along - Math.pow(a.icePass() / 33, 2);
        double size = Math.sqrt(Math.max(0, arch));
        int axis = (int)(143 + 6 * rolling + 3 * along);
        int galleryFloor = axis - (int)(11 * size);
        if (arch > 0) {
            caveFloor = galleryFloor;
            caveRoof = axis + (int)((24 + 8 * crag + 4 * fleck) * size);
            caveLining = Blocks.PACKED_ICE;
            soil = Blocks.PACKED_ICE;
        }
        // The outwash slope extends past the cave shell and rejoins the mountainside.
        double mouth = smooth((a.x() + 830) / 120) * smooth(1 - a.icePass() / 54)
                * smooth((-510 - a.x()) / 80);
        ground = (int)mix(ground, galleryFloor - 2 + .16 * Math.max(0, a.x() + 710), mouth);
        if (mouth > .55) surface = Blocks.PACKED_ICE;
    }

    private void ruinedHarbor(DreamAtlas a, double rolling, double rough) {
        double fault = Math.abs(Math.sin(a.x() / 80 + a.z() / 110 + .3 * rolling));
        double terrace = 74 + 13 * rolling + 5 * rough + 6 * crag + 2 * fleck
                - 20 * smooth(1 - (fault + .11 * crag) * 5);
        double bank = smooth((a.river() - 12) / 56);
        double mix = smooth(a.ruins() * 2.5) * bank;
        ground = (int)mix(ground, terrace, mix);
        if (a.ruins() < .18) return;
        if (ground > water) {
            surface = fault < .16 ? Blocks.TUFF : (a.z() > 310 ? LING_SOIL.get() : Blocks.MOSS_BLOCK);
            soil = Blocks.TUFF;
        }
        // Eroded quay foundations follow the old shore above the flood line.
        double quayX = a.x() - 1450;
        double quayZ = a.z() - 228 - 7 * Math.sin(quayX / 70);
        if (Math.abs(quayX) < 110 && Math.abs(quayZ) < 17 && a.river() > 24) {
            double shoulder = smooth((17 - Math.abs(quayZ)) / 7) * smooth((110 - Math.abs(quayX)) / 14);
            ground = (int)mix(ground, 72 + 3 * rough, shoulder);
            if (shoulder > .5) {
                surface = rough > .1 ? Blocks.MOSSY_STONE_BRICKS : Blocks.CRACKED_STONE_BRICKS;
                soil = Blocks.STONE_BRICKS;
            }
        }
        if (a.crypt() >= 1.14) return;
        double dx = a.x() - 1450, dz = a.z() - 160;
        double ramp = smooth((dx - 25) / 75) * smooth((95 - dx) / 14) * smooth((13 - Math.abs(dz)) / 7);
        ground = (int)mix(ground, 25, ramp);
        if (a.crypt() >= 1) return;
        caveFloor = 23 + (int)(2 * a.crypt());
        caveRoof = 42 - (int)(9 * a.crypt() * a.crypt());
        if (dx > 24 && Math.abs(dz) < 7) caveRoof += (int)(37 * smooth((dx - 24) / 55));
        caveLining = Blocks.DEEPSLATE_BRICKS;
        int gx = Math.floorMod((int)dx + 8, 16), gz = Math.floorMod((int)dz + 8, 16);
        vaultPillar = gx < 3 && gz < 3 && a.crypt() < .82;
        vaultLight = (gx == 1 && gz == 2 || gz == 1 && gx == 2) && a.crypt() < .82;
        vaultArch = (gx == 1 || gz == 1) && a.crypt() < .88;
        int offset = gx == 1 ? gz : gx;
        archDepth = 1 + Math.max(0, 5 - Math.min(offset - 1, 17 - offset));
        archLamp = vaultArch && offset == 9;
        vaultInlay = (gx == 4 || gz == 4) && a.crypt() < .93;
    }

    private void celestialShelf(DreamAtlas a, double rolling, double rough) {
        // A grounded high ridge runs up the southern shoulder beneath and into the cantilever.
        double spine = smooth(1 - Math.abs(a.x() - 1420 - 105 * Math.sin((a.z() + 740) / 180)) / 138);
        double climb = smooth((160 - a.z()) / 880);
        ground = (int)mix(ground, 79 + climb * 151 + 5 * rolling, spine * smooth(a.palace() * 3));
        double shelf = 1 - radius(a.x(),a.z(),1420,-740,310,221) + .17 * rolling + .16 * rough + .09 * crag;
        double satellite = 1 - radius(a.x(),a.z(),1055,-835,83,76) + .2 * rough + .14 * crag;
        shelf = Math.max(shelf, satellite);
        if (shelf <= 0) return;
        double mass = Math.sqrt(shelf);
        double datum = 218 + 5 * rolling;
        double keel = 1 - Math.abs(Math.sin(a.x() / 59 + rolling * 2) * Math.cos(a.z() / 72 + rough));
        islandBase = (int)(datum - mass * (31 + 38 * keel * keel + 8 * rough));
        islandTop = (int)(datum + 14 * mass + mass * (10 * rough + 5 * crag + 2 * fleck));
        islandRock = Blocks.CALCITE;
        islandSoil = Blocks.CALCITE;
        vein = -65;
        pendant = 0;
        islandSkin = shelf > .12 ? LING_GRASS_BLOCK.get() : Blocks.CALCITE;
        if (a.tarn() < 1.52) {
            double coast = a.tarn() + (.24 * rough + .17 * crag + .05 * fleck) * smooth(a.tarn() * 2);
            double rim = smooth((coast - .64) / .52);
            double isle = hill(a.x(),a.z(),1381,-756,32,23);
            double stack = hill(a.x(),a.z(),1439,-778,17,14);
            double lakeBed = mix(214 + 3 * crag, 231 + 6 * rough + 3 * crag, rim)
                    + (18 + 6 * crag) * isle + 26 * stack;
            islandTop = (int)mix(lakeBed, islandTop, smooth((a.tarn() - 1.24) / .28));
            ground = Math.min(ground, islandTop);
            if (islandTop <= 222 && a.tarn() < 1.25) {
                lakeTop = 222;
                islandSkin = fleck > .37 && crag > .12 ? Blocks.SEA_LANTERN
                        : crag < -.18 ? Blocks.PRISMARINE : Blocks.CALCITE;
            } else if (islandTop <= 225 || stack > .35) {
                islandSkin = Blocks.CALCITE;
            }
        }
    }

    private void terminalBasin(DreamAtlas a, double rolling, double rough) {
        double weight = smooth(a.abyss() * 2.1);
        double shore = 29 + 11 * rolling + 5 * rough + 6 * crag + 2 * fleck;
        double rib = smooth(1 - Math.abs(a.rift() - 66 - rough * 5) / 22);
        ground = (int)mix(ground, shore + 15 * rib, weight);
        if (a.abyss() < .14) return;
        water = Math.max(water, 26);
        surface = ground < 31 ? Blocks.GRAVEL : Blocks.BASALT;
        soil = Blocks.BLACKSTONE;
        rock = Blocks.DEEPSLATE;
        // A dry basalt lip separates the tidal pools from a deep fault trough.
        double fault = a.rift() + rough * 4 + smooth(a.rift() / 24) * (11 * crag + 3 * fleck);
        double cut = smooth((51 - fault) / 40) * smooth((a.abyss() - .22) / .45);
        if (cut <= 0) return;
        ground = (int)mix(ground, -46 + 6 * rolling, cut);
        if (cut > .1 && cut < .93) {
            ground += (int)(19 * smooth((crag + .5 * fleck - .1) * 2) * Math.sin(Math.PI * cut));
            surface = fleck > .32 ? Blocks.AMETHYST_BLOCK : Blocks.POLISHED_BASALT;
            soil = Blocks.BASALT;
        }
        if (a.abyss() > .34) water = -65;
        // Only the deepest interior breaks the bedrock. The adjoining talus slopes lead back out.
        double opening = smooth((11 - fault) / 10) * smooth((a.abyss() - .56) / .22);
        ground = (int)mix(ground, -70, opening);
        if (ground < -64) bed = -65;
    }

    int top() { return Math.max(Math.max(ground,water), Math.max(lakeTop, Math.max(islandTop,fallTop))); }

    BlockState at(int y) {
        if (cavern != null && y>=cavern.floor() && y<=cavern.ceiling()
                && (y<=Math.max(ground,water) || (y>=islandBase && y<=islandTop))) return cavern.at(y);
        Block block;
        if (y < bed) block = Blocks.AIR;
        else if (y == bed) block = Blocks.BEDROCK;
        else if (y >= islandBase && y <= islandTop) block = y == islandTop ? islandSkin : y >= islandTop - 2 ? islandSoil
                : y == vein ? Blocks.AMETHYST_BLOCK : islandRock;
        else if (pendant > 0 && islandTop >= islandBase && y < islandBase && y >= islandBase - pendant && y > ground)
            block = y == islandBase - pendant ? Blocks.PEARLESCENT_FROGLIGHT : Blocks.AMETHYST_BLOCK;
        else if (y > islandTop && y <= lakeTop) block = Blocks.WATER;
        else if (y <= ground) {
            if (y > caveFloor && y < caveRoof) {
                if (vaultLight && y == caveFloor + 4) block = Blocks.OCHRE_FROGLIGHT;
                else if (vaultPillar) block = y <= caveFloor + 2 || y >= caveRoof - 3
                        ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.DEEPSLATE_TILES;
                else if (vaultArch && y >= caveRoof - archDepth) block = Blocks.POLISHED_TUFF;
                else if (archLamp && y == caveRoof - 2) block = Blocks.OCHRE_FROGLIGHT;
                else if (caveLining == Blocks.PACKED_ICE && (y == caveFloor + 1 || y == caveRoof - 1)) block = Blocks.BLUE_ICE;
                else block = Blocks.AIR;
            }
            else if (vaultInlay && y == caveFloor) block = Blocks.DARK_PRISMARINE;
            else if (caveLining != null && (y == caveFloor || y == caveRoof)) block = caveLining;
            else if (y == ground) block = surface;
            else if (y >= ground - 3) block = soil;
            else block = rock;
        } else if (y <= water || (y >= fallBottom && y <= fallTop)) block = Blocks.WATER;
        else block = Blocks.AIR;
        return block.defaultBlockState();
    }
}
