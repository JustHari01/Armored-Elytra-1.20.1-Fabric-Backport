package dorkix.armored.elytra.mixin;

import dorkix.armored.elytra.ArmoredElytra;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.registry.tag.DamageTypeTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Shadow public abstract net.minecraft.item.ItemStack getStack();

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void preserveFireproofArmor(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (source.isIn(DamageTypeTags.IS_FIRE) && ArmoredElytra.isArmoredElytra(getStack())) {
            var armor = ArmoredElytra.originalArmor(getStack());
            if (!armor.isEmpty() && armor.getItem().isFireproof()) cir.setReturnValue(false);
        }
    }
}
