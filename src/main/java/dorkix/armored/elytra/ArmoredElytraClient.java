package dorkix.armored.elytra;

import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;

public class ArmoredElytraClient implements ClientModInitializer {
    private static final Map<String, Float> MATERIALS = Map.of(
        "minecraft:leather_chestplate", 0.1f, "minecraft:chainmail_chestplate", 0.2f,
        "minecraft:iron_chestplate", 0.3f, "minecraft:golden_chestplate", 0.4f,
        "minecraft:diamond_chestplate", 0.5f, "minecraft:netherite_chestplate", 0.6f);
    private static final Map<String, Float> TRIMS = Map.of(
        "minecraft:quartz", 0.001f, "minecraft:iron", 0.002f, "minecraft:netherite", 0.003f,
        "minecraft:redstone", 0.004f, "minecraft:copper", 0.005f, "minecraft:gold", 0.006f,
        "minecraft:emerald", 0.007f, "minecraft:diamond", 0.008f, "minecraft:lapis", 0.009f,
        "minecraft:amethyst", 0.010f);

    @Override public void onInitializeClient() {
        ModelPredicateProviderRegistry.register(Items.ELYTRA, new Identifier("armored"), (stack, world, entity, seed) -> {
            if (!ArmoredElytra.isArmoredElytra(stack)) return 0;
            NbtCompound armor = stack.getNbt().getCompound(ArmoredElytra.CHESTPLATE_DATA);
            float material = MATERIALS.getOrDefault(armor.getString("id"), 0f);
            String trim = armor.getCompound("tag").getCompound("Trim").getString("material");
            return material == 0 ? 0 : material + TRIMS.getOrDefault(trim, 0f);
        });
        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> {
            if (tintIndex != 1 || !ArmoredElytra.isArmoredElytra(stack)) return -1;
            ItemStack armor = ArmoredElytra.originalArmor(stack);
            if (!armor.isOf(Items.LEATHER_CHESTPLATE)) return -1;
            NbtCompound display = armor.getSubNbt("display");
            return display != null && display.contains("color", 99) ? display.getInt("color") : 0xA06540;
        }, Items.ELYTRA);
    }
}
