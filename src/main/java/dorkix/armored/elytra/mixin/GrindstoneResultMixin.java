package dorkix.armored.elytra.mixin;

import dorkix.armored.elytra.ArmoredElytra;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GrindstoneScreenHandler;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.screen.GrindstoneScreenHandler$4")
public abstract class GrindstoneResultMixin extends Slot {
    protected GrindstoneResultMixin(Inventory inventory, int slot, int x, int y) { super(inventory, slot, x, y); }
    @Shadow @Final GrindstoneScreenHandler field_16780;

    @Inject(method = "onTakeItem", at = @At("HEAD"), cancellable = true)
    private void takeChestplate(PlayerEntity player, ItemStack output, CallbackInfo ci) {
        Inventory input = ((GrindstoneInputAccessor) field_16780).getInput();
        int slot = input.getStack(0).isEmpty() ? 1 : 0;
        if (!input.getStack(1 - slot).isEmpty()) return;
        ItemStack combined = input.getStack(slot);
        if (!ArmoredElytra.isArmoredElytra(combined)) return;
        ItemStack elytra = ArmoredElytra.splitElytra(combined);
        if (elytra.isEmpty() || ArmoredElytra.originalArmor(combined).isEmpty()) return;
        input.setStack(slot, elytra);
        ci.cancel();
    }
}
