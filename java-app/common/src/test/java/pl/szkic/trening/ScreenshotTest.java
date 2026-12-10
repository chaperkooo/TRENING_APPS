package pl.szkic.trening;

import com.codename1.components.MultiButton;
import com.codename1.testing.junit.CodenameOneTest;
import com.codename1.ui.Button;
import com.codename1.ui.Component;
import com.codename1.ui.Container;
import com.codename1.ui.Display;
import com.codename1.ui.Form;
import com.codename1.ui.Image;
import com.codename1.ui.Tabs;
import com.codename1.ui.plaf.UIManager;
import com.codename1.ui.util.ImageIO;
import com.codename1.ui.util.Resources;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import org.junit.jupiter.api.Test;
import pl.szkic.trening.ui.Screens;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Przechodzi przez aplikacje w symulatorze i zapisuje zrzuty ekranow do target/screens.
 * Gestosc ekranu jak w telefonie z Androidem (ok. 16 pikseli na milimetr).
 * Uruchamiane w GitHub Actions (xvfb), zrzuty trafiaja na galaz "screens".
 */
@CodenameOneTest
class ScreenshotTest {
    static {
        // Okolo polowy gestosci telefonu: ekran 540 x 1170 to ok. 67 x 146 mm, jak typowy telefon.
        System.setProperty("cn1.javase.pixelMilliRatio", "8");
        com.codename1.impl.javase.JavaSEPort.setDefaultPixelMilliRatio(8.0);
    }

    private static final File OUT = new File("target/screens");
    private int counter = 0;
    private final Screens app = new Screens();

