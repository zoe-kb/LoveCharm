package com.lovecharm.frontend;

import java.awt.*;
import java.awt.geom.Point2D;

/**
 * Ajuste proporcional (letterbox) de un lienzo lógico de tamaño fijo dentro de un componente.
 * Permite dibujar y detectar clics en coordenadas del arte original sin deformarlo.
 */
final class Viewport {
    private final double scale;
    private final double offsetX;
    private final double offsetY;

    Viewport(int width, int height, int logicalW, int logicalH, int margin) {
        double availW = Math.max(1, width - 2.0 * margin), availH = Math.max(1, height - 2.0 * margin);
        scale = Math.min(availW / logicalW, availH / logicalH);
        offsetX = (width - logicalW * scale) / 2;
        offsetY = (height - logicalH * scale) / 2;
    }

    /** Aplica traslación y escala al contexto gráfico. */
    void apply(Graphics2D g) {
        g.translate(offsetX, offsetY);
        g.scale(scale, scale);
    }

    /** Punto de pantalla → coordenadas lógicas. */
    Point2D toLogical(Point p) {
        return new Point2D.Double((p.x - offsetX) / scale, (p.y - offsetY) / scale);
    }

    /** Rectángulo lógico → pantalla. */
    Rectangle toScreen(Rectangle r) {
        int x = (int) Math.round(offsetX + r.x * scale), y = (int) Math.round(offsetY + r.y * scale);
        int x2 = (int) Math.round(offsetX + (r.x + r.width) * scale), y2 = (int) Math.round(offsetY + (r.y + r.height) * scale);
        return new Rectangle(x, y, x2 - x, y2 - y);
    }
}
