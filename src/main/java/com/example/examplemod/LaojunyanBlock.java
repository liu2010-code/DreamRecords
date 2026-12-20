package com.example.examplemod;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import com.google.gson.Gson;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.Explosion;

/** Each state is one local slice of the same carving. Part zero is its front foot. */
public class LaojunyanBlock extends Block {
    private record Piece(BlockPos offset, VoxelShape shape) {}
    public static int[][] layout(Direction facing) {
        Piece[] pieces = LAYOUT[facing.get2DDataValue()];
        int[][] result = new int[pieces.length][3];
        for (int i = 0; i < pieces.length; i++) result[i] = new int[] { pieces[i].offset().getX(), pieces[i].offset().getY(), pieces[i].offset().getZ() };
        return result;
    }
    private static final Piece[][] LAYOUT = loadLayout();
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, LAYOUT[0].length - 1);

    public LaojunyanBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.SOUTH).setValue(PART, 0));
    }

    private static Piece[][] loadLayout() {
        try (var reader = new InputStreamReader(Objects.requireNonNull(
                LaojunyanBlock.class.getResourceAsStream("/laojunyan/layout.json")), StandardCharsets.UTF_8)) {
            int[][] rows = new Gson().fromJson(reader, int[][].class);
            Piece[][] layout = new Piece[4][rows.length];
            for (Direction face : Direction.Plane.HORIZONTAL) {
                for (int i = 0; i < rows.length; i++) {
                    int[] row = rows[i];
                    BlockPos offset = rotate(row[0], row[1], row[2], face);
                    VoxelShape shape = Shapes.empty();
                    for (int bit = 0; bit < 8; bit++) {
                        if ((row[3] & (1 << bit)) == 0) continue;
                        // Rotate the half-cell centres around the centre of this block.
                        BlockPos octant = rotate(2 * (bit >> 2) - 1, (bit >> 1) & 1, 2 * (bit & 1) - 1, face);
                        int x = (octant.getX() + 1) * 4;
                        int y = octant.getY() * 8;
                        int z = (octant.getZ() + 1) * 4;
                        shape = Shapes.or(shape, Block.box(x, y, z, x + 8, y + 8, z + 8));
                    }
                    layout[face.get2DDataValue()][i] = new Piece(offset, shape.optimize());
                }
            }
            return layout;
        } catch (java.io.IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private static BlockPos rotate(int x, int y, int z, Direction face) {
        return switch (face) {
            case SOUTH -> new BlockPos(x, y, z);
            case WEST -> new BlockPos(-z, y, x);
            case NORTH -> new BlockPos(-x, y, -z);
            case EAST -> new BlockPos(z, y, -x);
            default -> throw new IllegalArgumentException("Horizontal facing required");
        };
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        LingAuraParticles.animate(level, pos, random, 0.25F);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return LAYOUT[state.getValue(FACING).get2DDataValue()][state.getValue(PART)].shape();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos root = context.getClickedPos();
        if (context.getClickedFace() != Direction.UP || !level.getBlockState(root.below()).isFaceSturdy(level, root.below(), Direction.UP)) return null;
        Direction front = context.getHorizontalDirection().getOpposite();
        BlockState base = defaultBlockState().setValue(FACING, front);
        Piece[] layout = LAYOUT[front.get2DDataValue()];
        for (int i = 0; i < layout.length; i++) {
            BlockPos pos = root.offset(layout[i].offset());
            if (level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(pos) || !level.hasChunkAt(pos)) return null;
            BlockState old = level.getBlockState(pos);
            if (!old.canBeReplaced() || !old.getFluidState().isEmpty()) return null;
            if (context.getPlayer() != null && !context.getPlayer().mayUseItemAt(pos, Direction.UP, context.getItemInHand())) return null;
            if (!level.isUnobstructed(base.setValue(PART, i), pos, CollisionContext.empty())) return null;
        }
        return base;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos root, BlockState state, LivingEntity placer, ItemStack stack) {
        if (level.isClientSide) return;
        Piece[] layout = LAYOUT[state.getValue(FACING).get2DDataValue()];
        for (int i = 1; i < layout.length; i++) {
            level.setBlock(root.offset(layout[i].offset()), state.setValue(PART, i), Block.UPDATE_ALL);
        }
    }

    static BlockPos rootOf(BlockPos partPos, BlockState state) {
        var pieces = LAYOUT[state.getValue(FACING).get2DDataValue()];
        return partPos.subtract(pieces[state.getValue(PART)].offset());
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        super.onRemove(state, level, pos, replacement, moved);
        if (replacement.is(this) || !(level instanceof ServerLevel)) return;
        int part = state.getValue(PART);
        Piece[] layout = LAYOUT[state.getValue(FACING).get2DDataValue()];
        BlockPos root = rootOf(pos, state);
        BlockState base = state.setValue(PART, 0);
        if (part != 0) {
            if (level.getBlockState(root) == base) level.removeBlock(root, false);
            return;
        }
        DreamGate.closeAt((ServerLevel) level, root);
        // The root has already disappeared. Removing its remaining parts won't recurse.
        for (int i = 1; i < layout.length; i++) {
            BlockPos other = root.offset(layout[i].offset());
            if (level.getBlockState(other) == base.setValue(PART, i)) level.removeBlock(other, false);
        }
    }
}
