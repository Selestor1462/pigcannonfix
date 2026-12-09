package net.Selestor.PigCannonFix.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.Selestor.PigCannonFix.PigPositionTracker;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.pig.Pig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChunkMap.class)
abstract class ChunkMapMixin {
    @Shadow @Final private Int2ObjectMap<?> entityMap;

    @WrapOperation(
        method = "tick()V",
        at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/Entity;needsSync:Z")
    )
    private boolean pigCannonFix$syncWhenVehicleStateChanges(Entity entity, Operation<Boolean> original) {
        if (original.call(entity)) {
            return true;
        }
        if (entity instanceof Pig
            && entityMap.get(entity.getId()) instanceof TrackedEntityAccessor tracked
            && ((PigPositionTracker) tracked.pigCannonFix$getServerEntity()).pigCannonFix$hasPendingPositionSync()) {
            // A stationary pig in a lazy chunk can otherwise miss a change to its vehicle's tracking state.
            entity.needsSync = true;
            return true;
        }
        return false;
    }
}
