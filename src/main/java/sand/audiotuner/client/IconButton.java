package sand.audiotuner.client;

import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * A square button with a picture of the game's own (a texture of 16 by 16, drawn as it is: an item made outside a world
 * cannot be), or a symbol, on it; its name in the tooltip. While what it starts is on, a square for stop takes the
 * picture's place.
 */
final class IconButton extends Button {
	static final int SIZE = 20;
	private final Identifier texture;
	private final String symbol;
	private final BooleanSupplier on;

	IconButton(String texture, String symbol, Component name, BooleanSupplier on, OnPress press) {
		super(0, 0, SIZE, SIZE, name, press, DEFAULT_NARRATION);
		this.texture = texture == null ? null : Identifier.withDefaultNamespace("textures/" + texture + ".png");
		this.symbol = symbol;
		this.on = on;
		setTooltip(Tooltip.create(name));
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		extractDefaultSprite(graphics);
		int x = getX() + 2;
		int y = getY() + 2;
		if (on.getAsBoolean()) {
			graphics.fill(x + 3, y + 3, x + 13, y + 13, 0xFFFFFFFF);
		} else if (texture != null) {
			// Without naming the pipeline: its class moved in 26.3, and one jar serves 26.2 too
			graphics.blit(texture, x, y, x + 16, y + 16, 0, 1, 0, 1);
		} else {
			var font = Minecraft.getInstance().font;
			graphics.centeredText(font, Component.literal(symbol), getX() + SIZE / 2, getY() + (SIZE - font.lineHeight) / 2 + 1, 0xFFFFFFFF);
		}
	}
}
