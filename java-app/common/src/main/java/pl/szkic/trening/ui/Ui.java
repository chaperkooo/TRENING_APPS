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

/** Male klocki interfejsu. Wyglad kazdego UIID jest w theme.css. */
final class Ui {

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

    static SpanLabel text(String text) {
        SpanLabel l = new SpanLabel(text);
        l.setTextUIID("Body");
        return l;
    }

    static Button button(String text, String uiid, ActionListener action) {
        Button b = new Button(text);
        b.setUIID(uiid);
        b.addActionListener(action);
        return b;
    }

    static MultiButton option(String title, String subtitle, boolean selected, ActionListener action) {
        MultiButton b = new MultiButton(title);
        b.setUIID(selected ? "OptionOn" : "Option");
        b.setTextLine2(subtitle);
        b.addActionListener(action);
        return b;
    }

    /** Obraz przeskalowany do czesci szerokosci ekranu; pusta etykieta, gdy brak pliku. */
    static Component picture(String name, float widthFraction) {
        Label l = new Label();
        l.setUIID("Picture");
        try {
            Image img = Image.createImage("/" + name + ".png");
            int width = (int) (Display.getInstance().getDisplayWidth() * widthFraction);
            l.setIcon(img.scaledWidth(Math.max(1, width)));
        } catch (IOException e) {
            Log.e(e);
        }
        return l;
    }

    private Ui() {
    }
}
