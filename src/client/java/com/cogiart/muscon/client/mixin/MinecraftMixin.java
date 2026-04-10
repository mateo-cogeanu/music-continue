package com.cogiart.muscon.client.mixin;

import com.cogiart.muscon.client.MusicContinueState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Shadow
	public ClientLevel level;

	@Shadow
	public Screen screen;

	@Unique
	private boolean musicContinue$hadLevelBeforeSetLevel;

	@Inject(method = "setLevel", at = @At("HEAD"))
	private void musicContinue$capturePreviousLevel(ClientLevel level, CallbackInfo ci) {
		this.musicContinue$hadLevelBeforeSetLevel = this.level != null;
	}

	@Inject(method = "setScreen", at = @At("HEAD"))
	private void musicContinue$startMenuFadeBeforeWorldLoad(Screen screen, CallbackInfo ci) {
		if (this.level != null) {
			return;
		}

		if (screen instanceof LevelLoadingScreen || screen instanceof ProgressScreen) {
			MusicContinueState.setFadeOutMenuTrackOnWorldJoin(true);
		}
	}

	@Inject(method = "setLevel", at = @At("TAIL"))
	private void musicContinue$clearPreviousLevelFlag(ClientLevel level, CallbackInfo ci) {
		this.musicContinue$hadLevelBeforeSetLevel = false;
	}

	@Redirect(
		method = "updateLevelInEngines(Lnet/minecraft/client/multiplayer/ClientLevel;Z)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/sounds/SoundManager;stop()V"
		)
	)
	private void musicContinue$keepMusicAcrossWorldExit(SoundManager soundManager, ClientLevel level, boolean stopAllSounds) {
		if (level == null && MusicContinueState.currentTrackStartedInGame()) {
			MusicContinueState.setFadeOutMenuTrackOnWorldJoin(false);
			for (SoundSource source : SoundSource.values()) {
				if (source != SoundSource.MUSIC && source != SoundSource.MASTER) {
					soundManager.stop(null, source);
				}
			}
			return;
		}

		if (level == null && this.screen instanceof ProgressScreen && this.level == null) {
			MusicContinueState.setFadeOutMenuTrackOnWorldJoin(true);
			for (SoundSource source : SoundSource.values()) {
				if (source != SoundSource.MUSIC && source != SoundSource.MASTER) {
					soundManager.stop(null, source);
				}
			}
			return;
		}

		if (!this.musicContinue$hadLevelBeforeSetLevel && level != null) {
			MusicContinueState.setFadeOutMenuTrackOnWorldJoin(true);
			for (SoundSource source : SoundSource.values()) {
				if (source != SoundSource.MUSIC && source != SoundSource.MASTER) {
					soundManager.stop(null, source);
				}
			}
			return;
		}

		MusicContinueState.setFadeOutMenuTrackOnWorldJoin(false);
		soundManager.stop();
	}
}
