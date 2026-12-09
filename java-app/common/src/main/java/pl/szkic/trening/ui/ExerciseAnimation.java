package pl.szkic.trening.ui;

import com.codename1.io.Log;
import com.codename1.ui.Component;
import com.codename1.ui.Display;
import com.codename1.ui.Form;
import com.codename1.ui.Graphics;
import com.codename1.ui.Image;
import com.codename1.ui.geom.Dimension;
import java.io.IOException;
import pl.szkic.trening.core.Exercise;

/** Odtwarza klatki a_<id>_<n>.jpg w petli, a obok pokazuje mape miesni m_<id>.jpg. */
class ExerciseAnimation extends Component {
    private static String cachedId;
    private static Image[] cachedFrames;

    private final Image[] frames;
    private final int[] order;
    private final int frameMillis;
    private final float widthFraction;
    private final Image map;
    private final long start = System.currentTimeMillis();
    private int shown = 0;

    ExerciseAnimation(Exercise ex, float widthFraction) {
        this(ex, widthFraction, true);
    }

    /** withMap=false: sama animacja na cala szerokosc (mape pokazuje ekran obok). */
    ExerciseAnimation(Exercise ex, float widthFraction, boolean withMap) {
        this.frames = load(ex);
        this.order = ex.sequence();
        this.frameMillis = ex.frameMillis;
        this.widthFraction = widthFraction;
        this.map = withMap ? loadMap(ex) : null;
        setUIID("Picture");
        setFocusable(false);
    }

    private static Image[] load(Exercise ex) {
        if (ex.id.equals(cachedId)) {
            return cachedFrames;
        }
        Image[] out = new Image[ex.frames];
        for (int i = 0; i < out.length; i++) {
            try {
                out[i] = Image.createImage("/a_" + ex.id + "_" + i + ".jpg");
            } catch (IOException e) {
                Log.e(e);
            }
        }
        cachedId = ex.id;
        cachedFrames = out;
        return out;
    }

    private static Image loadMap(Exercise ex) {
        try {
            return Image.createImage("/m_" + ex.id + ".jpg");
        } catch (IOException e) {
            Log.e(e);
            return null;
        }
    }

    /** Szerokosc mapy miesni wzgledem wysokosci. */
    private float mapAspect() {
        return map == null ? 0f : map.getWidth() / (float) map.getHeight();
    }

    @Override
    protected Dimension calcPreferredSize() {
        int w = (int) (Display.getInstance().getDisplayWidth() * widthFraction);
        return new Dimension(w, (int) (w / (4f / 3f + mapAspect())));
    }

    @Override
    public void paint(Graphics g) {
        Image img = frames[order[shown]];
        if (img == null) {
            return;
        }
        int h = (int) (getWidth() / (4f / 3f + mapAspect()));
        if (h > getHeight()) {
            h = getHeight();
        }
        int animW = h * 4 / 3;
        int mapW = (int) (h * mapAspect());
        int x = getX() + (getWidth() - animW - mapW) / 2;
        int y = getY() + (getHeight() - h) / 2;
        g.drawImage(img, x, y, animW, h);
        if (map != null) {
            g.drawImage(map, x + animW, y, mapW, h);
        }
    }

    @Override
    protected void initComponent() {
        Form f = getComponentForm();
        if (f != null) {
            f.registerAnimated(this);
        }
    }

    @Override
    protected void deinitialize() {
        Form f = getComponentForm();
        if (f != null) {
            f.deregisterAnimated(this);
        }
    }

    @Override
    public boolean animate() {
        boolean parent = super.animate();
        int next = (int) (((System.currentTimeMillis() - start) / frameMillis) % order.length);
        boolean changed = next != shown && order[next] != order[shown];
        shown = next;
        return changed || parent;
    }
}
