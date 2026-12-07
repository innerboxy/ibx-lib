package ibx.lib.client.renderer;

import com.geckolib.animatable.GeoItem;
import com.geckolib.animation.state.BoneSnapshot;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.DefaultedGeoModel;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.builtin.AutoGlowingGeoLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import ibx.lib.compat.geckolib.ArmorBackRendering;
import ibx.lib.compat.playeranim.PlayerAnimFirstPerson;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;

/**
 * GeckoLib 3D 盔甲的通用渲染器：一套盔甲的几件共用一个模型、一张贴图，按部位只画自己的骨骼（骨骼名同 GeckoLib 盔甲模板：
 * armorHead、armorBody、armorRightArm、armorLeftArm、armorRightLeg、armorLeftLeg、armorRightBoot、armorLeftBoot）。
 *
 * <ul>
 *   <li>资源按模型 id {@code <命名空间>:<名字>} 找：模型 {@code geckolib/models/armor/<名字>.geo.json}、
 *       贴图 {@code textures/armor/<名字>.png}；开了自发光时再找 {@code textures/armor/<名字>_glowmask.png}。</li>
 *   <li>第一人称：Player Animation Library 播第一人称动作时会把玩家自己的身体临时画出来，它只会藏原版盔甲层，
 *       GeckoLib 盔甲不走那条路（头盔会糊在镜头上）。这里照它对原版盔甲的规矩处理，见 {@link #firstPersonSegments}。</li>
 *   <li>护腿的腰：GeckoLib 的盔甲模板里护腿只有两条腿，这里护腿那件再多画一根 {@link #WAIST_BONE} 骨骼（可以没有），
 *       跟着身体动，同原版护腿的腰。</li>
 *   <li>会摆的披风：模型里名字以 {@link #SWAY_PREFIX} 开头的骨骼当作垂着的布，穿在玩家身上时跟着原版披风的摆动量转
 *       （跑起来往后扬、转身往一边偏、走路时轻抖），见 {@link #swayBone}。几段披风做成一根套一根的骨骼链，轴心放在各自的上沿。
 *       穿在玩家以外的生物身上不动。</li>
 *   <li>背部件：胸甲模型里 {@link #BACK_BONE} 骨骼下面的东西（披风、翅膀这类）算背上的部件，
 *       背上让给了鞘翅或皮肤披风时整组不画，见 {@link ArmorBackRendering}。可以没有。</li>
 *   <li>悬浮的小件：模型里名字以 {@link #FLOAT_PREFIX} 开头的骨骼会一直缓缓上下浮动，见 {@link #floatBone}。
 *       谁穿都动，各根骨骼的起伏错开。</li>
 * </ul>
 */
public class IbxGeoArmorRenderer<T extends Item & GeoItem, R extends HumanoidRenderState & GeoRenderState> extends GeoArmorRenderer<T, R> {
    /** 会摆的骨骼的名字前缀。 */
    public static final String SWAY_PREFIX = "sway_";
    /** 上下浮动的骨骼的名字前缀。 */
    public static final String FLOAT_PREFIX = "float_";
    /** 浮动一个来回要多少刻。 */
    protected static final float FLOAT_PERIOD = 60.0F;
    /** 浮动时离原位最远多少（模型单位，1 = 一个像素）。 */
    protected static final float FLOAT_HEIGHT = 1.0F;
    /** 护腿的腰：护腿那件画、跟着身体动的骨骼。 */
    public static final String WAIST_BONE = "armorWaist";
    /** 背部件：挂在胸甲身体骨骼下面，背上让给鞘翅或皮肤披风时整组不画的骨骼。 */
    public static final String BACK_BONE = "armorBack";

    /** 穿着这件盔甲的是不是镜头跟着的那个实体：只有它可能被当作第一人称那一遍来画。 */
    private static final DataTicket<Boolean> WEARER_IS_CAMERA = DataTicket.create("ibx_lib_armor_wearer_is_camera", Boolean.class);
    /** 穿戴者这一帧的披风摆动量；穿戴者不是玩家时是 {@link CapeSway#STILL}。 */
    private static final DataTicket<CapeSway> CAPE_SWAY = DataTicket.create("ibx_lib_armor_cape_sway", CapeSway.class);
    /** 穿戴者活了多少刻（带这一帧的小数）；拿不到穿戴者时是 0。 */
    private static final DataTicket<Float> WEARER_AGE = DataTicket.create("ibx_lib_armor_wearer_age", Float.class);
    /** 这一帧这件胸甲的背部件画不画（背上让给了鞘翅或皮肤披风时不画）。 */
    private static final DataTicket<Boolean> BACK_HIDDEN = DataTicket.create("ibx_lib_armor_back_hidden", Boolean.class);

