package com.cogiart.muscon.client.mixin;

import com.cogiart.muscon.client.MusicContinueState;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.sounds.MusicManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
	@Redirect(
		method = "handleRespawn",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/sounds/MusicManager;stopPlaying()V"
		)
	)
	private void musicContinue$keepMusicDuringJoinFade(MusicManager musicManager) {
		if (!MusicContinueState.fadeOutMenuTrackOnWorldJoin()) {
			musicManager.stopPlaying();
			return;
		}
	}
}
