package dorkix.armored.elytra.mixin.client;

import dorkix.armored.elytra.ArmoredElytra;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ArmorFeatureRenderer.class)
public class ArmoredElytraModelMixin {
    @ModifyVariable(method = "renderArmor", at = @At("STORE"), ordinal = 0)
    private ItemStack replaceElytraWithChestplate(ItemStack stack) {
        return ArmoredElytra.isArmoredElytra(stack) ? ArmoredElytra.originalArmor(stack) : stack;
    }
}
