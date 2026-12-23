package de.nuclearwinter.room;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

/** Begrenzte Breitensuche. Läuft nur auf Anforderung und lädt keine Chunks. */
public final class FloodFill {
    public record Result(Set<BlockPos> cells, boolean limitReached, boolean unloaded, BlockPos skyOpening) {
        public boolean complete() {
            return !limitReached && !unloaded;
        }
    }

    public static Result run(Level level, BlockPos start, int limit, Predicate<BlockPos> passable) {
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.add(start.immutable());
        queue.add(start.immutable());
        boolean unloaded = false;
        BlockPos sky = null;
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            if (sky == null && level.canSeeSky(pos)) sky = pos;
            for (Direction dir : Direction.values()) {
                BlockPos next = pos.relative(dir);
                if (seen.contains(next) || level.isOutsideBuildHeight(next)) continue;
                if (!level.isLoaded(next)) {
                    unloaded = true;
                    continue;
                }
                if (!passable.test(next)) continue;
                if (seen.size() >= limit) return new Result(seen, true, unloaded, sky);
                seen.add(next);
                queue.add(next);
            }
        }
        return new Result(seen, false, unloaded, sky);
    }

    private FloodFill() {}
}
