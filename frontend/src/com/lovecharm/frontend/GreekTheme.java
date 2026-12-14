package com.lovecharm.frontend;

import java.awt.*;
import java.awt.geom.*;

/** Paleta, tipografía pixel art y utilidades de dibujo compartidas por todas las pantallas. */
public final class GreekTheme {
    private GreekTheme() {}

    public static final Color BARS    = new Color(0x4A3020);   // franjas del letterbox
    public static final Color GOLD    = new Color(0xC9A227);
    public static final Color GOLD_DK = new Color(0x8A6D12);
    public static final Color LOVE    = new Color(0xC2185B);
    public static final Color INK     = new Color(0x3B2412);

    /** Fuente pixel art (Press Start 2P, con respaldo monoespaciado). */
    public static Font font(float size) { return AssetLoader.font(size); }

    /** Escalado nítido (vecino más cercano) para pixel art y texto suave. */
    public static void pixelArt(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    /** Fuente del tamaño máximo (hasta size) con la que el texto cabe en maxWidth. */
    public static Font fit(Graphics2D g, String text, float size, int maxWidth) {
        float s = size;
        Font f = font(s);
        while (s > 5f && g.getFontMetrics(f).stringWidth(text) > maxWidth) {
            s -= 0.5f;
            f = font(s);
        }
        return f;
    }

    /** Dibuja texto ajustado a maxWidth, alineado a la izquierda en (x, baseline). */
    public static void text(Graphics2D g, String s, int x, int baseline, float size, int maxWidth, Color c) {
        g.setFont(fit(g, s, size, maxWidth));
        g.setColor(c);
        g.drawString(s, x, baseline);
    }

    /** Dibuja texto ajustado a maxWidth y centrado horizontalmente en cx. */
    public static void textCentered(Graphics2D g, String s, int cx, int baseline, float size, int maxWidth, Color c) {
        g.setFont(fit(g, s, size, maxWidth));
        g.setColor(c);
        g.drawString(s, cx - g.getFontMetrics().stringWidth(s) / 2, baseline);
    }

    public static Shape heart(double cx, double cy, double s) {
        Path2D p = new Path2D.Double();
        p.moveTo(cx, cy + s);
        p.curveTo(cx - 1.3 * s, cy + 0.1 * s, cx - 0.7 * s, cy - 0.8 * s, cx, cy - 0.3 * s);
        p.curveTo(cx + 0.7 * s, cy - 0.8 * s, cx + 1.3 * s, cy + 0.1 * s, cx, cy + s);
        p.closePath();
        return p;
    }

    /** Flecha de Cupido de (x1,y1) a (x2,y2) con punta y plumas. */
    public static void arrow(Graphics2D g, double x1, double y1, double x2, double y2, Color c, float width) {
        g.setColor(c);
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(x1, y1, x2, y2));
        double ang = Math.atan2(y2 - y1, x2 - x1), hs = 11 + width;
        Path2D head = new Path2D.Double();
        head.moveTo(x2 + Math.cos(ang) * 4, y2 + Math.sin(ang) * 4);
        head.lineTo(x2 - Math.cos(ang - 0.45) * hs, y2 - Math.sin(ang - 0.45) * hs);
        head.lineTo(x2 - Math.cos(ang + 0.45) * hs, y2 - Math.sin(ang + 0.45) * hs);
        head.closePath();
        g.fill(head);
        for (int k = 0; k < 2; k++) {                              // plumas
            double off = k * 9;
            double fx = x1 + Math.cos(ang) * off, fy = y1 + Math.sin(ang) * off;
            g.draw(new Line2D.Double(fx, fy, fx - Math.cos(ang - 0.7) * 9, fy - Math.sin(ang - 0.7) * 9));
            g.draw(new Line2D.Double(fx, fy, fx - Math.cos(ang + 0.7) * 9, fy - Math.sin(ang + 0.7) * 9));
        }
    }
}
