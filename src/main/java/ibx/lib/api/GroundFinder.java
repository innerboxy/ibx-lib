package ibx.lib.api;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * 找地面：在某个点附近上下找一块站得住的地面，给贴地的特效、火墙、地面上的范围伤害找落点。两端都能调。
 */
public final class GroundFinder {
    private GroundFinder() {}

    /**
     * near 附近的地面：从 near 往上 up 格到往下 down 格里，第一个「这一格空着、下面一格站得住」的地方，
     * 返回站的那个面上的点（x、z 同 near）；找不到（悬空、埋在墙里）返回 null。
     */
    public static @Nullable Vec3 near(Level level, Vec3 near, int up, int down) {
        BlockPos start = BlockPos.containing(near.x, near.y + up, near.z);
        for (int i = 0; i <= up + down; i++) {
            BlockPos pos = start.below(i);
            BlockPos below = pos.below();
            BlockState under = level.getBlockState(below);
            VoxelShape floor = under.getCollisionShape(level, below);
            if (level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() && !floor.isEmpty()) {
                return new Vec3(near.x, below.getY() + floor.max(Direction.Axis.Y), near.z);
            }
        }
        return null;
    }
}
