package sand.audiotuner.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import sand.audiotuner.Tuner;
import sand.audiotuner.efx.Rig;
import sand.audiotuner.tune.Presets;
import sand.audiotuner.tune.TunerSettings;
import sand.audiotuner.GameCalls;

/**
 * The settings. At the top, not scrolling: the main switch, the preset and the test sounds; below, the rest in groups.
 * Changes are heard at once; Cancel puts back what was there when the screen opened, Done (or Escape) saves.
 */
public class TunerScreen extends TunerBaseScreen {
	static final String KEY = "audio_tuner.config.";
	private static final int TEST_GAP = 4;

	/** The settings as they were when the screen was opened, for Cancel. */
	final TunerSettings before;
	private Button presetButton;
	/** Controls that do nothing while what they belong to is off, with when they do something. */
	private final List<Runnable> greying = new ArrayList<>();

	public TunerScreen(Screen parent) {
		this(parent, Tuner.settings().copy());
	}

	TunerScreen(Screen parent, TunerSettings before) {
		super(parent, Component.translatable(KEY + "title"));
		this.before = before;
	}

	static TunerSettings settings() {
		return Tuner.settings();
	}

	/** This screen again with every control showing the settings as they are now. */
	void reopen() {
		GameCalls.setScreen(minecraft, new TunerScreen(lastScreen, before));
	}

	@Override
	protected void addHeader() {
		TunerSettings s = settings();
		int w = column();
		LinearLayout header = LinearLayout.vertical().spacing(4);
		header.defaultCellSetting().alignHorizontallyCenter();
		header.addChild(new StringWidget(title, font));

		LinearLayout top = header.addChild(LinearLayout.horizontal().spacing(TunerList.GAP));
		top.addChild(toggle("enabled", () -> s.enabled, on -> s.enabled = on, w, on -> toggleText("enabled", on)));
		presetButton = tooltip(Button.builder(presetText(), b -> GameCalls.setScreen(minecraft, new TunerPresetScreen(this))).width(w).build(), "preset");
		top.addChild(needs(presetButton, () -> true));

		// Test sounds: the words in the left column, the icons from the start of the right
		LinearLayout testRow = header.addChild(LinearLayout.horizontal().spacing(TunerList.GAP));
		FrameLayout label = testRow.addChild(new FrameLayout(w, 20));
		label.addChild(new StringWidget(Component.translatable(KEY + "test"), font), s1 -> s1.alignHorizontallyLeft().alignVerticallyMiddle().paddingLeft(4));
		FrameLayout icons = testRow.addChild(new FrameLayout(w, 20));
		int count = TestSound.Kind.values().length;
		int gap = Math.max(0, Math.min(TEST_GAP, (w - count * IconButton.SIZE) / (count - 1)));
		LinearLayout tests = icons.addChild(LinearLayout.horizontal().spacing(gap), s1 -> s1.alignHorizontallyLeft());
		tests.addChild(test("block/note_block", null, TestSound.Kind.INSTRUMENTS, "instruments"));
		tests.addChild(test("block/tnt_side", null, TestSound.Kind.EXPLOSION, "explosion"));
		tests.addChild(test("item/iron_boots", null, TestSound.Kind.STEPS, "steps"));
		tests.addChild(test(null, "♪", TestSound.Kind.MUSIC, "music"));
		tests.addChild(test("item/emerald", null, TestSound.Kind.VOICE, "voice"));
		tests.addChild(test("item/water_bucket", null, TestSound.Kind.RAIN, "rain"));
		tests.addChild(test("item/bell", null, TestSound.Kind.DIRECTION, "direction"));

		layout.addToHeader(header);
		header.arrangeElements();
		layout.setHeaderHeight(header.getHeight() + 14);
	}

