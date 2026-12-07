package ibx.lib.network;

import ibx.lib.IbxLib;
import ibx.lib.registry.AttachmentRegistry;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 玩家是否让皮肤披风盖过盔甲的背部件（客户端 → 服务端），进服时和在 选项 → 皮肤自定义 里改了之后发。
 * 服务端存到玩家身上，再同步给看得见这个玩家的客户端。
 *
 * @param preferSkinCape true = 显示皮肤披风、盔甲的背部件不画
 */
public record SkinCapePriorityPayload(boolean preferSkinCape) implements CustomPacketPayload {
    public static final Type<SkinCapePriorityPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(IbxLib.MODID, "skin_cape_priority"));

    public static final StreamCodec<ByteBuf, SkinCapePriorityPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, SkinCapePriorityPayload::preferSkinCape,
            SkinCapePriorityPayload::new);

    @Override
    public Type<SkinCapePriorityPayload> type() {
        return TYPE;
    }

    /** 服务端主线程上处理。 */
    static void handle(SkinCapePriorityPayload payload, IPayloadContext context) {
        context.player().setData(AttachmentRegistry.PREFER_SKIN_CAPE, payload.preferSkinCape);
    }
}
