package pl.szkic.trening;

import com.codename1.system.Lifecycle;
import pl.szkic.trening.ui.Screens;

/** Punkt startowy aplikacji (Android i iOS). */
public class SzkicApp extends Lifecycle {
    @Override
    public void runApp() {
        Screens screens = new Screens();
        if (screens.load()) {
            screens.main(0);
        } else {
            screens.welcome();
        }
    }
}
