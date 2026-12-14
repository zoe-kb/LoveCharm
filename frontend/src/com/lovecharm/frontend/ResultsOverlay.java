package com.lovecharm.frontend;

import com.lovecharm.backend.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Locale;

import static com.lovecharm.frontend.GreekTheme.*;

/**
 * Capa modal (se instala como glass pane) que dibuja {@link Resultado} sobre tablero_resultados.png,
 * ubicando cada dato en el espacio diseñado en la imagen. Bloquea el tablero mientras está visible.
 */
public final class ResultsOverlay extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final int IMG_W = 1074, IMG_H = 781;
    private static final Rectangle CONTINUE_AREA = new Rectangle(392, 690, 292, 85);
    private static final int RIBBON_CX = 537, RIBBON_BASE = 118, RIBBON_W = 400;
    private static final int LEFT_X = 160, RIGHT_X = 580, BOX_TEXT_W = 335;
    private static final int BOTTOM_X = 160, BOTTOM_W = 760;

    private final BufferedImage panel = AssetLoader.image("tablero_resultados.png");
    private final GameService svc;
    private final Runnable onContinue;
    private Resultado resultado;
    private boolean overContinue;

    public ResultsOverlay(GameService svc, Runnable onContinue) {
        this.svc = svc;
        this.onContinue = onContinue;
        setOpaque(false);
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) { updateHover(e.getPoint()); }
            @Override public void mouseEntered(MouseEvent e) { updateHover(e.getPoint()); }
            @Override public void mouseClicked(MouseEvent e) {
                if (inContinue(e.getPoint())) ResultsOverlay.this.onContinue.run();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    /** Muestra el panel con el resultado dado. */
    public void mostrar(Resultado r) {
        this.resultado = r;
        this.overContinue = false;
        setCursor(Cursor.getDefaultCursor());
        setVisible(true);
        repaint();
    }

    private Viewport viewport() { return new Viewport(getWidth(), getHeight(), IMG_W, IMG_H, 16); }

    private boolean inContinue(Point p) {
        Point2D q = viewport().toLogical(p);
        return CONTINUE_AREA.contains(q);
    }

    private void updateHover(Point p) {
        overContinue = inContinue(p);
        setCursor(Cursor.getPredefinedCursor(overContinue ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        repaint();
    }

    @Override protected void paintComponent(Graphics g0) {
        if (resultado == null) return;
        Graphics2D g = (Graphics2D) g0.create();
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, getWidth(), getHeight());
        viewport().apply(g);
        pixelArt(g);
        g.drawImage(panel, 0, 0, IMG_W, IMG_H, null);
        drawContent(g, resultado);
        if (overContinue) {
            g.setColor(new Color(255, 255, 255, 50));
            g.fillRoundRect(CONTINUE_AREA.x, CONTINUE_AREA.y, CONTINUE_AREA.width, CONTINUE_AREA.height, 14, 14);
        }
        g.dispose();
    }

    private void drawContent(Graphics2D g, Resultado r) {
        String title = "NIVEL " + svc.nivel() + " · " + (!r.valido() ? "¡EMPAREJAMIENTO INVÁLIDO!"
                : r.esOptimo() ? "¡LOS DIOSES APLAUDEN!" : "EL OLIMPO OBSERVA...");
        textCentered(g, title, RIBBON_CX, RIBBON_BASE, 18f, RIBBON_W, INK);

        // recuadro izquierdo: emparejamiento del jugador
        text(g, "TU EMPAREJAMIENTO M", LEFT_X, 262, 13f, BOX_TEXT_W, GOLD_DK);
        drawPairs(g, r.emparejamientoJugador(), LEFT_X);
        text(g, "W(M) = " + num(r.pesoJugador()), LEFT_X, 426, 15f, BOX_TEXT_W, LOVE);

        // recuadro derecho: óptimo
        text(g, "ÓPTIMO M*", RIGHT_X, 262, 13f, BOX_TEXT_W, GOLD_DK);
        drawPairs(g, r.emparejamientoOptimo(), RIGHT_X);
        text(g, "W(M*) = " + num(r.pesoOptimo()), RIGHT_X, 426, 15f, BOX_TEXT_W, LOVE);

        // recuadro inferior: Teorema 1 y eficiencia
        boolean cumple = r.pesoJugador() <= r.pesoOptimo() + 1e-9 && r.pesoOptimo() <= r.cotaSuperior() + 1e-9;
        text(g, "TEOREMA 1: W(M) <= W(M*) <= Σy(x)", BOTTOM_X, 543, 14f, BOTTOM_W, INK);
        text(g, num(r.pesoJugador()) + " <= " + num(r.pesoOptimo()) + " <= " + r.cotaSuperior()
                + (cumple ? "  CUMPLE" : "  NO CUMPLE"), BOTTOM_X, 575, 14f, BOTTOM_W, cumple ? INK : LOVE);
        text(g, "EFICIENCIA DE CUPIDO: " + String.format(Locale.ROOT, "%.1f", r.eficiencia()) + "%",
                BOTTOM_X, 607, 14f, BOTTOM_W, LOVE);
    }

    private void drawPairs(Graphics2D g, List<Par> pares, int x) {
        int y = 292;
        for (Par p : pares) {
            String line = p.idA() + " " + nombre(p.idA()) + " + " + p.idB() + " " + nombre(p.idB())
                    + "  " + num(p.peso());
            text(g, line, x, y, 11f, BOX_TEXT_W, INK);
            y += 25;
        }
    }

    private String nombre(String id) {
        for (Personaje p : svc.grupoA()) if (p.id().equals(id)) return p.nombre();
        for (Personaje p : svc.grupoB()) if (p.id().equals(id)) return p.nombre();
        return id;
    }

    private static String num(double v) { return String.format(Locale.ROOT, "%.2f", v); }
}
