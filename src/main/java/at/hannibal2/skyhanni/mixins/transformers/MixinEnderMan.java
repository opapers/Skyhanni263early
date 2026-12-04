package at.hannibal2.skyhanni.mixins.transformers;

import at.hannibal2.skyhanni.events.entity.EndermanTeleportAnimationEvent;
// Wildcard so the 26.3 EnderMan -> Enderman import replacement in stonecutter.gradle.kts doesn't apply here
import net.minecraft.world.entity.monster.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//? if >= 26.3 {
/*@Mixin(Enderman.class)
*///?} else {
@Mixin(EnderMan.class)
//?}
public abstract class MixinEnderMan {

    @Inject(method = "teleport(DDD)Z", at = @At(value = "HEAD"), cancellable = true)
    private void onLivingUpdate(double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        //? if >= 26.3 {
        /*Enderman enderman = (Enderman) (Object) this;
        *///?} else {
        EnderMan enderman = (EnderMan) (Object) this;
        //?}
        if (new EndermanTeleportAnimationEvent(enderman).post().isCancelled()) cir.setReturnValue(false);
    }
}
