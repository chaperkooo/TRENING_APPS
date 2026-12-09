package pl.szkic.trening.ui;

import com.codename1.components.MultiButton;
import com.codename1.components.SpanLabel;
import com.codename1.io.Log;
import com.codename1.ui.Button;
import com.codename1.ui.Component;
import com.codename1.ui.Container;
import com.codename1.ui.Display;
import com.codename1.ui.Form;
import com.codename1.ui.Image;
import com.codename1.ui.Label;
import com.codename1.ui.Toolbar;
import com.codename1.ui.events.ActionListener;
import com.codename1.ui.layouts.BorderLayout;
import com.codename1.ui.layouts.BoxLayout;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Male klocki interfejsu. Wyglad kazdego UIID jest w theme.css. */
final class Ui {
    private static final Map<String, Image> SCALED = new HashMap<String, Image>();

    static Form form(String title) {
        Toolbar.setGlobalToolbar(true);
        Form f = new Form(title, new BorderLayout());
        f.setUIID("SzkicForm");
        return f;
    }

    static Container column() {
        Container c = new Container(BoxLayout.y());
        c.setScrollableY(true);
        c.setUIID("Page");
        return c;
    }

    static Label heading(String text) {
        Label l = new Label(text);
        l.setUIID("Heading");
        return l;
    }

    static SpanLabel title(String text) {
        SpanLabel l = new SpanLabel(text);
        l.setTextUIID("Heading");
        return l;
    }

    static SpanLabel text(String text) {
        SpanLabel l = new SpanLabel(text);
        l.setTextUIID("Body");
        return l;
    }

    static Button button(String text, String uiid, ActionListener action) {
        Button b = new Button(text);
        b.setUIID(uiid);
        if (action != null) {
            b.addActionListener(action);
        }
        return b;
    }

    static MultiButton option(String title, String subtitle, boolean selected, ActionListener action) {
        MultiButton b = new MultiButton(title);
        b.setUIID(selected ? "OptionOn" : "Option");
        b.setTextLine2(subtitle);
        if (action != null) {
            b.addActionListener(action);
        }
        return b;
    }

    /** Wiersz listy z miniatura cwiczenia. */
    static MultiButton row(String exerciseId, String title, String subtitle, ActionListener action) {
        MultiButton b = option(title, subtitle, false, action);
        b.setIcon(image("t_" + exerciseId, 0.24f));
        return b;
    }

    /** Obraz przeskalowany do czesci szerokosci ekranu (z pamiecia podreczna); null, gdy brak pliku. */
    static Image image(String name, float widthFraction) {
        int width = Math.max(1, (int) (Display.getInstance().getDisplayWidth() * widthFraction));
        String key = name + "@" + width;
        Image cached = SCALED.get(key);
        if (cached == null) {
            try {
                String type = name.startsWith("model_") ? ".png" : ".jpg";
                cached = Image.createImage("/" + name + type).scaledWidth(width);
                // Mapy miesni sa duze, wiec nie trzymamy ich w pamieci.
                if (!name.startsWith("m_")) {
                    SCALED.put(key, cached);
                }
            } catch (IOException e) {
                Log.e(e);
            }
        }
        return cached;
    }

    static Component picture(String name, float widthFraction) {
        Label l = new Label();
        l.setUIID("Picture");
        Image img = image(name, widthFraction);
        if (img != null) {
            l.setIcon(img);
        }
        return l;
    }

    /** Karta z duza liczba, np. "WYNIK SILY 74". */
    static Container stat(String label, String value, String note, boolean blue) {
        // Krotkie liczby duzo, dluzsze slowa mniejsza czcionka, zeby sie miescily.
        String style = value.length() <= 4 ? (blue ? "StatValueBlue" : "StatValue") : (blue ? "StatTextBlue" : "StatText");
        Container c = BoxLayout.encloseY(new Label(label, "StatLabel"), new Label(value, style));
        if (note != null) {
            c.add(new Label(note, "StatNote"));
        }
        c.setUIID("StatCard");
        return c;
    }

    /** Pasek poziomu z pieciu kresek. */
    static Container level(int on) {
        Container c = new Container(new com.codename1.ui.layouts.GridLayout(1, 5));
        for (int i = 0; i < 5; i++) {
            Label l = new Label(" ");
            l.setUIID(i < on ? "LevelOn" : "LevelOff");
            c.add(l);
        }
        return c;
    }

    /** Pasek postepu (np. wyzwanie 28 dni). */
    static Container progress(int done, int total) {
        Container c = new Container(new com.codename1.ui.layouts.GridLayout(1, 20));
        int on = total <= 0 ? 0 : Math.min(20, done * 20 / total);
        for (int i = 0; i < 20; i++) {
            Label l = new Label(" ");
            l.setUIID(i < on ? "LevelOn" : "LevelOff");
            c.add(l);
        }
        return c;
    }

    private Ui() {
    }
}
