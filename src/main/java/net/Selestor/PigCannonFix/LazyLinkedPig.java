package net.Selestor.PigCannonFix;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.phys.Vec3;

public final class LazyLinkedPig {
    private static final double SEAT_POSITION_TOLERANCE_SQUARED = 1.0E-7;

    private LazyLinkedPig() {
    }

    public static boolean canBePickedUp(Entity entity) {
        return !entity.isPassenger() && isPushablePigInLazyChunk(entity);
    }

    public static boolean canStoreBoatImpulse(Entity entity) {
        return isPushablePigInLazyChunk(entity) && isDisplacedFromSeat(entity);
    }

    private static boolean isPushablePigInLazyChunk(Entity entity) {
        return entity instanceof Pig pig && pig.level() instanceof ServerLevel level
            && !pig.isAlwaysTicking() && !level.isPositionEntityTicking(pig.blockPosition())
            && pig.isAlive() && !pig.isSpectator() && !pig.onClimbable();
    }

    public static boolean isLinked(Entity entity) {
        if (!(entity instanceof Pig pig) || !pig.isAlive() || !(pig.level() instanceof ServerLevel level)) {
            return false;
        }
        Entity vehicle = entity.getVehicle();
        return (vehicle instanceof AbstractMinecart || vehicle instanceof AbstractBoat)
            && !level.isPositionEntityTicking(entity.getRootVehicle().blockPosition());
    }

    public static boolean isDisplacedFromSeat(Entity entity) {
        if (!isLinked(entity)) {
            return false;
        }
        Entity vehicle = entity.getVehicle();
        Vec3 seatedPosition = vehicle.getPassengerRidingPosition(entity).subtract(entity.getVehicleAttachmentPoint(vehicle));
        return entity.position().distanceToSqr(seatedPosition) > SEAT_POSITION_TOLERANCE_SQUARED;
    }

    public static boolean isDisplacedSoloPassenger(Entity entity) {
        return isDisplacedFromSeat(entity) && entity.getVehicle().getPassengers().size() == 1;
    }
}
