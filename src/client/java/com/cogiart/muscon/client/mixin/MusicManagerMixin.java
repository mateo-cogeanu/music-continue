package com.cogiart.muscon.client.mixin;

import com.cogiart.muscon.client.MusicContinueState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MusicManager.class)
public abstract class MusicManagerMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Shadow
	private static boolean canReplace(Music music, SoundInstance currentMusic) {
		throw new AssertionError();
	}

	@Shadow
	private SoundInstance currentMusic;

	@Shadow
	private float currentGain;

	@Shadow
	protected abstract boolean fadePlaying(float volume);

	@Unique
	private boolean musicContinue$allowStopDuringJoinFade;

	@Inject(method = "startPlaying", at = @At("TAIL"))
	private void musicContinue$rememberMusicOrigin(Music music, CallbackInfo ci) {
		MusicContinueState.setCurrentTrackStartedInGame(this.minecraft.level != null);
		MusicContinueState.setFadeOutMenuTrackOnWorldJoin(false);
	}

	@Inject(method = "stopPlaying()V", at = @At("TAIL"))
	private void musicContinue$clearMusicOrigin(CallbackInfo ci) {
		MusicContinueState.setCurrentTrackStartedInGame(false);
		MusicContinueState.setFadeOutMenuTrackOnWorldJoin(false);
		MusicContinueState.setAllowMusicStopDuringJoinFade(false);
	}

	@Inject(method = "stopPlaying()V", at = @At("HEAD"), cancellable = true)
	private void musicContinue$blockHardStopWhileFadingIntoWorld(CallbackInfo ci) {
		if (!MusicContinueState.fadeOutMenuTrackOnWorldJoin()) {
			return;
		}

		if (this.currentMusic == null) {
			return;
		}

		if (!this.musicContinue$allowStopDuringJoinFade && this.currentGain > 1.0E-4F) {
			ci.cancel();
		}
	}

	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void musicContinue$fadeOutMenuMusicAfterJoiningWorld(CallbackInfo ci) {
		if (this.currentMusic == null) {
			MusicContinueState.setCurrentTrackStartedInGame(false);
		}

		if (!MusicContinueState.fadeOutMenuTrackOnWorldJoin()) {
			return;
		}

		if (this.currentMusic == null) {
			if (this.minecraft.level == null) {
				ci.cancel();
				return;
			}

			MusicContinueState.setCurrentTrackStartedInGame(false);
			MusicContinueState.setFadeOutMenuTrackOnWorldJoin(false);
			return;
		}

		this.musicContinue$allowStopDuringJoinFade = true;
		MusicContinueState.setAllowMusicStopDuringJoinFade(true);
		boolean stillFading;
		try {
			stillFading = this.fadePlaying(0.0F);
		} finally {
			this.musicContinue$allowStopDuringJoinFade = false;
			MusicContinueState.setAllowMusicStopDuringJoinFade(false);
		}

		if (!stillFading) {
			MusicContinueState.setCurrentTrackStartedInGame(false);
			MusicContinueState.setFadeOutMenuTrackOnWorldJoin(false);
			return;
		}

		ci.cancel();
	}

	@Redirect(
		method = "tick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/sounds/MusicManager;canReplace(Lnet/minecraft/sounds/Music;Lnet/minecraft/client/resources/sounds/SoundInstance;)Z"
		)
	)
	private boolean musicContinue$keepGameMusicWhenOpeningMenus(Music desiredMusic, SoundInstance currentMusic) {
		if (this.musicContinue$shouldKeepCurrentTrack(desiredMusic)) {
			return false;
		}

		return canReplace(desiredMusic, currentMusic);
	}

	@Unique
	private boolean musicContinue$shouldKeepCurrentTrack(Music desiredMusic) {
		if (this.currentMusic == null) {
			return false;
		}

		return MusicContinueState.currentTrackStartedInGame()
			&& desiredMusic == Musics.MENU
			&& this.minecraft.level == null;
	}
}
