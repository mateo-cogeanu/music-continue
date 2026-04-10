package com.cogiart.muscon.client.mixin;

import com.cogiart.muscon.client.MusicContinueState;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundManager.class)
public abstract class SoundManagerMixin {
	@Inject(method = "stop(Lnet/minecraft/client/resources/sounds/SoundInstance;)V", at = @At("HEAD"), cancellable = true)
	private void musicContinue$blockDirectMusicStopDuringJoinFade(SoundInstance soundInstance, CallbackInfo ci) {
		if (!MusicContinueState.fadeOutMenuTrackOnWorldJoin()) {
			return;
		}

		if (MusicContinueState.allowMusicStopDuringJoinFade()) {
			return;
		}

		if (soundInstance != null && soundInstance.getSource() == SoundSource.MUSIC) {
			ci.cancel();
		}
	}
}