    /**
     * 披风的摆动量，三个数的含义和范围同原版玩家披风（{@code AvatarRenderState} 的 capeLean / capeLean2 / capeFlap），单位是度。
     *
     * @param lean 往后扬起多少（0~150）：身体往前走、披风落在后面
     * @param side 往左右偏多少（-20~20）：正数偏向穿戴者的右手边
     * @param flap 上下抖多少：下落时扬起、走路时随步子轻抖
     */
    public record CapeSway(float lean, float side, float flap) {
        public static final CapeSway STILL = new CapeSway(0, 0, 0);

        /** 这个生物这一帧的摆动量：只有玩家（带原版披风状态的）有，算法照搬原版披风；其余生物不动。 */
        public static CapeSway of(LivingEntity entity, float partialTick) {
            if (!(entity instanceof ClientAvatarEntity avatar)) {
                return STILL;
            }
            ClientAvatarState cloak = avatar.avatarState();
            double deltaX = cloak.getInterpolatedCloakX(partialTick) - Mth.lerp((double) partialTick, entity.xo, entity.getX());
            double deltaY = cloak.getInterpolatedCloakY(partialTick) - Mth.lerp((double) partialTick, entity.yo, entity.getY());
            double deltaZ = cloak.getInterpolatedCloakZ(partialTick) - Mth.lerp((double) partialTick, entity.zo, entity.getZ());
            float bodyYaw = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot) * Mth.DEG_TO_RAD;
            double backX = Mth.sin(bodyYaw);
            double backZ = -Mth.cos(bodyYaw);
            float flying = entity.getFallFlyingTicks() + partialTick;
            float flyingScale = Mth.clamp(flying * flying / 100.0F, 0.0F, 1.0F);
            float lean = Mth.clamp((float) (deltaX * backX + deltaZ * backZ) * 100.0F * (1.0F - flyingScale), 0.0F, 150.0F);
            float side = Mth.clamp((float) (deltaX * backZ - deltaZ * backX) * 100.0F, -20.0F, 20.0F);
            float flap = Mth.clamp((float) deltaY * 10.0F, -6.0F, 32.0F)
                    + Mth.sin(cloak.getInterpolatedWalkDistance(partialTick) * 6.0F) * 32.0F * cloak.getInterpolatedBob(partialTick);
            return new CapeSway(lean, side, flap);
        }
    }

    /** 没有自发光贴图的盔甲。 */
    public IbxGeoArmorRenderer(Identifier model) {
        this(model, false);
    }

    /**
     * @param model 模型 id，见类说明
     * @param glow  有没有自发光贴图（{@code _glowmask}）；没有这张图却传 true 会画出缺失贴图
     */
    public IbxGeoArmorRenderer(Identifier model, boolean glow) {
        super(new DefaultedGeoModel<>(model) {
            @Override
            protected String subtype() {
                return "armor";
            }
        });
        if (glow) {
            this.withRenderLayer(new AutoGlowingGeoLayer<>(this));
        }
    }

    @Override
    public void addRenderData(T animatable, @Nullable RenderData renderData, R renderState, float partialTick) {
        renderState.addGeckolibData(WEARER_IS_CAMERA, renderData != null && renderData.entity() == Minecraft.getInstance().getCameraEntity());
        renderState.addGeckolibData(CAPE_SWAY, renderData != null ? CapeSway.of(renderData.entity(), partialTick) : CapeSway.STILL);
        renderState.addGeckolibData(WEARER_AGE, renderData != null ? renderData.entity().tickCount + partialTick : 0.0F);
        renderState.addGeckolibData(BACK_HIDDEN, renderData != null && renderData.slot() == EquipmentSlot.CHEST
                && ArmorBackRendering.yields(renderData.entity()));
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);
        R renderState = renderPassInfo.renderState();
        CapeSway sway = renderState.getGeckolibData(CAPE_SWAY);
        EquipmentSlot slot = renderState.getGeckolibData(CURRENT_SLOT);
        if (this.drawsWaist(renderState, slot)) {
            // 腰跟着身体：摆法同 GeckoLib 摆胸甲身体那根骨骼（原版盔甲模型的 body 部位）
            HumanoidModel<?> baseModel = renderState.getGeckolibData(BASE_MODEL);
            snapshots.get(WAIST_BONE).ifPresent(snapshot -> {
                ModelPart body = baseModel.body;
                snapshot.setRotX(-body.xRot).setRotY(-body.yRot).setRotZ(body.zRot)
                        .setTranslateX(body.x).setTranslateY(-body.y).setTranslateZ(body.z);
            });
        }
        if (slot == null) {
            return;
        }
        if (slot == EquipmentSlot.CHEST) {
            boolean hidden = Boolean.TRUE.equals(renderState.getGeckolibData(BACK_HIDDEN));
            snapshots.get(BACK_BONE).ifPresent(snapshot -> snapshot.skipRender(hidden).skipChildrenRender(hidden));
        }
        CapeSway moving = sway == null || sway.equals(CapeSway.STILL) ? null : sway;
        Float wearerAge = renderState.getGeckolibData(WEARER_AGE);
        float age = wearerAge == null ? 0.0F : wearerAge;
        for (ArmorSegment segment : this.getSegmentsForSlot(renderState, slot)) {
            renderPassInfo.model().getBone(this.getBoneNameForSegment(renderState, segment))
                    .ifPresent(bone -> this.moveChildren(bone, 0, moving, age, snapshots));
        }
    }

    /** GeckoLib 只画各部位的那几根骨骼，护腿的腰在这里补画（第一人称那一遍护腿不画，腰也不画）。 */
    @Override
    public void submitRenderTasks(RenderPassInfo<R> renderPassInfo, OrderedSubmitNodeCollector renderTasks, @Nullable RenderType renderType) {
        super.submitRenderTasks(renderPassInfo, renderTasks, renderType);
        R renderState = renderPassInfo.renderState();
        if (renderType == null || renderPassInfo.model().isMissingno() || !this.drawsWaist(renderState, renderState.getGeckolibData(CURRENT_SLOT))) {
            return;
        }
        renderPassInfo.model().getBone(WAIST_BONE).ifPresent(bone -> renderTasks.submitCustomGeometry(renderPassInfo.poseStack(), renderType,
                (pose, vertexConsumer) -> {
                    PoseStack poseStack = renderPassInfo.poseStack();
                    poseStack.pushPose();
                    poseStack.last().set(pose);
                    renderPassInfo.renderPosed(() -> bone.positionAndRender(renderPassInfo, vertexConsumer, renderPassInfo.packedLight(),
                            renderPassInfo.packedOverlay(), renderPassInfo.renderColor()));
                    poseStack.popPose();
                }));
    }

    /** 这一遍画不画护腿的腰：是护腿、并且这一遍护腿要画（第一人称那一遍不画）。 */
    private boolean drawsWaist(R renderState, @Nullable EquipmentSlot slot) {
        return slot == EquipmentSlot.LEGS && !this.getSegmentsForSlot(renderState, slot).isEmpty()
                && renderState.getGeckolibData(BASE_MODEL) != null;
    }

    /**
     * 在这根骨骼下面一层层找会摆的、会浮动的骨骼；depth 是它上面已经有几层会摆的骨骼。
     *
     * @param sway 这一帧的披风摆动量；不摆时是 null
     * @param age  穿戴者活了多少刻
     */
    private void moveChildren(GeoBone bone, int depth, @Nullable CapeSway sway, float age, BoneSnapshots snapshots) {
        for (GeoBone child : bone.children()) {
            String name = child.name();
            boolean sways = name.startsWith(SWAY_PREFIX);
            if (sways && sway != null) {
                this.swayBone(snapshots.get(child), depth, sway);
            }
            if (name.startsWith(FLOAT_PREFIX)) {
                this.floatBone(snapshots.get(child), name, age);
            }
            this.moveChildren(child, sways ? depth + 1 : depth, sway, age, snapshots);
        }
    }

    /**
     * 把摆动量加到一根会摆的骨骼上（在模型自带的静止转角之上再转）。默认：整条链合起来和原版披风扬起一样多，
     * 越靠下的段分得越多，所以越靠下摆得越开；左右偏只加在最上面一段。
     *
     * @param snapshot 这根骨骼这一帧的姿态，转角是弧度；X 负数是下沿往身后扬，Z 正数是下沿偏向穿戴者的右手边
     * @param depth    这根骨骼在链里排第几（最上面一段是 0）
     */
    protected void swayBone(BoneSnapshot snapshot, int depth, CapeSway sway) {
        float lift = (sway.lean() / 2.0F + sway.flap()) * (depth == 0 ? 0.6F : 0.2F);
        snapshot.setRotX(snapshot.getRotX() - lift * Mth.DEG_TO_RAD);
        if (depth == 0) {
            snapshot.setRotZ(snapshot.getRotZ() + sway.side() / 2.0F * Mth.DEG_TO_RAD);
        }
    }

    /**
     * 让一根悬浮的骨骼上下浮动（在模型自带的位置上再挪）。默认：{@link #FLOAT_PERIOD} 刻一个来回，离原位最远 {@link #FLOAT_HEIGHT}；
     * 每根骨骼按名字错开起伏，同一个模型里的几件不会齐上齐下。
     *
     * @param snapshot 这根骨骼这一帧的姿态
     * @param name     骨骼的名字
     * @param age      穿戴者活了多少刻
     */
    protected void floatBone(BoneSnapshot snapshot, String name, float age) {
        // 名字只差一个序号的骨骼哈希也只差 1，乘一个大奇数再取高位，相位才散得开
        float phase = ((name.hashCode() * 0x9E3779B9) >>> 24) / 256.0F * Mth.TWO_PI;
        snapshot.setTranslateY(snapshot.getTranslateY() + Mth.sin(age * (Mth.TWO_PI / FLOAT_PERIOD) + phase) * FLOAT_HEIGHT);
    }

    @Override
    public List<ArmorSegment> getSegmentsForSlot(R renderState, EquipmentSlot slot) {
        List<ArmorSegment> segments = super.getSegmentsForSlot(renderState, slot);
        EntityRenderState wearer = Boolean.TRUE.equals(renderState.getGeckolibData(WEARER_IS_CAMERA)) ? this.findWearer(renderState, slot) : null;
        return wearer != null && PlayerAnimFirstPerson.isFirstPersonPass(wearer) ? this.firstPersonSegments(wearer, slot, segments) : segments;
    }

    /**
     * 第一人称那一遍里这件盔甲画哪些部位。默认同 Player Animation Library 对原版盔甲的处理：头盔、护腿、靴子不画；
     * 胸甲不画身体，手臂只有动作打开了「第一人称显示盔甲」并且显示那只手时才画。
     *
     * @param wearer   穿戴者（镜头实体）的渲染状态
     * @param segments 平时这个部位画的骨骼
     */
    protected List<ArmorSegment> firstPersonSegments(EntityRenderState wearer, EquipmentSlot slot, List<ArmorSegment> segments) {
        if (slot != EquipmentSlot.CHEST) {
            return List.of();
        }
        return segments.stream()
                .filter(segment -> segment == ArmorSegment.RIGHT_ARM && PlayerAnimFirstPerson.showsArmArmor(wearer, HumanoidArm.RIGHT)
                        || segment == ArmorSegment.LEFT_ARM && PlayerAnimFirstPerson.showsArmArmor(wearer, HumanoidArm.LEFT))
                .toList();
    }

    /**
     * 这份逐部位的渲染状态属于本帧世界里的哪个实体。GeckoLib 给每个部位单独备了一份状态、渲染器拿不到实体自己的那份，
     * 只能回头到本帧要画的实体里找；找不到（比如物品栏里的纸娃娃）返回 null。
     */
    private @Nullable EntityRenderState findWearer(R renderState, EquipmentSlot slot) {
        for (EntityRenderState entity : Minecraft.getInstance().gameRenderer.getGameRenderState().levelRenderState.entityRenderStates) {
            if (entity instanceof GeoRenderState geo) {
                EnumMap<EquipmentSlot, ? extends HumanoidRenderState> perSlot = geo.getGeckolibData(DataTickets.PER_SLOT_RENDER_DATA);
                if (perSlot != null && perSlot.get(slot) == renderState) {
                    return entity;
                }
            }
        }
        return null;
    }
}
