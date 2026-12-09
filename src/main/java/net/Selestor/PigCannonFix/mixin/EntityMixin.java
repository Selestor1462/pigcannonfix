package net.Selestor.PigCannonFix.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.Selestor.PigCannonFix.LazyLinkedPig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
abstract class EntityMixin {
    @Inject(
        method = "setPosRaw",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/entity/EntityInLevelCallback;onMove()V")
    )
    private void pigCannonFix$scheduleLinkedPigSync(double x, double y, double z, CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;
        if (LazyLinkedPig.isLinked(entity)) {
            entity.needsSync = true;
        }
    }

    @WrapOperation(
        method = "push(Lnet/minecraft/world/entity/Entity;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isPushable()Z", ordinal = 1)
    )
    private boolean pigCannonFix$allowBoatImpulse(Entity candidate, Operation<Boolean> original) {
        return original.call(candidate)
            || (Object) this instanceof AbstractBoat && LazyLinkedPig.canStoreBoatImpulse(candidate);
    }
}
