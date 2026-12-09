package net.Selestor.PigCannonFix.mixin;

import net.minecraft.server.level.ServerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
interface TrackedEntityAccessor {
    @Accessor("serverEntity")
    ServerEntity pigCannonFix$getServerEntity();
}
