package net.Selestor.PigCannonFix.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.Selestor.PigCannonFix.LazyLinkedPig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ServerExplosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerExplosion.class)
abstract class ServerExplosionMixin {
    @WrapOperation(
        method = "hurtEntities",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isPushedByExplosions()Z")
    )
    private boolean pigCannonFix$allowLazyPigKnockback(Entity entity, Operation<Boolean> original) {
        return original.call(entity) || LazyLinkedPig.isDisplacedFromSeat(entity);
    }

    @WrapOperation(
        method = "hurtEntities",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getControllingPassengerOrSelf()Lnet/minecraft/world/entity/Entity;"
        )
    )
    private Entity pigCannonFix$accumulateVelocityOnServer(Entity entity, Operation<Entity> original) {
        // Use vanilla's server knockback branch so the frozen pig stores each impulse.
        return LazyLinkedPig.isDisplacedFromSeat(entity) ? entity : original.call(entity);
    }
}
