package pl.elevenclients.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;
import pl.elevenclients.config.ElevenConfig;
import pl.elevenclients.gui.Draw;

import java.util.List;

/**
 * HUD w stylu ciemnych, polprzezroczystych "pigulek": pojedyncze wiersze (left/right), pasek na srodku u gory (top)
 * oraz panele z naglowkiem i wierszami etykieta | wartosc (panelLeft/panelRight).
 */
public final class Hud {
    private static int yL = 6, yR = 6, yT = 6;
    private static final int H = 13, GAP = 3;
    private static final int FILL = 0x80000000, EDGE = 0x1FFFFFFF, TEXT = 0xFFF2F2F6, DIM = 0xFFBFC0C9;

    private Hud() {}

    public static void begin() { yL = 6; yR = 6; yT = 6; }

    private static int accent() { return 0xFF000000 | ElevenConfig.accent; }
    private static TextRenderer tr() { return MinecraftClient.getInstance().textRenderer; }
    private static int sw() { return MinecraftClient.getInstance().getWindow().getScaledWidth(); }

    private static void pill(DrawContext c, int x1, int y1, int x2, int y2, int fill) {
        Draw.glass(c, x1, y1, x2, y2, Math.min(4, (y2 - y1) / 2), fill, EDGE);
    }

    /** Opoznienie do serwera w ms albo -1, gdy nieznane. */
    public static int ping() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.getNetworkHandler() == null) return -1;
        var e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return e == null ? -1 : e.getLatency();
    }

    public static void left(DrawContext c, String text) {
        TextRenderer t = tr();
        int w = t.getWidth(text) + 10;
        pill(c, 6, yL, 6 + w, yL + H, FILL);
        c.drawText(t, text, 11, yL + 3, TEXT, false);
        yL += H + GAP;
    }

    public static void right(DrawContext c, String text) {
        TextRenderer t = tr();
        int w = t.getWidth(text) + 10;
        int x2 = sw() - 6;
        pill(c, x2 - w, yR, x2, yR + H, FILL);
        c.drawText(t, text, x2 - w + 5, yR + 3, TEXT, false);
        yR += H + GAP;
    }

    /** Pasek na srodku u gory: czesci rozdzielone cienka pionowa kreska (np. nazwa | 60fps | 20ms). */
    public static void top(DrawContext c, String... parts) {
        TextRenderer t = tr();
        int sep = 11, total = 12;
        for (String p : parts) total += t.getWidth(p);
        total += sep * Math.max(0, parts.length - 1);
        int x1 = sw() / 2 - total / 2;
        pill(c, x1, yT, x1 + total, yT + H, FILL);
        int x = x1 + 6;
        for (int i = 0; i < parts.length; i++) {
            c.drawText(t, parts[i], x, yT + 3, TEXT, false);
            x += t.getWidth(parts[i]);
            if (i + 1 < parts.length) {
                c.fill(x + 5, yT + 3, x + 6, yT + H - 3, 0x55FFFFFF);
                x += sep;
            }
        }
        yT += H + GAP;
    }

    public static void panelLeft(DrawContext c, String title, List<String[]> rows) { panel(c, true, title, rows); }

    public static void panelRight(DrawContext c, String title, List<String[]> rows) { panel(c, false, title, rows); }

    /** Panel: naglowek z ikona po prawej i wiersze {etykieta, wartosc}; wartosc wyrownana do prawej. */
    private static void panel(DrawContext c, boolean left, String title, List<String[]> rows) {
        if (rows.isEmpty()) return;
        TextRenderer t = tr();
        int w = t.getWidth(title) + 28;
        for (String[] r : rows) w = Math.max(w, 18 + t.getWidth(r[0]) + (r[1].isEmpty() ? 0 : 14 + t.getWidth(r[1])) + 6);
        w = Math.max(w, 86);
        int x1 = left ? 6 : sw() - 6 - w;
        int y = left ? yL : yR;
        // naglowek
        pill(c, x1, y, x1 + w, y + 14, 0x99000000);
        c.drawText(t, title, x1 + 6, y + 3, TEXT, false);
        Draw.glass(c, x1 + w - 14, y + 3, x1 + w - 5, y + 11, 3, 0x33FFFFFF, 0x55FFFFFF);
        c.fill(x1 + w - 11, y + 6, x1 + w - 8, y + 8, TEXT);
        y += 14 + 2;
        // wiersze
        for (String[] r : rows) {
            pill(c, x1, y, x1 + w, y + H, FILL);
            c.fill(x1 + 5, y + 5, x1 + 8, y + 8, accent());
            c.fill(x1 + 11, y + 3, x1 + 12, y + H - 3, 0x44FFFFFF);
            c.drawText(t, r[0], x1 + 16, y + 3, TEXT, false);
            if (!r[1].isEmpty()) c.drawText(t, r[1], x1 + w - 5 - t.getWidth(r[1]), y + 3, DIM, false);
            y += H + 2;
        }
        y += GAP;
        if (left) yL = y; else yR = y;
    }
}
