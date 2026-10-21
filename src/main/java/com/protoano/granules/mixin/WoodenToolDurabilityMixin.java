package com.protoano.granules.mixin;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ToolMaterial.class)
public abstract class WoodenToolDurabilityMixin {
    @Inject(method = "applyCommonProperties", at = @At("RETURN"))
    private void granules$durableWood(Item.Properties properties, CallbackInfoReturnable<Item.Properties> callback) {
        if ((Object) this == ToolMaterial.WOOD) {
            callback.getReturnValue().durability(ToolMaterial.WOOD.durability() * 4);
        }
    }
}
