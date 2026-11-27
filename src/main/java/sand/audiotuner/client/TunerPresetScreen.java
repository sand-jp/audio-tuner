package sand.audiotuner.client;

import static sand.audiotuner.client.TunerScreen.KEY;
import static sand.audiotuner.client.TunerScreen.tooltip;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import sand.audiotuner.Tuner;
import sand.audiotuner.tune.Presets;
import sand.audiotuner.tune.TunerSettings;
import sand.audiotuner.GameCalls;

/**
 * The presets: a press puts one on at once. The current settings can be added under a name or saved over the chosen
 * preset; a preset can be deleted.
 */
public class TunerPresetScreen extends TunerBaseScreen {
	private final TunerScreen main;
	private final List<Button> buttons = new ArrayList<>();
	private final List<Presets.Preset> shown = new ArrayList<>();
	private Presets.Preset selected;
	private Button delete;
	private Button overwrite;
	/** The name being typed, kept when the window is resized. */
	private String typed = "";

	public TunerPresetScreen(TunerScreen main) {
		this(main, Presets.base(Tuner.presets(), Tuner.settings()));
	}

	private TunerPresetScreen(TunerScreen main, Presets.Preset selected) {
		super(main, Component.translatable(KEY + "presets.title"));
		this.main = main;
		this.selected = selected;
	}

	static Component name(Presets.Preset p) {
		return p.id != null ? Component.translatable(KEY + "preset." + p.id) : Component.literal(p.name);
	}

	private void reopen() {
		GameCalls.setScreen(minecraft, new TunerPresetScreen(main, selected));
	}

	@Override
	protected void addRows() {
		buttons.clear();
		shown.clear();
		List<AbstractWidget> row = new ArrayList<>();
		for (Presets.Preset p : Tuner.presets()) {
			Button b = Button.builder(label(p), button -> {
				TunerSettings s = Tuner.settings();
				s.setSound(p.sound);
				s.preset = Presets.key(p);
				Tuner.changed();
				selected = p;
				refresh();
			}).width(column()).build();
			buttons.add(b);
			shown.add(p);
			row.add(b);
			if (row.size() == 2) {
				list.pair(row.get(0), row.get(1));
				row = new ArrayList<>();
			}
		}
		if (!row.isEmpty()) {
			list.pair(row.get(0), null);
		}

		list.section(Component.translatable(KEY + "presets.edit"), null);
		EditBox name = new EditBox(font, column(), 20, Component.translatable(KEY + "presets.name"));
		name.setMaxLength(32);
		name.setHint(Component.translatable(KEY + "presets.name"));
		Button add = tooltip(Button.builder(Component.translatable(KEY + "presets.add"), b -> {
			add(name.getValue().strip());
			reopen();
		}).width(column()).build(), "presets.add");
		name.setValue(typed);
		add.active = !typed.isBlank();
		name.setResponder(text -> {
			typed = text;
			add.active = !text.isBlank();
		});
		list.pair(name, add);

		overwrite = tooltip(Button.builder(Component.translatable(KEY + "presets.overwrite"), b -> {
			selected.sound = sound();
			Tuner.settings().preset = Presets.key(selected);
			Tuner.savePresets();
			refresh();
		}).width(column()).build(), "presets.overwrite");
		delete = tooltip(Button.builder(Component.translatable(KEY + "presets.delete"), b -> {
			Tuner.presets().remove(selected);
			Tuner.savePresets();
			selected = null;
			reopen();
		}).width(column()).build(), "presets.delete");
		list.pair(overwrite, delete);
		Button reset = tooltip(Button.builder(Component.translatable(KEY + "presets.reset"), b -> GameCalls.setScreen(minecraft, new ConfirmScreen(yes -> {
			if (yes) {
				Tuner.resetPresets();
				selected = Presets.base(Tuner.presets(), Tuner.settings());
			}
			reopen();
		}, Component.translatable(KEY + "presets.reset.title"), Component.translatable(KEY + "presets.reset.message")))).width(column() * 2 + TunerList.GAP).build(), "presets.reset");
		list.full(reset);
		refresh();
	}

	/** Under the name of a preset of the player's own it is replaced; else it is added at the end. */
	private void add(String newName) {
		if (newName.isEmpty()) {
			return;
		}
		TunerSettings sound = sound();
		for (Presets.Preset p : Tuner.presets()) {
			if (p.id == null && newName.equals(p.name)) {
				p.sound = sound;
				selected = p;
				Tuner.settings().preset = Presets.key(p);
				Tuner.savePresets();
				return;
			}
		}
		selected = new Presets.Preset(null, newName, sound);
		Tuner.presets().add(selected);
		Tuner.settings().preset = Presets.key(selected);
		Tuner.savePresets();
	}

	/** The current sound settings, as a preset holds them. */
	private static TunerSettings sound() {
		TunerSettings sound = new TunerSettings();
		sound.setSound(Tuner.settings());
		return sound;
	}

	private Component label(Presets.Preset p) {
		if (p != selected) {
			return name(p);
		}
		Component text = Component.literal("▶ ").append(name(p));
		return Presets.changed(p, Tuner.settings()) ? text.copy().append("*") : text;
	}

	private void refresh() {
		for (int i = 0; i < buttons.size(); i++) {
			buttons.get(i).setMessage(label(shown.get(i)));
		}
		if (delete != null) {
			delete.active = selected != null;
			overwrite.active = selected != null && Presets.changed(selected, Tuner.settings());
		}
	}

	@Override
	public void onClose() {
		main.reopen();
	}

	@Override
	protected void addFooter() {
		layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, b -> onClose()).width(200).build());
	}
}
