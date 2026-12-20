package com.example.examplemod.heritage;

import com.example.examplemod.cloudcompass.CompassSite;

import net.minecraft.core.BlockPos;

/**
 * Surveyed template-local block positions, compact and legacy respectively. Each row contains the
 * guide, ordinary caches, hidden cache and treasury in order.
 */
public enum Landmark {
    GUANDI(
            new BlockPos[] {
                new BlockPos(72, 3, 96),
                new BlockPos(55, 3, 83),
                new BlockPos(115, 3, 66),
                new BlockPos(88, 3, 118),
                new BlockPos(128, 3, 36),
                new BlockPos(62, 3, 28)
            },
            new BlockPos[] {
                new BlockPos(122, 4, 163),
                new BlockPos(93, 4, 141),
                new BlockPos(195, 4, 112),
                new BlockPos(150, 4, 201),
                new BlockPos(218, 4, 61),
                new BlockPos(105, 4, 48)
            }),
    KAIYUAN(
            new BlockPos[] {
                new BlockPos(36, 1, 32),
                new BlockPos(28, 2, 27),
                new BlockPos(129, 2, 28),
                new BlockPos(137, 2, 126),
                new BlockPos(32, 2, 44),
                new BlockPos(75, 2, 23)
            },
            new BlockPos[] {
                new BlockPos(61, 1, 54),
                new BlockPos(48, 2, 41),
                new BlockPos(219, 2, 42),
                new BlockPos(233, 2, 214),
                new BlockPos(54, 2, 81),
                new BlockPos(127, 2, 32)
            }),
    QINGJING(
            new BlockPos[] {
                new BlockPos(87, 1, 64),
                new BlockPos(56, 1, 62),
                new BlockPos(133, 1, 56),
                new BlockPos(79, 1, 38),
                new BlockPos(49, 1, 60)
            },
            new BlockPos[] {
                new BlockPos(139, 1, 102),
                new BlockPos(90, 1, 99),
                new BlockPos(212, 1, 90),
                new BlockPos(126, 1, 61),
                new BlockPos(78, 1, 96)
            }),
    CAOAN(
            new BlockPos[] {
                new BlockPos(49, 13, 47),
                new BlockPos(41, 14, 40),
                new BlockPos(69, 14, 41),
                new BlockPos(41, 14, 30),
                new BlockPos(61, 14, 26)
            },
            new BlockPos[] {
                new BlockPos(70, 18, 67),
                new BlockPos(59, 19, 57),
                new BlockPos(98, 19, 58),
                new BlockPos(58, 19, 43),
                new BlockPos(87, 19, 39)
            });
    private final BlockPos[] compact, legacy;

    Landmark(BlockPos[] compact, BlockPos[] legacy) {
        this.compact = compact;
        this.legacy = legacy;
    }

    public int size() {
        return compact.length;
    }

    public BlockPos point(boolean original, int index) {
        return (original ? legacy : compact)[index];
    }

    public boolean inside(BlockPos local, boolean original) {
        for (BlockPos p : original ? legacy : compact) {
            int dx = local.getX() - p.getX(), dz = local.getZ() - p.getZ();
            int radius = original ? 19 : 12;
            if (Math.abs(local.getY() - p.getY()) <= 2 && dx * dx + dz * dz <= radius * radius)
                return true;
        }
        return false;
    }

    public CompassSite site() {
        return CompassSite.valueOf(name());
    }
}
