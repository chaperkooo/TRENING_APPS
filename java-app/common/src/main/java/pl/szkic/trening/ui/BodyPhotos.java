package pl.szkic.trening.ui;

import com.codename1.capture.Capture;
import com.codename1.io.FileSystemStorage;
import com.codename1.io.Log;
import com.codename1.io.Util;
import com.codename1.ui.Display;
import com.codename1.ui.Image;
import java.io.InputStream;
import java.io.OutputStream;

/** Zdjecia sylwetki (przod i bok) zapisane w pamieci aplikacji. */
final class BodyPhotos {
    static final String FRONT = "body_front.jpg", SIDE = "body_side.jpg";

    private BodyPhotos() {
    }

    static String path(String name) {
        FileSystemStorage fs = FileSystemStorage.getInstance();
        String home = fs.getAppHomePath();
        return home.endsWith("/") ? home + name : home + "/" + name;
    }

    static boolean exists(String name) {
        return FileSystemStorage.getInstance().exists(path(name));
    }

    /** Miniatura zdjecia o podanej czesci szerokosci ekranu; null, gdy zdjecia nie ma. */
    static Image load(String name, float widthFraction) {
        if (!exists(name)) {
            return null;
        }
        InputStream in = null;
        try {
            in = FileSystemStorage.getInstance().openInputStream(path(name));
            int width = Math.max(1, (int) (Display.getInstance().getDisplayWidth() * widthFraction));
            return Image.createImage(in).scaledWidth(width);
        } catch (Exception e) {
            Log.e(e);
            return null;
        } finally {
            Util.cleanup(in);
        }
    }

    /** Otwiera aparat; po zrobieniu zdjecia kopiuje je pod staly plik i wywoluje done. */
    static void capture(final String name, final Runnable done) {
        Capture.capturePhoto(e -> {
            if (e == null || e.getSource() == null) {
                return;
            }
            String source = (String) e.getSource();
            FileSystemStorage fs = FileSystemStorage.getInstance();
            InputStream in = null;
            OutputStream out = null;
            try {
                in = fs.openInputStream(source);
                out = fs.openOutputStream(path(name));
                Util.copy(in, out);
            } catch (Exception ex) {
                Log.e(ex);
                return;
            } finally {
                Util.cleanup(in);
                Util.cleanup(out);
            }
            done.run();
        });
    }
}
