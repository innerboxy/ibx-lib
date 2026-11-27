package ibx.lib.compat.geckolib;

import com.geckolib.animatable.GeoItem;
import com.geckolib.cache.GeckoLibResources;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.google.common.reflect.TypeToken;
import com.mojang.blaze3d.vertex.PoseStack;
import ibx.lib.IbxLib;
import ibx.lib.client.GeoArmorSwaps;
import ibx.lib.client.renderer.IbxGeoArmorRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 换了 3D 模型的盔甲（{@link GeoArmorSwaps}）穿在身上怎么画。入口在两个 mixin 里（{@code ibx.lib.mixin.geckolib}，装了 GeckoLib 才加载）：
 * <ul>
 *     <li>GeckoLib 的画法分两步：采集实体状态时先把这一帧要用的数据存好（{@link #capture}），到盔甲层提交时再画（{@link #submit}）。
 *     GeckoLib 自己只替 GeoItem 物品做第一步，原版盔甲换 3D 模型得自己做，所以不管原来是哪种盔甲，一律自己采集、自己画。</li>
 *     <li>原来的盔甲是 GeckoLib 盔甲时，GeckoLib 会抢在前面画它自己的模型，要先让它放手（{@link #releaseFromGeckoLib}）。</li>
 * </ul>
 * 都在渲染线程上跑。
 */
public final class GeoArmorSwapRendering {
    private GeoArmorSwapRendering() {}

    private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    /**
     * 实体渲染状态上挂的：这一帧各部位采集好的 3D 模型。挂在 GeckoLib 的数据表里，不用 NeoForge 的 setRenderData——
     * 那张表在状态采集完之后会被 NeoForge 清空一次（给它自己的修改器用），我们采集得比那早，存进去就没了。
     */
    private static final DataTicket<EnumMap<EquipmentSlot, Captured>> CAPTURED = DataTicket.create("ibx_lib_geo_armor_swaps", new TypeToken<>() {});

    /** 每种模型一个渲染器（模型在渲染器构造时就定了）。模型就那么几个，建了就留着。 */
    private static final Map<GeoArmorSwaps.Swap, GeoArmorRenderer<?, ?>> RENDERERS = new HashMap<>();

    /** 模型 id → 模型路径，算一次存着；以及已经提醒过「找不到模型」的 id（见 {@link #modelExists}）。 */
    private static final Map<Identifier, Identifier> MODEL_PATHS = new HashMap<>();
    private static final Set<Identifier> MISSING_WARNED = new HashSet<>();

    /** 界面里画人物模型时采集状态用的帧内进度（原版 {@code InventoryScreen.extractRenderState} 写死的 1）。 */
    private static final float GUI_PARTIAL_TICK = 1.0F;

    /** 正在给某个部位另备一份实体状态：这时又会走到 {@link #capture}，不能再采集一遍。 */
    private static boolean capturing;

    /** 第几帧（每帧开始时加一），和下面四项一起记着最近一次采集到 3D 模型的是哪一帧、哪个实体、帧内进度多少、结果是什么。 */
    private static long frame;
    private static long lastFrame = -1;
    private static float lastPartialTick;
    private static WeakReference<LivingEntity> lastEntity = new WeakReference<>(null);
    private static EnumMap<EquipmentSlot, Captured> lastCaptured;

    /**
     * 一个部位采集好的 3D 模型。
     *
     * @param state    这个部位专用的一份实体状态：GeckoLib 把每件盔甲的数据记在状态上，几件共用一份会互相盖掉
     * @param renderer 画它的渲染器
     */
    private record Captured(HumanoidRenderState state, GeoArmorRenderer<?, ?> renderer) {}

    /** GAME 总线：每帧开始时记一下帧换了（同一帧里重复采集同一个实体时直接复用结果）。调用前先过 GeckoLibCompat.isLoaded()。 */
    public static void register() {
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Pre.class, event -> frame++);
    }

    /**
     * 这件物品穿在这个部位时换成的模型（先按物品堆的判断、再按物品登记的，见 {@link GeoArmorSwaps#resolve}）；
     * 不换、这件物品在这个部位本来就不画、或者模型文件不在，返回 null。
     */
    public static GeoArmorSwaps.@Nullable Swap of(ItemStack stack, EquipmentSlot slot) {
        if (stack.isEmpty() || !HumanoidArmorLayer.shouldRender(stack, slot)) {
            return null;
        }
        GeoArmorSwaps.Swap swap = GeoArmorSwaps.resolve(stack);
        return swap != null && modelExists(swap.model()) ? swap : null;
    }

    /**
     * 模型在不在。不在（id 写错了、资源没带上）就当没登记、照原样画，日志里提醒一次；
     * 硬画的话 GeckoLib 每帧报一次「找不到模型」，日志会被刷满。
     */
    private static boolean modelExists(Identifier model) {
        // 模型路径的规矩同 IbxGeoArmorRenderer：geckolib/models/armor/<路径>.geo.json
        boolean exists = GeckoLibResources.getBakedModels().cache().containsKey(MODEL_PATHS.computeIfAbsent(model, id -> id.withPrefix("armor/")));
        if (!exists && MISSING_WARNED.add(model)) {
            IbxLib.LOGGER.warn("Armor model {} not found (geckolib/models/armor/{}.geo.json); the armor keeps its original look",
                    model, model.getPath());
        }
        return exists;
    }

    /**
     * 让 GeckoLib 别画换了模型的部位。原版盔甲层画每个部位之前 GeckoLib 先看一眼：物品是 GeckoLib 盔甲、
     * 并且它的「各部位状态表」里有这个部位，就自己画、原版那段跳过，轮不到我们。把这些部位从表里拿掉，它就当没这回事，
     * 接着走原版那段，我们在那里接手。由原版盔甲层开始提交时调（见 {@code HumanoidArmorLayerMixin}）。
     */
    public static void releaseFromGeckoLib(HumanoidRenderState state) {
        EnumMap<EquipmentSlot, ?> perSlot = ((GeoRenderState) state).getGeckolibData(DataTickets.PER_SLOT_RENDER_DATA);
        if (perSlot == null || perSlot.isEmpty()) {
            return;
        }
        release(perSlot, state.headEquipment, EquipmentSlot.HEAD);
        release(perSlot, state.chestEquipment, EquipmentSlot.CHEST);
        release(perSlot, state.legsEquipment, EquipmentSlot.LEGS);
        release(perSlot, state.feetEquipment, EquipmentSlot.FEET);
    }

    private static void release(EnumMap<EquipmentSlot, ?> perSlot, ItemStack stack, EquipmentSlot slot) {
        if (perSlot.containsKey(slot) && of(stack, slot) != null) {
            perSlot.remove(slot);
        }
    }

    /**
     * 采集：实体身上哪个部位换了 3D 模型，就给那个部位另备一份实体状态，让模型的渲染器把数据填进去，挂到实体的状态上。
     * 由生物渲染器采集状态时调（见 {@code LivingEntityRendererMixin}）。
     *
     * @param renderer 这个实体的渲染器，另备的状态由它来建、来填
     * @param layers   渲染器上的层，从里面找原版盔甲层要盔甲模型
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static <T extends LivingEntity, S extends LivingEntityRenderState> void capture(
            EntityRenderer<T, S> renderer, List<? extends RenderLayer<?, ?>> layers, T entity, S state, float partialTick) {
        if (capturing || !(state instanceof HumanoidRenderState)) {
            return;
        }
        // 同一帧里同一个实体会被采集好几次：GeckoLib 给它自己的每个部位备状态时把整个流程再走一遍，背包里的人物模型也是另采一次。
        // 结果都一样，直接用上一次的，不再另备状态。
        // 界面里的人物模型（帧内进度固定是 1）不参与：它的朝向取完状态后还要另改（见 syncPose），和世界里那一份共用会互相盖掉
        boolean reusable = partialTick != GUI_PARTIAL_TICK;
        if (reusable && lastFrame == frame && lastPartialTick == partialTick && lastEntity.refersTo(entity)) {
            ((GeoRenderState) state).addGeckolibData(CAPTURED, lastCaptured);
            return;
        }
        EnumMap<EquipmentSlot, Captured> captured = null;
        SwapArmorLayer armorLayer = null;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = entity.getItemBySlot(slot);
            GeoArmorSwaps.Swap swap = of(stack, slot);
            if (swap == null) {
                continue;
            }
            if (armorLayer == null && (armorLayer = armorLayer(layers)) == null) {
                return;
            }
            S slotState;
            capturing = true;
            try {
                slotState = renderer.createRenderState();
                renderer.extractRenderState(entity, slotState, partialTick);
            } finally {
                capturing = false;
            }
            HumanoidRenderState humanoid = (HumanoidRenderState) slotState;
            GeoArmorRenderer armorRenderer = renderer(swap);
            armorRenderer.fillRenderState(animatable(stack),
                    new GeoArmorRenderer.RenderData(stack, slot, entity, armorLayer.ibx_lib$armorModel(humanoid, slot)),
                    (GeoRenderState) humanoid, partialTick);
            if (captured == null) {
                captured = new EnumMap<>(EquipmentSlot.class);
            }
            captured.put(slot, new Captured(humanoid, armorRenderer));
        }
        if (captured != null) {
            ((GeoRenderState) state).addGeckolibData(CAPTURED, captured);
        }
        if (captured != null && reusable) {
            lastFrame = frame;
            lastPartialTick = partialTick;
            lastEntity = new WeakReference<>(entity);
            lastCaptured = captured;
        }
    }

    /**
     * 画这个部位采集好的 3D 模型。由原版盔甲层提交时调（见 {@code HumanoidArmorLayerMixin}）。
     *
     * @return 画了没有；没采集到（返回 false）就该让原来的画法接着画
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static boolean submit(HumanoidRenderState state, EquipmentSlot slot, PoseStack poseStack, SubmitNodeCollector collector) {
        GeoRenderState geo = (GeoRenderState) state;
        EnumMap<EquipmentSlot, Captured> all = geo.getGeckolibData(CAPTURED);
        Captured captured = all == null ? null : all.get(slot);
        if (captured == null) {
            return false;
        }
        // IbxGeoArmorRenderer 靠 GeckoLib 的「各部位状态表」认出穿戴者是谁（第一人称那一遍要藏头盔），
        // 把我们这份登记进去它才认得。GeckoLib 已经看过这个部位了（见 releaseFromGeckoLib），这时放回去不会被它拿去画
        EnumMap perSlot = geo.getGeckolibData(DataTickets.PER_SLOT_RENDER_DATA);
        if (perSlot == null) {
            perSlot = new EnumMap<>(EquipmentSlot.class);
            geo.addGeckolibData(DataTickets.PER_SLOT_RENDER_DATA, perSlot);
        }
        perSlot.put(slot, captured.state());
        syncPose(state, captured.state());
        ((GeoArmorRenderer) captured.renderer()).performRenderPass((GeoRenderState) captured.state(), poseStack, collector,
                Minecraft.getInstance().gameRenderer.getGameRenderState().levelRenderState.cameraRenderState, null);
        return true;
    }

    /**
     * 把实体状态上的朝向抄给这个部位专用的那份状态。界面里的人物模型（背包等）是先采集状态、
     * 再把身体和头的朝向改成「跟着鼠标转」（见 {@code InventoryScreen.renderEntityInInventoryFollowsAngle}），
     * 改的只是实体自己那份；另备的这份还是世界里的朝向，不抄过来的话头盔会照玩家在世界里抬头低头的角度歪着。
     * 世界里画的时候两份本来就一样，抄一遍没有影响。
     */
    private static void syncPose(HumanoidRenderState from, HumanoidRenderState to) {
        to.bodyRot = from.bodyRot;
        to.yRot = from.yRot;
        to.xRot = from.xRot;
        to.scale = from.scale;
    }

    private static @Nullable SwapArmorLayer armorLayer(List<? extends RenderLayer<?, ?>> layers) {
        for (RenderLayer<?, ?> layer : layers) {
            if (layer instanceof SwapArmorLayer armorLayer) {
                return armorLayer;
            }
        }
        return null;
    }

    private static GeoArmorRenderer<?, ?> renderer(GeoArmorSwaps.Swap swap) {
        return RENDERERS.computeIfAbsent(swap, s -> new IbxGeoArmorRenderer<>(s.model(), s.glow()));
    }

    /** 挂动画状态的对象：原来的盔甲是 GeckoLib 盔甲就用它自己（它的动画接着播），不是就用占位物品。 */
    private static GeoItem animatable(ItemStack stack) {
        return stack.getItem() instanceof GeoItem geoItem ? geoItem : GeoArmorProxyItem.PROXY.get();
    }
}
