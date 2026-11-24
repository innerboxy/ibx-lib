package ibx.lib.compat.dummmmmmy;

import ibx.lib.IbxLib;
import net.mehvahdjukaar.dummmmmmy.common.DummyMobType;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 试验假人换装改走界面：拿着它能穿的东西（盔甲、头颅 / 南瓜、盾、旗帜）右键不再直接穿上，
 * 空手右键打开装备界面 {@link DummyEquipmentMenu}，在界面里穿脱。剪刀剪毛、命名牌、拴绳这类右键照旧。
 *
 * <p>每格收什么照假人自己右键换装的规则：头上收头盔、头颅、南瓜（定假人扮演的生物类型），身上三格收对应的盔甲，
 * 主手收盾（假人会举盾格挡），副手收旗帜（挂上就是 Boss 模式，取下就关）。</p>
 *
 * <p>引用了假人模组的类，只在装了它时注册（先过 {@code DummmmmmyCompat.isLoaded()}）。</p>
 */
public final class DummyEquipment {
    private DummyEquipment() {}

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, IbxLib.MODID);

    /** 假人装备界面 */
    public static final DeferredHolder<MenuType<?>, MenuType<DummyEquipmentMenu>> MENU =
            MENUS.register("target_dummy_equipment", () -> IMenuTypeExtension.create(DummyEquipmentMenu::fromNetwork));

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(DummyEquipment::onEntityInteract);
    }

    /**
     * 两端都跑（客户端先自己判一遍决定挥不挥手、还试不试副手和物品本身的右键，服务端照同样的规则真正处理）。
     * 带坐标的这个事件比假人自己的 {@code interact} 先发，取消了假人就收不到这次右键。
     */
    private static void onEntityInteract(PlayerInteractEvent.EntityInteractSpecific event) {
        if (!(event.getTarget() instanceof TargetDummyEntity dummy)) {
            return;
        }
        Player player = event.getEntity();
        // 同假人自己的条件：旁观、冒险模式碰不了它
        if (player.isSpectator() || !player.getAbilities().mayBuild) {
            return;
        }
        ItemStack held = event.getItemStack();
        if (held.isEmpty()) {
            // 空手只认主手那一次，副手空着时假人本来也不理
            if (event.getHand() != InteractionHand.MAIN_HAND) {
                return;
            }
            if (player instanceof ServerPlayer serverPlayer) {
                open(serverPlayer, dummy);
            }
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        } else if (wouldEquip(dummy, held)) {
            // 什么都不做，也不让物品自己的右键接着跑（不然拿着盔甲会穿到自己身上）
            event.setCancellationResult(InteractionResult.CONSUME);
            event.setCanceled(true);
        }
    }

    private static void open(ServerPlayer player, TargetDummyEntity dummy) {
        player.openMenu(new SimpleMenuProvider(
                (containerId, inventory, p) -> new DummyEquipmentMenu(containerId, inventory, dummy),
                dummy.getDisplayName()), buf -> buf.writeVarInt(dummy.getId()));
    }

    /** 假人原来右键会不会把这件东西穿上。 */
    private static boolean wouldEquip(TargetDummyEntity dummy, ItemStack stack) {
        return stack.getItem() instanceof BannerItem
                || stack.getItem() instanceof ShieldItem
                || wornSlot(dummy, stack).getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
    }

    /** 界面里 {@code slot} 这一格能不能放 {@code stack}。 */
    static boolean canPlace(TargetDummyEntity dummy, EquipmentSlot slot, ItemStack stack) {
        return switch (slot) {
            case MAINHAND -> stack.getItem() instanceof ShieldItem;
            case OFFHAND -> stack.getItem() instanceof BannerItem;
            default -> !(stack.getItem() instanceof BannerItem) && wornSlot(dummy, stack) == slot;
        };
    }

    /** 同假人自己的判断：头颅、南瓜这类定生物类型的东西和能戴头上的都算头上，其余按物品自己的装备格。 */
    private static EquipmentSlot wornSlot(TargetDummyEntity dummy, ItemStack stack) {
        if (DummyMobType.get(stack) != DummyMobType.UNDEFINED || stack.canEquip(EquipmentSlot.HEAD, dummy)) {
            return EquipmentSlot.HEAD;
        }
        return dummy.getEquipmentSlotForItem(stack);
    }

    /** 界面里换了一格之后（只在服务端生效）：副手有没有旗帜决定 Boss 模式；主副手放上东西补一声穿戴音效（盔甲自己会响）。 */
    static void afterChange(TargetDummyEntity dummy, EquipmentSlot slot, ItemStack stack) {
        if (dummy.level().isClientSide()) {
            return;
        }
        if (slot == EquipmentSlot.OFFHAND) {
            boolean boss = stack.getItem() instanceof BannerItem;
            if (dummy.isBoss() != boss) {
                dummy.setBoss(boss);
            }
        }
        if (slot.getType() == EquipmentSlot.Type.HAND && !stack.isEmpty()) {
            dummy.playSound(SoundEvents.ARMOR_EQUIP_GENERIC.value(), 1.0F, 1.0F);
        }
    }
}