	@Override
	protected void addRows() {
		greying.clear();
		TunerSettings s = settings();
		int w = column();
		list.full(needs(tooltip(Button.builder(targetsText(), b -> GameCalls.setScreen(minecraft, new TunerTargetsScreen(this)))
			.width(w * 2 + TunerList.GAP).build(), "targets"), () -> true));

		// What this sound device can do: the rig is made again when the device changes
		BooleanSupplier efx = () -> Tuner.rig() != null;
		BooleanSupplier room = () -> rig(r -> r.sends >= 2);
		// With two sends, echo takes the reverb's while reverb is off
		BooleanSupplier echoRoom = () -> rig(r -> r.sends >= 3 || r.sends == 2 && !s.reverb);
		BooleanSupplier angles = () -> rig(r -> r.stereoAngles);
		BooleanSupplier chains = () -> rig(r -> r.chains);

		list.section(Component.translatable(KEY + "equalizer"),
			can(needs(toggle("equalizer", () -> s.equalizer, on -> s.equalizer = on, w, TunerScreen::onOff), () -> true), "equalizer", efx));
		BooleanSupplier eq = () -> s.equalizer;
		list.pair(can(needs(hz("low_freq", 50, 800, 10, () -> s.lowFreq, v -> s.lowFreq = (float) v), eq), "low_freq", efx),
			can(needs(gain("low", () -> s.lowGain, v -> s.lowGain = (float) v), eq), "low", efx));
		list.pair(can(needs(hz("mid1_freq", 200, 3000, 50, () -> s.mid1Freq, v -> s.mid1Freq = (float) v), eq), "mid1_freq", efx),
			can(needs(gain("mid1", () -> s.mid1Gain, v -> s.mid1Gain = (float) v), eq), "mid1", efx));
		list.pair(can(needs(hz("mid2_freq", 1000, 8000, 100, () -> s.mid2Freq, v -> s.mid2Freq = (float) v), eq), "mid2_freq", efx),
			can(needs(gain("mid2", () -> s.mid2Gain, v -> s.mid2Gain = (float) v), eq), "mid2", efx));
		list.pair(can(needs(hz("high_freq", 4000, 16000, 250, () -> s.highFreq, v -> s.highFreq = (float) v), eq), "high_freq", efx),
			can(needs(gain("high", () -> s.highGain, v -> s.highGain = (float) v), eq), "high", efx));

		list.section(Component.translatable(KEY + "space"), null);
		list.pair(can(needs(toggle("reverb", () -> s.reverb, on -> s.reverb = on, w, on -> toggleText("reverb", on)), () -> true), "reverb", room),
			can(needs(percent("reverb_amount", 0, 100, 5, () -> s.reverbAmount * 100, v -> s.reverbAmount = (float) v / 100), () -> s.reverb), "reverb_amount", room));
		list.pair(can(needs(toggle("echo", () -> s.echo, on -> s.echo = on, w, on -> toggleText("echo", on)), () -> true), "echo", echoRoom, "unavailable.echo"),
			can(needs(percent("echo_amount", 0, 100, 5, () -> s.echoAmount * 100, v -> s.echoAmount = (float) v / 100), () -> s.echo), "echo_amount", echoRoom, "unavailable.echo"));
		list.pair(can(needs(toggle("width_on", () -> s.widthOn, on -> s.widthOn = on, w, on -> toggleText("width_on", on)), () -> true), "width_on", angles),
			can(needs(percent("width", 0, TunerSettings.WIDTH_MAX, 10, () -> s.width, v -> s.width = (float) v), () -> s.widthOn), "width", angles));

		list.section(Component.translatable(KEY + "loudness"), null);
		list.pair(can(needs(toggle("compressor", () -> s.compressor, on -> s.compressor = on, w, on -> toggleText("compressor", on)), () -> true), "compressor", chains),
			can(needs(percent("night_strength", 0, 100, 5, () -> s.nightStrength * 100, v -> s.nightStrength = (float) v / 100), () -> s.compressor), "night_strength", chains));
		grey();
	}

	private IconButton test(String texture, String symbol, TestSound.Kind kind, String key) {
		return new IconButton(texture, symbol, Component.translatable(KEY + "test." + key), () -> TestSound.INSTANCE.playing(kind),
			b -> TestSound.INSTANCE.toggle(minecraft, kind));
	}

