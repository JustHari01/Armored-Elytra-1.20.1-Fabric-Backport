package dorkix.armored.elytra.mixin;

import dorkix.armored.elytra.ArmoredElytra;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ForgingScreenHandler;
import net.minecraft.screen.Property;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.entity.player.PlayerInventory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreenHandler.class)
public abstract class AnvilMenuMixin extends ForgingScreenHandler {
    protected AnvilMenuMixin(ScreenHandlerType<?> type, int syncId, PlayerInventory inventory,
            net.minecraft.screen.ScreenHandlerContext context) {
        super(type, syncId, inventory, context);
    }
    @Shadow @Final private Property levelCost;
    @Shadow private String newItemName;
    @Shadow private int repairItemUsage;

    @Inject(method = "updateResult", at = @At("RETURN"))
    private void combineChestplate(CallbackInfo ci) {
        ItemStack first = input.getStack(0);
        ItemStack second = input.getStack(1);
        ItemStack result = ArmoredElytra.combine(first, second, newItemName);
        if (result.isEmpty()) result = ArmoredElytra.combine(second, first, newItemName);
        if (result.isEmpty()) return;
        output.setStack(0, result);
        repairItemUsage = 0;
        levelCost.set(1);
        sendContentUpdates();
    }
}
