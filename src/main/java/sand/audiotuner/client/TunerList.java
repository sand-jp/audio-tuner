package sand.audiotuner.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

/** Rows of controls in two columns, as wide as the window allows, scrolling when there are more than fit. */
final class TunerList extends ContainerObjectSelectionList<TunerList.Row> {
	static final int GAP = 10;
	/** The width of one column. */
	final int column;
	/** Both columns and the gap between. */
	final int full;

	TunerList(Minecraft minecraft, int width, HeaderAndFooterLayout layout) {
		super(minecraft, width, layout.getContentHeight(), layout.getHeaderHeight(), 24);
		column = columnFor(width);
		full = column * 2 + GAP;
	}

	/**
	 * Two columns of up to 200, with room at the sides; at least 150, but never so wide that the scroll bar (8 past the
	 * rows, 6 wide) leaves the window.
	 */
	static int columnFor(int screenWidth) {
		int widest = (screenWidth - 28 - GAP) / 2;
		return Math.min(widest, Math.max(150, Math.min(200, (screenWidth - 60 - GAP) / 2)));
	}

	@Override
	public int getRowWidth() {
		return full;
	}

	/** One control in each column; either may be null. */
	void pair(AbstractWidget left, AbstractWidget right) {
		Row row = new Row(null);
		if (left != null) {
			row.add(left, 0);
		}
		if (right != null) {
			row.add(right, column + GAP);
		}
		addEntry(row);
	}

	/** One control across both columns. */
	void full(AbstractWidget widget) {
		Row row = new Row(null);
		row.add(widget, 0);
		addEntry(row);
	}

	/** The heading of a group of rows, with a control in the right column if not null. */
	void section(Component text, AbstractWidget right) {
		Row row = new Row(text.copy().withStyle(ChatFormatting.BOLD, ChatFormatting.YELLOW));
		if (right != null) {
			row.add(right, column + GAP);
		}
		addEntry(row);
	}

	final class Row extends ContainerObjectSelectionList.Entry<Row> {
		private final List<AbstractWidget> widgets = new ArrayList<>();
		private final List<Integer> offsets = new ArrayList<>();
		private final Component label;

		Row(Component label) {
			this.label = label;
		}

		void add(AbstractWidget widget, int offset) {
			widgets.add(widget);
			offsets.add(offset);
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
			var font = minecraft.font;
			if (label != null) {
				graphics.text(font, label, getContentX() + 4, getContentY() + (20 - font.lineHeight) / 2 + 1, 0xFFFFFFFF);
			}
			for (int i = 0; i < widgets.size(); i++) {
				AbstractWidget w = widgets.get(i);
				w.setPosition(getContentX() + offsets.get(i), getContentY());
				w.extractRenderState(graphics, mouseX, mouseY, partialTick);
			}
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return widgets;
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return widgets;
		}
	}
}
