package ibx.lib.client;

import ibx.lib.config.ClientConfig;
import ibx.lib.network.SkinCapePriorityPayload;
import ibx.lib.registry.AttachmentRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * 「皮肤披风优先」：玩家穿着自带背部件（披风、翅膀）的 3D 盔甲、皮肤又有披风时，背上显示哪个。默认显示盔甲的。
 *
 * <p>每个玩家管自己的样子：开关在 选项 → 皮肤自定义（{@code mixin.geckolib.SkinCustomizationScreenMixin}），值存在客户端配置里；
 * 进服时发给服务端一次，改了再发，客户端配置重载也再发。服务端存到玩家身上并同步给周围的人，别的玩家看你也按你的选择画。
 * 画法见 {@code ibx.lib.compat.geckolib.ArmorBackRendering}。</p>
 */
public final class SkinCapePriority {
    private SkinCapePriority() {}

    /** 皮肤自定义界面里按钮上的字和悬停说明。 */
    public static final Component BUTTON = Component.translatable("options.ibx_lib.prefer_skin_cape");
    public static final Component TOOLTIP = Component.translatable("options.ibx_lib.prefer_skin_cape.tooltip");

    /** 这个实体是否选了皮肤披风优先：本机玩家直接读配置（刚改完不用等服务端传回来），别人读服务端同步过来的。 */
    public static boolean prefersSkinCape(Entity entity) {
        if (entity == Minecraft.getInstance().player) {
            return ClientConfig.get(ClientConfig.PREFER_SKIN_CAPE);
        }
        return Boolean.TRUE.equals(entity.getExistingDataOrNull(AttachmentRegistry.PREFER_SKIN_CAPE));
    }

    /** 改本机玩家的选择：写回配置文件，并告诉服务端。 */
    public static void set(boolean preferSkinCape) {
        if (ClientConfig.SPEC.isLoaded()) {
            ClientConfig.PREFER_SKIN_CAPE.set(preferSkinCape);
            ClientConfig.PREFER_SKIN_CAPE.save();
            send();
        }
    }

    /** GAME 总线。 */
    public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        send();
    }

    /** MOD 总线：客户端配置重载了。文件监视在别的线程上发事件，回主线程再发包。 */
    public static void onConfigReloaded(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == ClientConfig.SPEC) {
            Minecraft.getInstance().execute(SkinCapePriority::send);
        }
    }

    /** 连着服务器才发。 */
    public static void send() {
        if (Minecraft.getInstance().getConnection() == null) {
            return;
        }
        ClientPacketDistributor.sendToServer(new SkinCapePriorityPayload(ClientConfig.get(ClientConfig.PREFER_SKIN_CAPE)));
    }
}
