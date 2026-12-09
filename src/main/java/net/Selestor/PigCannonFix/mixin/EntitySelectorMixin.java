package net.Selestor.PigCannonFix.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.Selestor.PigCannonFix.LazyLinkedPig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntitySelector.class)
abstract class EntitySelectorMixin {
    @WrapOperation(
        method = "lambda$pushableBy$0",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isPushable()Z")
    )
    private static boolean pigCannonFix$allowVehicleInteraction(
        Entity candidate, Operation<Boolean> original, Entity vehicle
    ) {
        if (original.call(candidate)) {
            return true;
        }
        // Keep the rest of the selector, including scoreboard collision rules.
        if (vehicle instanceof AbstractBoat) {
            return (!vehicle.isVehicle() && LazyLinkedPig.canBePickedUp(candidate))
                || LazyLinkedPig.canStoreBoatImpulse(candidate);
        }
        return vehicle instanceof AbstractMinecart cart && cart.isRideable() && !cart.isVehicle()
            && LazyLinkedPig.canBePickedUp(candidate);
    }
}
