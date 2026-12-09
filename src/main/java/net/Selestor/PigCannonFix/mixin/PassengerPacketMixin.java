package net.Selestor.PigCannonFix.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.List;
import net.Selestor.PigCannonFix.LazyLinkedPig;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientboundSetPassengersPacket.class)
abstract class PassengerPacketMixin {
    @ModifyExpressionValue(
        method = "<init>(Lnet/minecraft/world/entity/Entity;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getPassengers()Ljava/util/List;")
    )
    private List<Entity> pigCannonFix$omitDisplacedPigs(List<Entity> passengers) {
        // Removing a passenger from a shared boat changes where the client seats the other passenger.
        return !passengers.isEmpty() && LazyLinkedPig.isDisplacedSoloPassenger(passengers.getFirst())
            ? List.of() : passengers;
    }
}
