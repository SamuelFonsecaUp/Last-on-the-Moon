package com.samtche.lastonthemoon.item;

import com.samtche.lastonthemoon.menu.EvaSuitMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Modular Tier 1 EVA Suit Chestplate storing 1 Oxygen slot, 1 Battery slot,
 * and 2 Module slots using DataComponents.CONTAINER.
 */
public class BasicEvaChestplateItem extends ArmorItem {
    public static final int SLOT_OXYGEN = 0;
    public static final int SLOT_ENERGY = 1;
    public static final int SLOT_MODULE_1 = 2;
    public static final int SLOT_MODULE_2 = 3;
    public static final int TOTAL_SLOTS = 4;

    public BasicEvaChestplateItem(Holder<ArmorMaterial> material, Properties properties) {
        super(material, Type.CHESTPLATE, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                int slotIndex = (hand == InteractionHand.MAIN_HAND)
                        ? player.getInventory().selected
                        : net.minecraft.world.entity.player.Inventory.SLOT_OFFHAND;
                openSuitMenu(serverPlayer, stack, false, slotIndex);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    public static void openSuitMenu(ServerPlayer player, ItemStack chestplate, boolean fromArmorSlot, int inventoryIndex) {
        player.openMenu(
                new SimpleMenuProvider(
                        (id, inv, p) -> new EvaSuitMenu(id, inv, chestplate, fromArmorSlot, inventoryIndex),
                        Component.translatable("container.lastonthemoon.eva_suit")
                ),
                buf -> {
                    buf.writeBoolean(fromArmorSlot);
                    buf.writeVarInt(inventoryIndex);
                }
        );
    }

    public static NonNullList<ItemStack> getContents(ItemStack chestplate) {
        NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
        ItemContainerContents contents = chestplate.get(DataComponents.CONTAINER);
        if (contents != null) {
            contents.copyInto(items);
        }
        return items;
    }

    public static void saveContents(ItemStack chestplate, NonNullList<ItemStack> items) {
        chestplate.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
    }

    public static ItemStack getSlotStack(ItemStack chestplate, int slot) {
        return getContents(chestplate).get(slot);
    }

    public static void setSlotStack(ItemStack chestplate, int slot, ItemStack newStack) {
        NonNullList<ItemStack> items = getContents(chestplate);
        items.set(slot, newStack);
        saveContents(chestplate, items);
    }

    public static boolean hasModule(ItemStack chestplate, Item moduleItem) {
        if (chestplate.isEmpty() || !(chestplate.getItem() instanceof BasicEvaChestplateItem)) {
            return false;
        }
        NonNullList<ItemStack> items = getContents(chestplate);
        return items.get(SLOT_MODULE_1).is(moduleItem) || items.get(SLOT_MODULE_2).is(moduleItem);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("tooltip.lastonthemoon.eva_suit_open")
                .withStyle(ChatFormatting.AQUA));
        ItemStack oxy = getSlotStack(stack, SLOT_OXYGEN);
        ItemStack bat = getSlotStack(stack, SLOT_ENERGY);
        if (!oxy.isEmpty() && oxy.getItem() instanceof OxygenTankItem tank) {
            if (tank.isInfinite()) {
                tooltipComponents.add(Component.translatable("tooltip.lastonthemoon.oxygen_eternal")
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
            } else {
                tooltipComponents.add(Component.translatable("tooltip.lastonthemoon.oxygen_charge",
                        tank.getOxygen(oxy), tank.getMaxOxygen()).withStyle(ChatFormatting.BLUE));
            }
        }
        if (!bat.isEmpty() && bat.getItem() instanceof DroneBatteryItem battery) {
            tooltipComponents.add(Component.translatable("tooltip.lastonthemoon.energy_charge",
                    battery.getEnergy(bat), battery.getMaxEnergy()).withStyle(ChatFormatting.YELLOW));
        }
    }
}
