package ibx.lib.api;

import ibx.lib.network.ScreenShakePayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 震屏：玩家的镜头抖一下，从开始那一刻起越来越弱。只是画面，不动玩家、不改朝向（抖动只加在镜头上，准星指的方向不变）。
 *
 * <ul>
 *   <li>{@link #at}：以一点为震源，半径内的玩家都震，离震源越远越弱，到半径处为 0（砸地、爆炸、落地）。</li>
 *   <li>{@link #player}：只震一个玩家，不按距离减弱（自己被重击、施法反噬）。</li>
 * </ul>
 *
 * <p>强度 1 约等于一次大砸地（镜头左右、上下各晃 1.5 度上下）；同时收到好几次时叠起来，叠到 2 为止。
 * 玩家可以在客户端配置 {@code screenShake} 里调小或关掉。服务端发一个包，客户端自己算、自己画。</p>
 */
public final class ScreenShake {
    private ScreenShake() {}

    /** 以 center 为震源，radius 格内的玩家都震 duration tick；震源处的强度是 strength，往外线性减到半径处为 0。 */
    public static void at(ServerLevel level, Vec3 center, float strength, float radius, int duration) {
        if (strength <= 0.0F || radius <= 0.0F || duration <= 0) {
            return;
        }
        PacketDistributor.sendToPlayersNear(level, null, center.x, center.y, center.z, radius,
                new ScreenShakePayload(center, strength, radius, duration));
    }

    /** 只震这个玩家 duration tick，强度 strength，不按距离减弱。 */
    public static void player(ServerPlayer player, float strength, int duration) {
        if (strength <= 0.0F || duration <= 0) {
            return;
        }
        PacketDistributor.sendToPlayer(player, new ScreenShakePayload(player.position(), strength, 0.0F, duration));
    }
}
