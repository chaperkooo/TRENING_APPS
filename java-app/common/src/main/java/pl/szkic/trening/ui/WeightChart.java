package pl.szkic.trening.ui;

import com.codename1.ui.Component;
import com.codename1.ui.Display;
import com.codename1.ui.Font;
import com.codename1.ui.Graphics;
import com.codename1.ui.geom.Dimension;
import java.util.List;
import pl.szkic.trening.core.Forecast;
import pl.szkic.trening.core.WeightLog;

/** Wykres wagi: linia z punktami, najwyzsza i najnizsza wartosc z boku, daty pod spodem. */
class WeightChart extends Component {
    private static final int LINE = 0x5C82FF, GRID = 0x2A3270, TEXT = 0x8FA6FF, BG = 0x161D4F;
    private final WeightLog log;

    WeightChart(WeightLog log) {
        this.log = log;
        setUIID("StatCard");
    }

    @Override
    protected Dimension calcPreferredSize() {
        Display d = Display.getInstance();
        return new Dimension(d.getDisplayWidth(), d.convertToPixels(42));
    }

    @Override
    public void paint(Graphics g) {
        Display d = Display.getInstance();
        int x0 = getX(), y0 = getY(), w = getWidth(), h = getHeight();
        g.setAntiAliased(true);
        g.setColor(BG);
        g.fillRoundRect(x0, y0, w, h, d.convertToPixels(4), d.convertToPixels(4));
        Font font = Font.createSystemFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL);
        g.setFont(font);
        int pad = d.convertToPixels(3);
        int labelW = font.stringWidth("000,0");
        int left = x0 + pad + labelW + pad / 2, right = x0 + w - pad;
        int top = y0 + pad, bottom = y0 + h - pad - font.getHeight();
        List<WeightLog.Entry> list = log.entries();
        if (list.isEmpty()) {
            g.setColor(TEXT);
            String msg = "Dodaj pierwszy pomiar wagi";
            g.drawString(msg, x0 + (w - font.stringWidth(msg)) / 2, y0 + (h - font.getHeight()) / 2);
            return;
        }
        double lo = log.min(), hi = log.max();
        if (hi - lo < 1) {
            lo -= 0.5;
            hi += 0.5;
        }
        g.setColor(GRID);
        for (int i = 0; i <= 2; i++) {
            int y = top + (bottom - top) * i / 2;
            g.drawLine(left, y, right, y);
        }
        g.setColor(TEXT);
        g.drawString(Forecast.one(hi), x0 + pad, top - font.getHeight() / 2);
        g.drawString(Forecast.one(lo), x0 + pad, bottom - font.getHeight() / 2);
        int n = list.size();
        int r = Math.max(3, d.convertToPixels(1));
        int px = 0, py = 0;
        for (int i = 0; i < n; i++) {
            WeightLog.Entry e = list.get(i);
            int x = n == 1 ? (left + right) / 2 : left + (right - left) * i / (n - 1);
            int y = bottom - (int) Math.round((e.kg - lo) / (hi - lo) * (bottom - top));
            g.setColor(LINE);
            if (i > 0) {
                g.drawLine(px, py, x, y);
                g.drawLine(px, py + 1, x, y + 1);
            }
            g.fillArc(x - r, y - r, 2 * r, 2 * r, 0, 360);
            px = x;
            py = y;
        }
        g.setColor(TEXT);
        String first = WeightLog.shortDate(list.get(0).date);
        g.drawString(first, left, bottom + pad / 3);
        if (n > 1) {
            String last = WeightLog.shortDate(list.get(n - 1).date);
            g.drawString(last, right - font.stringWidth(last), bottom + pad / 3);
        }
    }
}
