package ibx.lib.compat.dummmmmmy;

import ibx.lib.IbxLib;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.ticks.ContainerSingleItem;
import org.jspecify.annotations.Nullable;

/**
 * 试验假人的装备界面：左边一列头、胸、腿、脚，假人预览右侧上下两格是主手（盾）和副手（旗帜），下面是玩家背包。
 * 格子位置照原版背包界面（盔甲一列和副手格都在原处）。格子直接读写假人身上的装备，放上去的东西拆掉假人时一定掉出来。
 */
public class DummyEquipmentMenu extends AbstractContainerMenu {
    /** 假人六格，按界面里的格子顺序 */
    static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
    };
    private static final int[][] SLOT_POS = {{8, 8}, {8, 26}, {8, 44}, {8, 62}, {77, 44}, {77, 62}};
    private static final Identifier[] EMPTY_ICONS = {
            Identifier.withDefaultNamespace("container/slot/helmet"),
            Identifier.withDefaultNamespace("container/slot/chestplate"),
            Identifier.withDefaultNamespace("container/slot/leggings"),
            Identifier.withDefaultNamespace("container/slot/boots"),
            Identifier.withDefaultNamespace("container/slot/shield"),
            // 原版织布机的旗帜图标比盔甲、盾的深一档，换成同样灰度的一张
            Identifier.fromNamespaceAndPath(IbxLib.MODID, "container/slot/banner")
    };
    private static final int INVENTORY_START = SLOTS.length;
    private static final int HOTBAR_START = INVENTORY_START + 27;
    private static final int HOTBAR_END = HOTBAR_START + 9;
    private static final double REACH = 4.0;

    private final @Nullable TargetDummyEntity dummy;

    /** 客户端在本地找不到这个假人时 {@code dummy} 为 null：格子换成空的占位容器，界面马上会因为 {@link #stillValid} 关掉。 */
    DummyEquipmentMenu(int containerId, Inventory inventory, @Nullable TargetDummyEntity dummy) {
        super(DummyEquipment.MENU.get(), containerId);
        this.dummy = dummy;
        for (int i = 0; i < SLOTS.length; i++) {
            Container container = dummy != null ? new EquipmentContainer(dummy, SLOTS[i]) : new SimpleContainer(1);
            this.addSlot(new DummySlot(container, SLOTS[i], SLOT_POS[i][0], SLOT_POS[i][1], EMPTY_ICONS[i]));
        }
        this.addStandardInventorySlots(inventory, 8, 84);
    }

    static DummyEquipmentMenu fromNetwork(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        Entity entity = inventory.player.level().getEntity(buf.readVarInt());
        return new DummyEquipmentMenu(containerId, inventory, entity instanceof TargetDummyEntity dummy ? dummy : null);
    }

    /** 界面里画预览用。 */
    public @Nullable TargetDummyEntity dummy() {
        return this.dummy;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.dummy != null && this.dummy.isAlive() && player.isWithinEntityInteractionRange(this.dummy, REACH);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < INVENTORY_START) {
            if (!this.moveItemStackTo(stack, INVENTORY_START, HOTBAR_END, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            for (int i = 0; i < INVENTORY_START; i++) {
                Slot target = this.slots.get(i);
                if (!target.hasItem() && target.mayPlace(stack)) {
                    this.moveItemStackTo(stack, i, i + 1, false);
                    finishMove(slot, stack);
                    // 一叠旗帜只挂上一面，剩下的留在原格，不接着被挪去快捷栏
                    return ItemStack.EMPTY;
                }
            }
            boolean moved = index < HOTBAR_START
                    ? this.moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false)
                    : this.moveItemStackTo(stack, INVENTORY_START, HOTBAR_START, false);
            if (!moved) {
                return ItemStack.EMPTY;
            }
        }
        finishMove(slot, stack);
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }

    private static void finishMove(Slot slot, ItemStack rest) {
        if (rest.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
    }

    /** 假人身上的一格。拿走也走 {@link #setTheItem}，假人才会跟着换生物类型、关 Boss 模式。 */
    private record EquipmentContainer(TargetDummyEntity dummy, EquipmentSlot slot) implements ContainerSingleItem {
        @Override
        public ItemStack getTheItem() {
            return this.dummy.getItemBySlot(this.slot);
        }

        @Override
        public void setTheItem(ItemStack stack) {
            this.dummy.setItemSlot(this.slot, stack);
            if (!stack.isEmpty()) {
                this.dummy.setGuaranteedDrop(this.slot);
            }
            DummyEquipment.afterChange(this.dummy, this.slot, stack);
        }

        @Override
        public ItemStack splitTheItem(int count) {
            ItemStack current = this.getTheItem();
            if (current.isEmpty() || count <= 0) {
                return ItemStack.EMPTY;
            }
            int taken = Math.min(count, current.getCount());
            ItemStack result = current.copyWithCount(taken);
            this.setTheItem(taken < current.getCount() ? current.copyWithCount(current.getCount() - taken) : ItemStack.EMPTY);
            return result;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean stillValid(Player player) {
            return this.dummy.isAlive() && player.isWithinEntityInteractionRange(this.dummy, REACH);
        }
    }

    private class DummySlot extends Slot {
        private final EquipmentSlot slot;
        private final Identifier emptyIcon;

        DummySlot(Container container, EquipmentSlot slot, int x, int y, Identifier emptyIcon) {
            super(container, 0, x, y);
            this.slot = slot;
            this.emptyIcon = emptyIcon;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return DummyEquipmentMenu.this.dummy != null
                    && DummyEquipment.canPlace(DummyEquipmentMenu.this.dummy, this.slot, stack);
        }

        @Override
        public Identifier getNoItemIcon() {
            return this.emptyIcon;
        }
    }
}
