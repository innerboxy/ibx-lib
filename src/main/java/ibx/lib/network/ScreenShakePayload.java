package ibx.lib.network;

import ibx.lib.IbxLib;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/**
 * 一次震屏（服务端 → 玩家，{@link ibx.lib.api.ScreenShake} 发）。客户端收到后从那一刻起抖 {@code duration} tick、越来越弱
 * （{@code client.ScreenShakeRendering}）。
 *
 * @param center   震源（世界坐标）；radius 不大于 0 时不用
 * @param strength 震源处的强度（1 = 一次大砸地）
 * @param radius   多远以外不震（格），中间按离震源的距离线性减弱；不大于 0 表示不按距离减弱
 * @param duration 抖多久（tick）
 */
public record ScreenShakePayload(Vec3 center, float strength, float radius, int duration) implements CustomPacketPayload {
    public static final Type<ScreenShakePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(IbxLib.MODID, "screen_shake"));

    public static final StreamCodec<FriendlyByteBuf, ScreenShakePayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeDouble(p.center.x);
                buf.writeDouble(p.center.y);
                buf.writeDouble(p.center.z);
                buf.writeFloat(p.strength);
                buf.writeFloat(p.radius);
                buf.writeVarInt(p.duration);
            },
            buf -> new ScreenShakePayload(new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), buf.readFloat(), buf.readFloat(),
                    buf.readVarInt()));

    @Override
    public Type<ScreenShakePayload> type() {
        return TYPE;
    }
}
