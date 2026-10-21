package com.protoano.granules.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Item.Properties.class)
public abstract class WoodenSpearDurabilityMixin {
    @WrapOperation(method = "spear", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ToolMaterial;durability()I"))
    private int granules$durableWood(ToolMaterial material, Operation<Integer> original) {
        int durability = original.call(material);
        return material == ToolMaterial.WOOD ? durability * 4 : durability;
    }
}
