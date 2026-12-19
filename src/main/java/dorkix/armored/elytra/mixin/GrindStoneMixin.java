package dorkix.armored.elytra.mixin;

import dorkix.armored.elytra.ArmoredElytra;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GrindstoneScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GrindstoneScreenHandler.class)
public abstract class GrindStoneMixin extends ScreenHandler {
    protected GrindStoneMixin(ScreenHandlerType<?> type, int syncId) { super(type, syncId); }
    @Shadow @Final private Inventory result;
    @Shadow @Final Inventory input;

    @Inject(method = "updateResult", at = @At("RETURN"))
    private void showChestplate(CallbackInfo ci) {
        ItemStack first = input.getStack(0);
        ItemStack second = input.getStack(1);
        if (!first.isEmpty() && !second.isEmpty()
                && (ArmoredElytra.isArmoredElytra(first) || ArmoredElytra.isArmoredElytra(second))) {
            result.setStack(0, ItemStack.EMPTY);
            sendContentUpdates();
            return;
        }
        ItemStack combined = first.isEmpty() ? second : first;
        if (!ArmoredElytra.isArmoredElytra(combined)) return;
        result.setStack(0, ArmoredElytra.originalArmor(combined));
        sendContentUpdates();
    }
}
