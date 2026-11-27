package ibx.lib.client;

import ibx.lib.config.ClientConfig;
import ibx.lib.network.ScreenShakePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/**
 * 客户端：震屏（{@link ibx.lib.api.ScreenShake}）。收到一次就记下强度和开始时刻；算镜头角度时把还没结束的几次叠起来，
 * 在偏航、俯仰、翻滚上加几道不同频率的正弦抖动（看着不像有规律的来回摆），强度随时间按平方减弱。
 *
 * <p>只改这一帧镜头的角度，不改玩家的朝向，准星指的地方不变。强度乘客户端配置 {@code screenShake}（0 = 关）。</p>
 */
public final class ScreenShakeRendering {
    private ScreenShakeRendering() {}

    /** 强度 1 时偏航、俯仰最多晃几度，翻滚最多几度。 */
    private static final float MAX_TURN = 1.5F;
    private static final float MAX_ROLL = 1.0F;
    /** 几次叠起来最多算多强。 */
    private static final float MAX_TOTAL = 2.0F;

    private record Shake(long born, float strength, int duration) {
    }

    private static final List<Shake> SHAKES = new ArrayList<>();

    /** MOD 总线的收包注册、GAME 总线的镜头角度和清理。 */
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener((RegisterClientPayloadHandlersEvent e) -> e.register(ScreenShakePayload.TYPE, ScreenShakeRendering::handle));
        NeoForge.EVENT_BUS.addListener(ScreenShakeRendering::onCameraAngles);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> SHAKES.clear());
    }

    private static void handle(ScreenShakePayload payload, IPayloadContext context) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || payload.duration() <= 0) {
            return;
        }
        float strength = payload.strength();
        if (payload.radius() > 0.0F) {
            Vec3 eye = mc.gameRenderer.getMainCamera().position();
            strength *= 1.0F - Mth.clamp((float) (eye.distanceTo(payload.center()) / payload.radius()), 0.0F, 1.0F);
        }
        if (strength <= 0.0F) {
            return;
        }
        if (SHAKES.size() > 32) {
            SHAKES.removeFirst();
        }
        SHAKES.add(new Shake(level.getGameTime(), strength, payload.duration()));
    }

    private static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (SHAKES.isEmpty()) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            SHAKES.clear();
            return;
        }
        float partial = (float) event.getPartialTick();
        float now = level.getGameTime() + partial;
        float total = 0.0F;
        for (int i = SHAKES.size() - 1; i >= 0; i--) {
            Shake shake = SHAKES.get(i);
            float left = 1.0F - (now - shake.born) / shake.duration;
            if (left <= 0.0F) {
                SHAKES.remove(i);
                continue;
            }
            total += shake.strength * left * left;
        }
        float scale = Math.min(total, MAX_TOTAL) * ClientConfig.get(ClientConfig.SCREEN_SHAKE).floatValue();
        if (scale <= 0.0F) {
            return;
        }
        // 几道不同频率、不同相位的正弦叠起来（单位：tick），每个轴各一套
        float yaw = Mth.sin(now * 2.1F) * 0.6F + Mth.sin(now * 3.7F + 1.3F) * 0.4F;
        float pitch = Mth.sin(now * 2.6F + 0.7F) * 0.6F + Mth.sin(now * 4.3F + 2.1F) * 0.4F;
        float roll = Mth.sin(now * 3.1F + 0.4F);
        event.setYaw(event.getYaw() + yaw * MAX_TURN * scale);
        event.setPitch(event.getPitch() + pitch * MAX_TURN * scale);
        event.setRoll(event.getRoll() + roll * MAX_ROLL * scale);
    }
}
