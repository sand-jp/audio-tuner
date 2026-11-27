package sand.audiotuner.client;

import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import sand.audiotuner.Tuner;

/** This mod's screens: a title, the rows, and buttons at the bottom. */
abstract class TunerBaseScreen extends Screen {
	protected final Screen lastScreen;
	protected HeaderAndFooterLayout layout;
	protected TunerList list;
	/** The column the controls were made for. */
	private int builtColumn;

	TunerBaseScreen(Screen lastScreen, Component title) {
		super(title);
		this.lastScreen = lastScreen;
	}

	/** The width of one column. */
	int column() {
		return TunerList.columnFor(width);
	}

	@Override
	protected void init() {
		builtColumn = column();
		layout = new HeaderAndFooterLayout(this);
		addHeader();
		list = layout.addToContents(new TunerList(minecraft, width, layout));
		addRows();
		addFooter();
		layout.visitWidgets(this::addRenderableWidget);
		repositionElements();
	}

	/** Above the rows, not scrolling with them: the title. */
	protected void addHeader() {
		layout.addTitleHeader(title, font);
	}

	protected abstract void addRows();

	protected abstract void addFooter();

	@Override
	protected void repositionElements() {
		if (list != null && column() != builtColumn) {
			// The controls' widths come from the column: made again for the new window
			rebuildWidgets();
			return;
		}
		layout.arrangeElements();
		if (list != null) {
			list.updateSize(width, layout);
		}
	}

	/** Saved on the way out of each screen, also when the game is closed with it open: it calls this then. */
	@Override
	public void removed() {
		Tuner.save();
	}

	@Override
	public void tick() {
		super.tick();
		TestSound.INSTANCE.tick(minecraft);
	}
}
