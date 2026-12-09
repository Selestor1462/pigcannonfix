package net.Selestor.PigCannonFix.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.Selestor.PigCannonFix.PigPositionTracker;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.pig.Pig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
abstract class TrackedEntityMixin {
    @Shadow @Final private ServerEntity serverEntity;

    @WrapOperation(
        method = "sendChanges",
        at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/Entity;needsSync:Z")
    )
    private boolean pigCannonFix$syncWhenVehicleStateChanges(Entity entity, Operation<Boolean> original) {
        if (original.call(entity)) {
            return true;
        }
        if (entity instanceof Pig && ((PigPositionTracker) serverEntity).pigCannonFix$hasPendingPositionSync()) {
            // A stationary pig in a lazy chunk can otherwise miss a change to its vehicle's tracking state.
            entity.needsSync = true;
            return true;
        }
        return false;
    }
}
