package local.monocreate.enchantments.mixin;

import local.monocreate.enchantments.Silence;
import net.bettercombat.api.WeaponAttributes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Better Combat sends its own sound packets, bypassing NeoForge's level sound events. */
@Pseudo
@Mixin(targets = "net.bettercombat.utils.SoundHelper", remap = false)
public abstract class BetterCombatSoundMixin {
    @Inject(method = "playSound", at = @At("HEAD"), cancellable = true)
    private static void silence$swing(ServerLevel level, Entity entity, WeaponAttributes.Sound sound, CallbackInfo ci) {
        // Better Combat invokes this inside swapHandAttributes: the attacking item is
        // already in MAIN_HAND, including offhand attacks. Do not select the hand twice.
        if (entity instanceof LivingEntity living && Silence.melee(living.getMainHandItem())) ci.cancel();
    }
}
