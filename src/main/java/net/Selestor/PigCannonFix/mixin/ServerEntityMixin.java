package net.Selestor.PigCannonFix.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.function.Consumer;
import net.Selestor.PigCannonFix.LazyLinkedPig;
import net.Selestor.PigCannonFix.PigPositionTracker;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerEntity.class)
abstract class ServerEntityMixin implements PigPositionTracker {
    @Shadow @Final private Entity entity;
    @Shadow @Final private ServerEntity.Synchronizer synchronizer;
    @Shadow @Final private VecDeltaCodec positionCodec;
    @Unique private Entity pigCannonFix$hiddenVehicle;

    @Override
    public boolean pigCannonFix$hasPendingPositionSync() {
        if (LazyLinkedPig.isDisplacedSoloPassenger(entity)) {
            return entity.getVehicle() != pigCannonFix$hiddenVehicle
                || !entity.trackingPosition().equals(positionCodec.getBase());
        }
        return pigCannonFix$hiddenVehicle != null;
    }

    @Inject(method = "sendChanges", at = @At("HEAD"))
    private void pigCannonFix$syncPassengerVisibility(CallbackInfo ci) {
        pigCannonFix$updateVehicleVisibility();
    }

    @Inject(method = "sendPairingData", at = @At("TAIL"))
    private void pigCannonFix$sendCurrentPositionOnPairing(
        ServerPlayer player, Consumer<Packet<ClientGamePacketListener>> send, CallbackInfo ci
    ) {
        pigCannonFix$updateVehicleVisibility();
        // The vanilla spawn packet uses the tracker's position from its last update.
        if (LazyLinkedPig.isLinked(entity) && !entity.trackingPosition().equals(positionCodec.getBase())) {
            send.accept(ClientboundEntityPositionSyncPacket.of(entity));
        }
    }

    @Unique
    private void pigCannonFix$updateVehicleVisibility() {
        Entity vehicle = LazyLinkedPig.isDisplacedSoloPassenger(entity) ? entity.getVehicle() : null;
        if (vehicle == pigCannonFix$hiddenVehicle) {
            return;
        }
        Entity previous = pigCannonFix$hiddenVehicle;
        pigCannonFix$hiddenVehicle = vehicle;
        if (previous != null) {
            pigCannonFix$sendVehiclePassengers(previous);
        }
        if (vehicle != null) {
            pigCannonFix$sendVehiclePassengers(vehicle);
            if (entity.trackingPosition().equals(positionCodec.getBase())) {
                // Re-send an unchanged position after removing the client's seat constraint.
                synchronizer.sendToTrackingPlayers(ClientboundEntityPositionSyncPacket.of(entity));
            }
        }
    }

    @Unique
    private static void pigCannonFix$sendVehiclePassengers(Entity vehicle) {
        if (!vehicle.isRemoved() && vehicle.level() instanceof ServerLevel level) {
            level.getChunkSource().sendToTrackingPlayers(vehicle, new ClientboundSetPassengersPacket(vehicle));
        }
    }

    @WrapOperation(
        method = "sendChanges",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/game/VecDeltaCodec;setBase(Lnet/minecraft/world/phys/Vec3;)V",
            ordinal = 0
        )
    )
    private void pigCannonFix$sendLinkedPigPosition(VecDeltaCodec codec, Vec3 position, Operation<Void> original) {
        // This call is in the passenger branch. Keep its usual velocity synchronization.
        boolean moved = !position.equals(codec.getBase());
        original.call(codec, position);
        if (moved && LazyLinkedPig.isLinked(entity)) {
            synchronizer.sendToTrackingPlayers(ClientboundEntityPositionSyncPacket.of(entity, PositionPath.of(position)));
        }
    }
}
