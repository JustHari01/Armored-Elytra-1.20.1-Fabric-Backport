package dorkix.armored.elytra;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.ModInitializer;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ArmoredElytra implements ModInitializer {
    public static final String MOD_ID = "armored_elytra";
    public static final String ELYTRA_DATA = MOD_ID + ":elytra";
    public static final String CHESTPLATE_DATA = MOD_ID + ":chestplate";

    @Override public void onInitialize() {}

    public static boolean isArmoredElytra(ItemStack stack) {
        if (!stack.isOf(Items.ELYTRA) || stack.getNbt() == null) return false;
        return stack.getNbt().contains(ELYTRA_DATA, 10)
            && stack.getNbt().contains(CHESTPLATE_DATA, 10)
            && !stack.getNbt().getCompound(ELYTRA_DATA).isEmpty()
            && !stack.getNbt().getCompound(CHESTPLATE_DATA).isEmpty();
    }

    public static ItemStack originalElytra(ItemStack stack) {
        return isArmoredElytra(stack) ? ItemStack.fromNbt(stack.getNbt().getCompound(ELYTRA_DATA)) : ItemStack.EMPTY;
    }

    public static ItemStack originalArmor(ItemStack stack) {
        return isArmoredElytra(stack) ? ItemStack.fromNbt(stack.getNbt().getCompound(CHESTPLATE_DATA)) : ItemStack.EMPTY;
    }

    public static boolean canCombine(ItemStack elytra, ItemStack armor) {
        return elytra.isOf(Items.ELYTRA) && !isArmoredElytra(elytra)
            && elytra.getCount() == 1 && armor.getCount() == 1
            && armor.getItem() instanceof ArmorItem item && item.getSlotType() == EquipmentSlot.CHEST;
    }

    public static ItemStack combine(ItemStack elytra, ItemStack armor, String name) {
        if (!canCombine(elytra, armor)) return ItemStack.EMPTY;
        ItemStack result = elytra.copy();
        NbtCompound data = result.getOrCreateNbt();
        data.put(ELYTRA_DATA, elytra.writeNbt(new NbtCompound()));
        data.put(CHESTPLATE_DATA, armor.writeNbt(new NbtCompound()));
        data.remove("AttributeModifiers");
        armor.getAttributeModifiers(EquipmentSlot.CHEST).forEach(
            (attribute, modifier) -> result.addAttributeModifier(attribute, modifier, EquipmentSlot.CHEST));
        NbtCompound trim = armor.getSubNbt("Trim");
        if (trim != null) data.put("Trim", trim.copy());
        Map<Enchantment, Integer> enchantments = new HashMap<>(EnchantmentHelper.get(elytra));
        EnchantmentHelper.get(armor).forEach((enchantment, level) ->
            enchantments.merge(enchantment, level, Math::max));
        EnchantmentHelper.set(enchantments, result);
        boolean named = name != null && !name.isBlank();
        result.setCustomName((named ? Text.literal(name) : Text.translatable("item.armored_elytra.item_name"))
            .setStyle(Style.EMPTY.withItalic(named).withColor(Formatting.LIGHT_PURPLE)));
        NbtCompound display = result.getOrCreateSubNbt("display");
        NbtList lore = display.contains("Lore", 9) ? display.getList("Lore", 8).copy() : new NbtList();
        lore.add(NbtString.of(Text.Serializer.toJson(Text.literal("With chestplate:").formatted(Formatting.GRAY))));
        lore.add(NbtString.of(Text.Serializer.toJson(armor.getName().copy().formatted(Formatting.LIGHT_PURPLE))));
        display.put("Lore", lore);
        return result;
    }

    public static ItemStack splitElytra(ItemStack combined) {
        ItemStack elytra = originalElytra(combined);
        ItemStack armor = originalArmor(combined);
        if (elytra.isEmpty() || armor.isEmpty()) return ItemStack.EMPTY;
        elytra.setDamage(combined.getDamage());
        Map<Enchantment, Integer> original = new HashMap<>(EnchantmentHelper.get(elytra));
        Map<Enchantment, Integer> armorEnchants = EnchantmentHelper.get(armor);
        EnchantmentHelper.get(combined).forEach((enchantment, level) -> {
            if (original.containsKey(enchantment) || (!armorEnchants.containsKey(enchantment) && enchantment.isAcceptableItem(elytra))) {
                original.merge(enchantment, level, Math::max);
            }
        });
        EnchantmentHelper.set(original, elytra);
        return elytra;
    }
}
