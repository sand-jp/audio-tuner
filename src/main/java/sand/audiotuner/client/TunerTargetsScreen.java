package sand.audiotuner.client;

import static sand.audiotuner.client.TunerScreen.KEY;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import sand.audiotuner.Tuner;
import sand.audiotuner.tune.TunerSettings;

/** Which of the game's sound categories are tuned. Changes count with the main screen's Cancel and Done. */
public class TunerTargetsScreen extends TunerBaseScreen {
	private final TunerScreen main;

	public TunerTargetsScreen(TunerScreen main) {
		super(main, Component.translatable(KEY + "targets.title"));
		this.main = main;
	}

	@Override
	protected void addRows() {
		TunerSettings s = Tuner.settings();
		List<AbstractWidget> row = new ArrayList<>();
		for (String c : TunerSettings.CATEGORIES) {
			row.add(Button.builder(text(c), b -> {
				if (s.categories == null) {
					s.categories = new LinkedHashMap<>();
				}
				s.categories.put(c, !s.tunes(c));
				Tuner.changed();
				b.setMessage(text(c));
			}).width(column()).build());
			if (row.size() == 2) {
				list.pair(row.get(0), row.get(1));
				row = new ArrayList<>();
			}
		}
		if (!row.isEmpty()) {
			list.pair(row.get(0), null);
		}
	}

	private static Component text(String category) {
		return Component.translatable(KEY + "category", Component.translatable("soundCategory." + category),
			Tuner.settings().tunes(category) ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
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
