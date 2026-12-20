package com.example.examplemod.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * 古代圣人石雕像特征生成器
 * 根据图片中的坐姿圣人雕像建模
 */
public class AncientSageStatueFeature extends Feature<NoneFeatureConfiguration> {

    public AncientSageStatueFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos pos = context.origin();
        RandomSource random = context.random();

        // 检查是否有足够的空间
        if (!isAreaSuitable(level, pos)) {
            return false;
        }

        // 主要材质
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState mossCarpet = Blocks.MOSS_CARPET.defaultBlockState();

        // 根据风化程度随机选择方块
        BlockState mainMaterial = random.nextFloat() < 0.7f ? stone : andesite;

        // 生成基座（y=0到y=2）
        buildBase(level, pos, mainMaterial, mossyCobble, random);

        // 生成下半身和腿部（y=2到y=6）
        buildLowerBody(level, pos, mainMaterial, random);

        // 生成上半身和手臂（y=6到y=10）
        buildUpperBody(level, pos, mainMaterial, random);

        // 生成头部和帽子（y=10到y=13）
        buildHead(level, pos, mainMaterial, random);

        // 添加苔藓和风化细节
        addWeathering(level, pos, mossyCobble, mossCarpet, random);

        return true;
    }

    private boolean isAreaSuitable(WorldGenLevel level, BlockPos pos) {
        // 检查下方是否有坚实地面
        if (!level.getBlockState(pos.below()).isSolid()) {
            return false;
        }

        // 检查周围是否有足够空间
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                for (int y = 0; y < 14; y++) {
                    BlockPos checkPos = pos.offset(x, y, z);
                    if (!level.getBlockState(checkPos).isAir() &&
                        !level.getBlockState(checkPos).canBeReplaced()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * 构建基座（y=0到y=2）
     */
    private void buildBase(WorldGenLevel level, BlockPos pos, BlockState main, BlockState mossy, RandomSource random) {
        // 第一层基座 - 圆形底座
        for (int y = 0; y <= 1; y++) {
            for (int x = -4; x <= 4; x++) {
                for (int z = -4; z <= 4; z++) {
                    double dist = Math.sqrt(x * x + z * z);
                    if (dist <= 4.5) {
                        BlockState block = random.nextFloat() < 0.2f ? mossy : main;
                        setBlock(level, pos.offset(x, y, z), block);
                    }
                }
            }
        }

        // 第二层基座 - 稍小的圆形
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                double dist = Math.sqrt(x * x + z * z);
                if (dist <= 3.5) {
                    setBlock(level, pos.offset(x, 2, z), main);
                }
            }
        }
    }

    /**
     * 构建下半身和腿部（y=2到y=6）
     */
    private void buildLowerBody(WorldGenLevel level, BlockPos pos, BlockState main, RandomSource random) {
        // 腿部轮廓 - 盘腿坐姿
        for (int y = 3; y <= 6; y++) {
            int radius = 3;
            if (y >= 5) radius = 2;

            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    double dist = Math.sqrt(x * x + z * z);
                    if (dist <= radius + 0.5) {
                        setBlock(level, pos.offset(x, y, z), main);
                    }
                }
            }
        }

        // 前方腿部突出（盘腿效果）
        for (int y = 3; y <= 4; y++) {
            setBlock(level, pos.offset(0, y, 3), main);
            setBlock(level, pos.offset(1, y, 3), main);
            setBlock(level, pos.offset(-1, y, 3), main);
            setBlock(level, pos.offset(0, y, 4), main);
        }
    }

    /**
     * 构建上半身、手臂和胡须（y=6到y=10）
     */
    private void buildUpperBody(WorldGenLevel level, BlockPos pos, BlockState main, RandomSource random) {
        // 躯干主体
        for (int y = 7; y <= 10; y++) {
            int width = y <= 8 ? 2 : 2;
            for (int x = -width; x <= width; x++) {
                for (int z = -2; z <= 1; z++) {
                    setBlock(level, pos.offset(x, y, z), main);
                }
            }
        }

        // 手臂 - 左右两侧
        for (int y = 7; y <= 9; y++) {
            // 左臂
            setBlock(level, pos.offset(-3, y, 0), main);
            setBlock(level, pos.offset(-3, y, 1), main);

            // 右臂
            setBlock(level, pos.offset(3, y, 0), main);
            setBlock(level, pos.offset(3, y, 1), main);
        }

        // 手持书卷 - 前方
        for (int y = 8; y <= 9; y++) {
            setBlock(level, pos.offset(0, y, 2), main);
            setBlock(level, pos.offset(1, y, 2), main);
            setBlock(level, pos.offset(-1, y, 2), main);
        }

        // 长胡须 - 从下巴垂落到胸前
        for (int y = 9; y >= 6; y--) {
            setBlock(level, pos.offset(0, y, 2), main);
            if (y >= 7) {
                setBlock(level, pos.offset(0, y, 3), main);
            }
        }
    }

    /**
     * 构建头部和帽子（y=10到y=13）
     */
    private void buildHead(WorldGenLevel level, BlockPos pos, BlockState main, RandomSource random) {
        // 头部主体（y=10-11）
        for (int y = 10; y <= 11; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    setBlock(level, pos.offset(x, y, z), main);
                }
            }
        }

        // 耳朵突出
        setBlock(level, pos.offset(-2, 10, 0), main);
        setBlock(level, pos.offset(2, 10, 0), main);

        // 帽子（y=12-13）
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (Math.abs(x) <= 1 || Math.abs(z) <= 1) {
                    setBlock(level, pos.offset(x, 12, z), main);
                }
            }
        }

        // 帽顶
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                setBlock(level, pos.offset(x, 13, z), main);
            }
        }
    }

    /**
     * 添加苔藓和风化效果
     */
    private void addWeathering(WorldGenLevel level, BlockPos pos, BlockState mossy, BlockState carpet, RandomSource random) {
        // 在雕像表面随机添加苔藓
        for (int y = 0; y <= 13; y++) {
            for (int x = -5; x <= 5; x++) {
                for (int z = -5; z <= 5; z++) {
                    BlockPos checkPos = pos.offset(x, y, z);
                    if (level.getBlockState(checkPos).isAir()) {
                        // 检查周围是否有石头方块
                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dz = -1; dz <= 1; dz++) {
                                BlockPos nearPos = checkPos.offset(dx, 0, dz);
                                if (!level.getBlockState(nearPos).isAir() && random.nextFloat() < 0.15f) {
                                    // 20%概率替换为苔藓石
                                    if (random.nextFloat() < 0.5f) {
                                        setBlock(level, nearPos, mossy);
                                    }
                                    // 10%概率在顶部添加苔藓地毯
                                    if (random.nextFloat() < 0.3f && level.getBlockState(nearPos.above()).isAir()) {
                                        setBlock(level, nearPos.above(), carpet);
                                    }
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
