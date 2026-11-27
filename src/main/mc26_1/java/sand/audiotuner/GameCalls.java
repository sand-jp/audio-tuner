package sand.audiotuner;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** What the game names differently from one version to the next, for Minecraft 26.1. The rest of the mod is the same. */
public final class GameCalls {
	private GameCalls() {
	}

	public static Screen screen(Minecraft minecraft) {
		return minecraft.screen;
	}

	public static void setScreen(Minecraft minecraft, Screen screen) {
		minecraft.setScreen(screen);
	}
}
