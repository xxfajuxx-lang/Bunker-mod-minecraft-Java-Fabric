package de.nuclearwinter.conduit;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Sichtbare Industrie-Leitung. Verbindet sich nur mit passender Leitungsart. */
public class PipeBlock extends Block implements ConduitCarrier {
    private static final Map<Direction, BooleanProperty> SIDES = Map.of(
            Direction.NORTH, BlockStateProperties.NORTH, Direction.SOUTH, BlockStateProperties.SOUTH,
            Direction.EAST, BlockStateProperties.EAST, Direction.WEST, BlockStateProperties.WEST,
            Direction.UP, BlockStateProperties.UP, Direction.DOWN, BlockStateProperties.DOWN);

    private final ConduitType type;

    public PipeBlock(Properties properties, ConduitType type) {
        super(properties);
        this.type = type;
        BlockState state = stateDefinition.any();
        for (BooleanProperty side : SIDES.values()) {
            state = state.setValue(side, false);
        }
        registerDefaultState(state);
    }

    @Override
    public boolean carries(ConduitType other) {
        return type == other;
    }

    private boolean connectsTo(BlockState neighbor) {
        return neighbor.getBlock() instanceof ConduitCarrier carrier && carrier.carries(type);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.NORTH, BlockStateProperties.SOUTH, BlockStateProperties.EAST,
                BlockStateProperties.WEST, BlockStateProperties.UP, BlockStateProperties.DOWN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction dir : Direction.values()) {
            BlockPos next = context.getClickedPos().relative(dir);
            state = state.setValue(SIDES.get(dir), connectsTo(context.getLevel().getBlockState(next)));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
            BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        return state.setValue(SIDES.get(direction), connectsTo(neighbor));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = Block.box(5, 5, 5, 11, 11, 11);
        for (Direction dir : Direction.values()) {
            if (!state.getValue(SIDES.get(dir))) continue;
            shape = Shapes.or(shape, Block.box(
                    dir == Direction.WEST ? 0 : dir == Direction.EAST ? 11 : 5,
                    dir == Direction.DOWN ? 0 : dir == Direction.UP ? 11 : 5,
                    dir == Direction.NORTH ? 0 : dir == Direction.SOUTH ? 11 : 5,
                    dir == Direction.WEST ? 5 : dir == Direction.EAST ? 16 : 11,
                    dir == Direction.DOWN ? 5 : dir == Direction.UP ? 16 : 11,
                    dir == Direction.NORTH ? 5 : dir == Direction.SOUTH ? 16 : 11));
        }
        return shape;
    }
}
