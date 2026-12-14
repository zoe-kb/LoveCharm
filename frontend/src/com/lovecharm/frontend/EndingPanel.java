package com.lovecharm.frontend;

import com.lovecharm.backend.GameService;
import com.lovecharm.backend.Par;
import com.lovecharm.backend.Personaje;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Locale;

import static com.lovecharm.frontend.GreekTheme.*;

/**
 * Pantalla final tras completar los 3 capítulos: muestra a las 5 parejas finales
 * besándose con corazones animados antes de volver al menú principal.
 */
public final class EndingPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int LOGICAL_W = 1344, LOGICAL_H = 756;
    private static final Rectangle BACK_BTN = new Rectangle(512, 658, 320, 62);

    private final GameService svc;
    private final Runnable onBack;
    private final BufferedImage background = AssetLoader.image("pantalla_inicio.png");
    private final Timer animTimer;

    private List<Par> finalPairs = List.of();
    private int tick;
    private boolean hoverBack;

    public EndingPanel(GameService svc, Runnable onBack) {
        this.svc = svc;
        this.onBack = onBack;
        setPreferredSize(new Dimension(1280, 720));

        animTimer = new Timer(45, e -> {
            tick++;
            repaint();
        });

        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                boolean over = inBack(e.getPoint());
                if (over != hoverBack) {
                    hoverBack = over;
                    setCursor(Cursor.getPredefinedCursor(over ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    repaint();
                }
            }
            @Override public void mouseClicked(MouseEvent e) {
                if (inBack(e.getPoint())) {
                    stop();
                    EndingPanel.this.onBack.run();
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    /** Inicia la escena final con las parejas actuales del último nivel. */
    public void start() {
        finalPairs = svc.pares();
        tick = 0;
        hoverBack = false;
        setCursor(Cursor.getDefaultCursor());
        animTimer.start();
        repaint();
    }

    /** Detiene la animación al salir de la pantalla. */
    public void stop() { animTimer.stop(); }

    private Viewport viewport() { return new Viewport(getWidth(), getHeight(), LOGICAL_W, LOGICAL_H, 0); }

    private boolean inBack(Point p) {
        Point2D q = viewport().toLogical(p);
        return BACK_BTN.contains(q);
    }

    @Override protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setColor(BARS);
        g.fillRect(0, 0, getWidth(), getHeight());
        viewport().apply(g);
        pixelArt(g);

        g.drawImage(background, 0, 0, LOGICAL_W, LOGICAL_H, null);
        g.setColor(new Color(45, 22, 18, 135));
        g.fillRect(0, 0, LOGICAL_W, LOGICAL_H);

        // Cinta / título superior
        g.setColor(new Color(246, 232, 200));
        g.fillRoundRect(272, 28, 800, 76, 16, 16);
        g.setColor(GOLD_DK);
        g.setStroke(new BasicStroke(4f));
        g.drawRoundRect(272, 28, 800, 76, 16, 16);
        textCentered(g, "¡FELICES POR SIEMPRE EN EL OLIMPO!", LOGICAL_W / 2, 66, 18f, 760, INK);
        textCentered(g, "Tus 5 parejas finales sellan su amor", LOGICAL_W / 2, 92, 10f, 760, LOVE);

        // 5 parejas: 3 arriba, 2 centradas abajo
        int cardW = 340, cardH = 220, gapX = 36, topY = 138, botY = 394;
        int row1X = (LOGICAL_W - (3 * cardW + 2 * gapX)) / 2;
        int row2X = (LOGICAL_W - (2 * cardW + gapX)) / 2;

        for (int i = 0; i < finalPairs.size(); i++) {
            int x = i < 3 ? row1X + i * (cardW + gapX) : row2X + (i - 3) * (cardW + gapX);
            int y = i < 3 ? topY : botY;
            drawKissingCouple(g, finalPairs.get(i), x, y, cardW, cardH, i);
        }

        // Botón volver al menú
        g.setColor(hoverBack ? new Color(230, 188, 66) : GOLD);
        g.fillRoundRect(BACK_BTN.x, BACK_BTN.y, BACK_BTN.width, BACK_BTN.height, 14, 14);
        g.setColor(INK);
        g.setStroke(new BasicStroke(4f));
        g.drawRoundRect(BACK_BTN.x, BACK_BTN.y, BACK_BTN.width, BACK_BTN.height, 14, 14);
        textCentered(g, "VOLVER AL MENÚ", BACK_BTN.x + BACK_BTN.width / 2, BACK_BTN.y + 39, 14f, BACK_BTN.width - 24, INK);

        g.dispose();
    }

    private void drawKissingCouple(Graphics2D g, Par par, int x, int y, int w, int h, int index) {
        // Marco estilo pergamino sin recuadro vacío lateral
        g.setColor(new Color(0, 0, 0, 90));
        g.fillRoundRect(x + 4, y + 5, w, h, 14, 14);
        g.setColor(new Color(0xF6EAD0));
        g.fillRoundRect(x, y, w, h, 14, 14);
        g.setColor(new Color(0x8B5A2B));
        g.setStroke(new BasicStroke(5f));
        g.drawRoundRect(x, y, w, h, 14, 14);
        g.setColor(GOLD);
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(x + 6, y + 6, w - 12, h - 12, 10, 10);

        Personaje pa = find(svc.grupoA(), par.idA());
        Personaje pb = find(svc.grupoB(), par.idB());
        if (pa == null || pb == null) return;

        BufferedImage faceA = AssetLoader.portrait(pa.nombre());
        BufferedImage faceB = AssetLoader.portrait(pb.nombre());

        double phase = tick * 0.14 + index * 1.1;
        double lean = 0.20 + 0.04 * Math.sin(phase);
        int bob = (int) Math.round(Math.sin(phase) * 2.0);

        int cx = x + w / 2;
        int cy = y + 92 + bob;
        int size = 104;

        // Personaje A a la izquierda y B espejado a la derecha, inclinados cabeza con cabeza
        drawTiltedPortrait(g, faceA, cx - 26, cy, size, size, lean, false);
        drawTiltedPortrait(g, faceB, cx + 26, cy, size, size, -lean, true);

        // Rubor rosado en las mejillas cercanas
        g.setColor(new Color(255, 105, 145, 130));
        g.fillOval(cx - 18, cy + 4, 14, 9);
        g.fillOval(cx + 4, cy + 4, 14, 9);

        // Corazón del beso + corazones flotantes
        double pulse = 1.0 + 0.18 * Math.sin(phase * 1.6);
        g.setColor(LOVE);
        g.fill(heart(cx, cy - 16, 11 * pulse));

        for (int k = 0; k < 3; k++) {
            double prog = ((tick * 0.03 + index * 0.27 + k * 0.33) % 1.0);
            double hx = cx + Math.sin(prog * Math.PI * 2 + k) * 20;
            double hy = cy - 32 - prog * 44;
            int alpha = (int) (255 * (1.0 - prog));
            g.setColor(new Color(194, 24, 91, Math.max(0, Math.min(255, alpha))));
            g.fill(heart(hx, hy, 6.5 - prog * 2));
        }

        // Nombres y compatibilidad bien centrados dentro del marco
        textCentered(g, pa.nombre() + " ♥ " + pb.nombre(), cx, y + h - 42, 11f, w - 32, INK);
        textCentered(g, String.format(Locale.ROOT, "Compatibilidad %.1f%%", par.compatibilidad()),
                cx, y + h - 22, 8f, w - 32, GOLD_DK);
    }

    private static void drawTiltedPortrait(Graphics2D g, BufferedImage img, int cx, int cy,
                                           int maxW, int maxH, double angle, boolean flipX) {
        double k = Math.min((double) maxW / img.getWidth(), (double) maxH / img.getHeight());
        int dw = (int) Math.round(img.getWidth() * k);
        int dh = (int) Math.round(img.getHeight() * k);

        AffineTransform old = g.getTransform();
        g.translate(cx, cy);
        g.rotate(angle);
        if (flipX) g.drawImage(img, dw / 2, -dh / 2, -dw, dh, null);
        else g.drawImage(img, -dw / 2, -dh / 2, dw, dh, null);
        g.setTransform(old);
    }

    private static Personaje find(List<Personaje> list, String id) {
        for (Personaje p : list) if (p.id().equals(id)) return p;
        return null;
    }
}
