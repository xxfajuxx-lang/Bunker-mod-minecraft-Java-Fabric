package de.nuclearwinter.item;

import de.nuclearwinter.conduit.ConduitCarrier;
import de.nuclearwinter.conduit.ConduitType;
import de.nuclearwinter.room.FloodFill;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Rechtsklick auf Leitung: Netzprüfung. Rechtsklick auf Wand/Boden: Raumprüfung. */
public class AnalyzerItem extends Item {
    private static final int ROOM_LIMIT = 20_000;
    private static final int NET_LIMIT = 4_096;

    public AnalyzerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide() || !(context.getPlayer() instanceof ServerPlayer player)) {
            return InteractionResult.SUCCESS;
        }
        BlockPos clicked = context.getClickedPos();
        if (level.getBlockState(clicked).getBlock() instanceof ConduitCarrier carrier) {
            for (ConduitType type : ConduitType.values()) {
                if (carrier.carries(type)) scanNetwork(player, level, clicked, type);
            }
        } else {
            scanRoom(player, level, clicked.relative(context.getClickedFace()));
        }
        return InteractionResult.SUCCESS;
    }

    private static void scanNetwork(ServerPlayer player, Level level, BlockPos start, ConduitType type) {
        FloodFill.Result net = FloodFill.run(level, start, NET_LIMIT,
                pos -> level.getBlockState(pos).getBlock() instanceof ConduitCarrier c && c.carries(type));
        player.sendSystemMessage(Component.translatable("nuclearwinter.net",
                Component.translatable("nuclearwinter.type." + type.id()), net.cells().size())
                .withStyle(type.color));
        if (!net.complete()) {
            player.sendSystemMessage(Component.translatable("nuclearwinter.net.partial").withStyle(ChatFormatting.GOLD));
        }
    }

    /** Luft fließt durch alles, was kein voller Block und keine geschlossene Tür ist. */
    private static boolean airPasses(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.hasProperty(BlockStateProperties.OPEN) && !state.getValue(BlockStateProperties.OPEN)) return false;
        return !state.isCollisionShapeFullBlock(level, pos);
    }

    private static void scanRoom(ServerPlayer player, Level level, BlockPos start) {
        if (!airPasses(level, start)) return;
        FloodFill.Result room = FloodFill.run(level, start, ROOM_LIMIT, pos -> airPasses(level, pos));
        BlockPos sky = room.skyOpening();
        if (room.unloaded()) {
            player.sendSystemMessage(Component.translatable("nuclearwinter.room.unloaded").withStyle(ChatFormatting.GOLD));
        } else if (room.limitReached() || sky != null) {
            player.sendSystemMessage(Component.translatable("nuclearwinter.room.open", ROOM_LIMIT).withStyle(ChatFormatting.RED));
        } else {
            player.sendSystemMessage(Component.translatable("nuclearwinter.room.sealed", room.cells().size()).withStyle(ChatFormatting.AQUA));
        }
        if (sky != null) {
            player.sendSystemMessage(Component.translatable("nuclearwinter.room.leak",
                    sky.getX(), sky.getY(), sky.getZ()).withStyle(ChatFormatting.YELLOW));
        }
    }
}