	@Override
	protected void addFooter() {
		int w = (column() * 2 + TunerList.GAP - 16) / 3;
		LinearLayout row = layout.addToFooter(LinearLayout.horizontal().spacing(8));
		row.addChild(Button.builder(Component.translatable(KEY + "reset"), b -> GameCalls.setScreen(minecraft, new ConfirmScreen(yes -> {
			if (yes) {
				settings().set(new TunerSettings());
				Tuner.changed();
			}
			reopen();
		}, Component.translatable(KEY + "reset.title"), Component.translatable(KEY + "reset.message")))).width(w).build());
		row.addChild(Button.builder(CommonComponents.GUI_CANCEL, b -> {
			settings().set(before);
			Tuner.changed();
			leave();
		}).width(w).build());
		row.addChild(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).width(w).build());
	}

	/** The preset's name, with a star once changed from it by hand. */
	private Component presetText() {
		TunerSettings s = settings();
		Presets.Preset base = Presets.base(Tuner.presets(), s);
		Component name = base == null ? Component.translatable(KEY + "preset.custom")
			: Presets.changed(base, s) ? TunerPresetScreen.name(base).copy().append("*") : TunerPresetScreen.name(base);
		return Component.translatable(KEY + "preset", name);
	}

	private static Component targetsText() {
		int on = 0;
		for (String c : TunerSettings.CATEGORIES) {
			if (settings().tunes(c)) {
				on++;
			}
		}
		return Component.translatable(KEY + "targets", on, TunerSettings.CATEGORIES.length);
	}

	/** After a change: the preset's name follows, and controls of what is off are greyed. */
	private void refresh() {
		if (presetButton != null) {
			presetButton.setMessage(presetText());
		}
		grey();
	}

	/** The control is greyed while the tuning is off, or while {@code when} is false. */
	private <T extends AbstractWidget> T needs(T widget, BooleanSupplier when) {
		greying.add(() -> widget.active = settings().enabled && when.getAsBoolean());
		return widget;
	}

	/**
	 * Greyed, and the tooltip saying why, while this sound device cannot do it. After {@link #needs}, which it greys
	 * further.
	 */
	private <T extends AbstractWidget> T can(T widget, String key, BooleanSupplier works) {
		return can(widget, key, works, "unavailable");
	}

	private <T extends AbstractWidget> T can(T widget, String key, BooleanSupplier works, String why) {
		Tooltip usual = Tooltip.create(Component.translatable(KEY + key + ".tooltip"));
		Tooltip not = Tooltip.create(Component.translatable(KEY + why));
		greying.add(() -> {
			boolean ok = works.getAsBoolean();
			widget.active &= ok;
			widget.setTooltip(ok ? usual : not);
		});
		return widget;
	}

	private static boolean rig(Predicate<Rig> what) {
		Rig r = Tuner.rig();
		return r != null && what.test(r);
	}

	private void grey() {
		greying.forEach(Runnable::run);
	}

	private Button toggle(String key, BooleanSupplier get, Consumer<Boolean> set, int width, Function<Boolean, Component> text) {
		return tooltip(Button.builder(text.apply(get.getAsBoolean()), button -> {
			set.accept(!get.getAsBoolean());
			Tuner.changed();
			button.setMessage(text.apply(get.getAsBoolean()));
			refresh();
		}).width(width).build(), key);
	}

	private Slider gain(String key, DoubleSupplier get, DoubleConsumer set) {
		return slider(key, TunerSettings.GAIN_MIN_DB, TunerSettings.GAIN_MAX_DB, 0.5, get, set, v -> String.format(Locale.ROOT, "%+.1f", v));
	}

	private Slider hz(String key, double min, double max, double step, DoubleSupplier get, DoubleConsumer set) {
		return slider(key, min, max, step, get, set, v -> v >= 1000 ? String.format(Locale.ROOT, "%.1fk", v / 1000) : String.valueOf(Math.round(v)));
	}

	private Slider percent(String key, double min, double max, double step, DoubleSupplier get, DoubleConsumer set) {
		return slider(key, min, max, step, get, set, v -> String.valueOf(Math.round(v)));
	}

	private Slider slider(String key, double min, double max, double step, DoubleSupplier get, DoubleConsumer set, DoubleFunction<String> number) {
		DoubleConsumer live = v -> {
			set.accept(v);
			Tuner.changed();
			refresh();
		};
		return tooltip(new Slider(0, 0, column(), min, max, step, get, live, v -> Component.translatable(KEY + key, number.apply(v))), key);
	}

	static Component toggleText(String key, boolean on) {
		return Component.translatable(KEY + key, onOff(on));
	}

	private static Component onOff(boolean on) {
		return on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
	}

	static <T extends AbstractWidget> T tooltip(T widget, String key) {
		widget.setTooltip(Tooltip.create(Component.translatable(KEY + key + ".tooltip")));
		return widget;
	}

	/** Out of this mod's screens: the test sound ends. */
	private void leave() {
		TestSound.INSTANCE.stop(minecraft);
		GameCalls.setScreen(minecraft, lastScreen);
	}

	@Override
	public void onClose() {
		leave();
	}
}