    @Test
    void walkThroughApp() throws Exception {
        OUT.mkdirs();
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            for (java.awt.Frame f : java.awt.Frame.getFrames()) {
                f.setExtendedState(java.awt.Frame.NORMAL);
                f.setSize(540, 1170);
                f.validate();
            }
        });
        Thread.sleep(1500);
        edt(() -> {
            try {
                Resources nat = Resources.open("/AndroidMaterialTheme.res");
                UIManager.getInstance().setThemeProps(nat.getTheme(nat.getThemeResourceNames()[0]));
            } catch (Exception e) {
                System.out.println("Brak motywu Android: " + e);
            }
            try {
                Resources r = Resources.openLayered("/theme");
                UIManager.getInstance().addThemeProps(r.getTheme(r.getThemeResourceNames()[0]));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            app.welcome();
        });
        snap("welcome");
        tap("Zaczynamy");
        for (int i = 1; i <= 9; i++) {
            snap("ankieta_" + i);
            if (i == 2) {
                tap("Mężczyzna");
            }
            tap(i == 9 ? "Ułóż mój plan" : "Dalej");
        }
        snap("podsumowanie");
        scrollDown();
        snap("podsumowanie_dol");
        tap("Przejdź do planu");
        snap("dzis");
        scrollDown();
        snap("dzis_dol");
        String[] tabNames = {"dzis", "plan", "treningi", "cwiczenia", "postepy"};
        for (int t = 1; t < 5; t++) {
            final int index = t;
            edt(() -> tabs(Display.getInstance().getCurrent()).setSelectedIndex(index));
            snap("zakladka_" + tabNames[t]);
        }
        edt(() -> tabs(Display.getInstance().getCurrent()).setSelectedIndex(3));
        tap("Pompki");
        snap("cwiczenie_pompki");
        scrollDown();
        snap("cwiczenie_pompki_dol");
        edt(() -> app.main(0));
        tap("Start · ok.");
        snap("lista_treningu");
        tap("Start treningu");
        snap("trening_przygotowanie");
        tapAny("Pomiń przerwę");
        snap("trening_cwiczenie");
        tapAny("Seria zrobiona");
        snap("trening_przerwa");
        for (int i = 0; i < 40 && Display.getInstance().getCurrent().getTitle().startsWith("Ćwiczenie"); i++) {
            tapAny("Pomiń ćwiczenie");
        }
        snap("koniec");
        scrollDown();
        tapAny("W sam raz");
        snap("koniec_ocena");
        edt(() -> {
            app.addWeight("71,2");
            app.main(4);
        });
        snap("postepy_waga");
        for (int i = 1; i <= 4; i++) {
            scrollTo(i / 4f);
            snap("postepy_" + i);
        }
    }

    // ------------------------------------------------------------------ pomocnicze

    private void snap(String name) throws Exception {
        Thread.sleep(900);
        final Image[] img = new Image[1];
        edt(() -> {
            Form f = Display.getInstance().getCurrent();
            Image i = Image.createImage(f.getWidth(), f.getHeight(), 0xff000000);
            f.paintComponent(i.getGraphics(), true);
            img[0] = i;
        });
        counter++;
        String file = (counter < 10 ? "0" : "") + counter + "_" + name + ".png";
        try (OutputStream out = new FileOutputStream(new File(OUT, file))) {
            ImageIO.getImageIO().save(img[0], out, ImageIO.FORMAT_PNG, 1);
        }
        System.out.println("ZRZUT " + file);
    }

    /** Przewija do czesci wysokosci strony (0 = gora, 1 = dol). */
    private void scrollTo(final float fraction) throws Exception {
        edt(() -> {
            Container c = scrollable(Display.getInstance().getCurrent().getContentPane());
            if (c != null) {
                int y = (int) ((c.getScrollDimension().getHeight() - c.getHeight()) * fraction);
                c.scrollRectToVisible(0, Math.max(0, y), 10, c.getHeight(), c);
            }
        });
    }

    private void scrollDown() throws Exception {
        edt(() -> {
            Container c = scrollable(Display.getInstance().getCurrent().getContentPane());
            if (c != null) {
                c.scrollRectToVisible(0, c.getScrollDimension().getHeight() - 10, 10, 10, c);
            }
        });
    }

    private static Container scrollable(Component c) {
        if (c instanceof Tabs) {
            Tabs t = (Tabs) c;
            return scrollable(t.getTabComponentAt(t.getSelectedIndex()));
        }
        if (c instanceof Container) {
            Container k = (Container) c;
            if (k.isScrollableY()) {
                return k;
            }
            for (Component x : k) {
                Container s = scrollable(x);
                if (s != null) {
                    return s;
                }
            }
        }
        return null;
    }

    private void tap(String text) throws Exception {
        Button b = findOnEdt(text);
        assertNotNull(b, "brak przycisku '" + text + "' na ekranie " + Display.getInstance().getCurrent().getTitle());
        press(b);
    }

    private void tapAny(String text) throws Exception {
        Button b = findOnEdt(text);
        if (b != null) {
            press(b);
        }
    }

    private void press(final Button b) throws Exception {
        edt(() -> {
            b.pressed();
            b.released();
        });
        Thread.sleep(400);
    }

    private Button findOnEdt(final String text) throws Exception {
        final Button[] out = new Button[1];
        edt(() -> out[0] = find(Display.getInstance().getCurrent(), text));
        return out[0];
    }

    private static Button find(Component c, String text) {
        if (c instanceof Button && ((Button) c).getText() != null && ((Button) c).getText().contains(text)) {
            return (Button) c;
        }
        if (c instanceof MultiButton && ((MultiButton) c).getTextLine1().contains(text)) {
            return (Button) ((MultiButton) c).getLeadComponent();
        }
        if (c instanceof Tabs) {
            Tabs t = (Tabs) c;
            return find(t.getTabComponentAt(t.getSelectedIndex()), text);
        }
        if (c instanceof Container) {
            for (Component x : (Container) c) {
                Button b = find(x, text);
                if (b != null) {
                    return b;
                }
            }
        }
        return null;
    }

    private static Tabs tabs(Component c) {
        if (c instanceof Tabs) {
            return (Tabs) c;
        }
        if (c instanceof Container) {
            for (Component x : (Container) c) {
                Tabs t = tabs(x);
                if (t != null) {
                    return t;
                }
            }
        }
        return null;
    }

    private static void edt(final Runnable r) throws Exception {
        final Throwable[] err = new Throwable[1];
        Display.getInstance().callSeriallyAndWait(() -> {
            try {
                r.run();
            } catch (Throwable t) {
                err[0] = t;
            }
        });
        if (err[0] != null) {
            throw new AssertionError(err[0].toString(), err[0]);
        }
    }
}
