package net.nullcoil.soulscorch.mixin.livingentity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.nullcoil.soulscorch.entity.ai.SoulborneCat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// a spare life works like a Totem of Undying
@Mixin(LivingEntity.class)
public abstract class SoulborneCatLivesMixin {
    @Inject(method = "checkTotemDeathProtection", at = @At("HEAD"), cancellable = true)
    private void soulscorch$spendLife(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof SoulborneCat cat && cat.spendLife(source)) cir.setReturnValue(true);
    }
}
