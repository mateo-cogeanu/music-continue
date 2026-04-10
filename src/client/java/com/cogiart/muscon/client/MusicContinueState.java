package com.cogiart.muscon.client;

public final class MusicContinueState {
	private static boolean currentTrackStartedInGame;
	private static boolean fadeOutMenuTrackOnWorldJoin;
	private static boolean allowMusicStopDuringJoinFade;

	private MusicContinueState() {
	}

	public static boolean currentTrackStartedInGame() {
		return currentTrackStartedInGame;
	}

	public static void setCurrentTrackStartedInGame(boolean startedInGame) {
		currentTrackStartedInGame = startedInGame;
	}

	public static boolean fadeOutMenuTrackOnWorldJoin() {
		return fadeOutMenuTrackOnWorldJoin;
	}

	public static void setFadeOutMenuTrackOnWorldJoin(boolean fadeOutOnJoin) {
		fadeOutMenuTrackOnWorldJoin = fadeOutOnJoin;
	}

	public static boolean allowMusicStopDuringJoinFade() {
		return allowMusicStopDuringJoinFade;
	}

	public static void setAllowMusicStopDuringJoinFade(boolean allowMusicStop) {
		allowMusicStopDuringJoinFade = allowMusicStop;
	}
}
