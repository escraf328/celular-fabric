package com.example.celular.client;

import net.minecraft.client.gui.GuiGraphics;

/** Dibujo de formas redondeadas con rectángulos (sin imágenes). Colores en formato ARGB. */
public final class UiUtil {

    private UiUtil() {
    }

    private static int inset(int r, int i, int h) {
        double yc = i + 0.5D;
        double dy;
        if (i < r) {
            dy = r - yc;
        } else if (i >= h - r) {
            dy = yc - (h - r);
        } else {
            return 0;
        }
        double v = r * r - dy * dy;
        if (v < 0) v = 0;
        return (int) Math.ceil(r - Math.sqrt(v));
    }

    public static void roundRect(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int i = 0; i < h; i++) {
            int in = inset(r, i, h);
            g.fill(x + in, y + i, x + w - in, y + i + 1, color);
        }
    }

    public static void roundGradient(GuiGraphics g, int x, int y, int w, int h, int r, int top, int bottom) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int i = 0; i < h; i++) {
            int in = inset(r, i, h);
            float t = h <= 1 ? 0F : i / (float) (h - 1);
            g.fill(x + in, y + i, x + w - in, y + i + 1, lerp(top, bottom, t));
        }
    }

    public static void circle(GuiGraphics g, int cx, int cy, int rad, int color) {
        for (int dy = -rad; dy <= rad; dy++) {
            int dx = (int) Math.round(Math.sqrt(Math.max(0, rad * rad - dy * dy + rad * 0.5D)));
            g.fill(cx - dx, cy + dy, cx + dx + 1, cy + dy + 1, color);
        }
    }

    public static int lerp(int a, int b, float t) {
        int aa = (a >>> 24) & 255, ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int ba = (b >>> 24) & 255, br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        int oa = (int) (aa + (ba - aa) * t);
        int or = (int) (ar + (br - ar) * t);
        int og = (int) (ag + (bg - ag) * t);
        int ob = (int) (ab + (bb - ab) * t);
        return (oa << 24) | (or << 16) | (og << 8) | ob;
    }
}
