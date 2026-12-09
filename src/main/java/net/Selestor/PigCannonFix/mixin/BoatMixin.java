package net.Selestor.PigCannonFix.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.Selestor.PigCannonFix.LazyLinkedPig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractBoat.class)
abstract class BoatMixin {
    @WrapOperation(
        method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/vehicle/boat/AbstractBoat;push(Lnet/minecraft/world/entity/Entity;)V")
    )
    private void pigCannonFix$keepVanillaBoatMotion(AbstractBoat boat, Entity other, Operation<Void> original) {
        if (LazyLinkedPig.canBePickedUp(other)) {
            return; // The boat could not take this pig as a passenger.
        }
        if (!LazyLinkedPig.canStoreBoatImpulse(other)) {
            original.call(boat, other);
            return;
        }
        // The linked pig receives the vanilla impulse. Preserve the boat's pre-collision motion.
        Vec3 motion = boat.getDeltaMovement();
        boolean needsSync = boat.needsSync;
        try {
            original.call(boat, other);
        } finally {
            boat.setDeltaMovement(motion);
            boat.needsSync = needsSync;
        }
    }
}
