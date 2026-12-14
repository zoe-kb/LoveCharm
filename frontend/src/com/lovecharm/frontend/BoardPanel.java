package com.lovecharm.frontend;

import com.lovecharm.backend.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static com.lovecharm.frontend.GreekTheme.*;

/**
 * Tablero del nivel: fondo pantalla_nivel_1.png, tarjetas de personajes sobre el mármol libre,
 * flechas de Cupido y los botones gráficos. Toda la geometría está en coordenadas del arte (1344x756)
 * y se escala proporcionalmente con {@link Viewport}. La lógica del juego vive en {@link GameService}.
 */
public final class BoardPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int LOGICAL_W = 1344, LOGICAL_H = 756;

    // Zona libre de mármol: entre la foto de Cupido / carcaj (izquierda) y el rollo / tintero (derecha).
    private static final int CARD_W = 238, CARD_H = 85, GAP = 5, TOP = 160;
    private static final int COLUMN_A_X = 372, COLUMN_B_X = LOGICAL_W - 372 - CARD_W;
    private static final int CENTER_X = LOGICAL_W / 2;

    private static final int STATUS_BASE = 626, SCORE_BASE = 642, TEXT_W = 620;
    private static final int BUTTON_W = 150, BUTTON_Y = 652, BUTTON_GAP = 12;

    // Posiciones dentro de tarjeta_pergamino.png (1238x440) reescaladas al tamaño de tarjeta.
    private static final int PORTRAIT_CX = 43, PORTRAIT_CY = 41, PORTRAIT_W = 48, PORTRAIT_H = 46;
    private static final int TEXT_X = 78, NAME_BASE = 23, POTENTIAL_RIGHT = 203, TRAIT_X = 90;
    private static final int[] TRAIT_BASES = {42, 55, 68};

    private static final Color TEXT_DONE = new Color(0x7A6A55);

    private final GameService svc;
    private final BufferedImage background = AssetLoader.image("pantalla_nivel_1.png");
    private final BufferedImage parchment = AssetLoader.image("tarjeta_pergamino.png");
    private final PixelButton undoButton, resetButton, finishButton;

    private String selectedA;
    private String hoverId;
    private Point2D mouse = new Point2D.Double();
    private String status = "";

    public BoardPanel(GameService svc, Runnable onFinish) {
        this.svc = svc;
        setLayout(null);
        setPreferredSize(new Dimension(1280, 720));

        undoButton = new PixelButton("boton_deshacer.png", () -> {
            svc.deshacer();
            selectedA = null;
            say("Última flecha deshecha.");
            refresh();
        });
        resetButton = new PixelButton("boton_reiniciar.png", () -> {
            svc.reiniciar();
            startOver("Nivel reiniciado. Elige a alguien del grupo A.");
        });
        finishButton = new PixelButton("boton_finalizar.png", onFinish);
        add(undoButton);
        add(resetButton);
        add(finishButton);

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) { onMove(e.getPoint()); }
            @Override public void mouseClicked(MouseEvent e) { onClick(e.getPoint()); }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
        refresh();
    }

    /** Comienza una partida limpia desde el nivel 1 (se llama al entrar desde el menú). */
    public void newGame() {
        svc.nuevoNivel();
        onLevelChanged();
    }

    /** Actualiza el tablero tras cambiar de nivel. */
    public void onLevelChanged() {
        String msg = switch (svc.nivel()) {
            case 1 -> "Cap. I · El Primer Flechazo: elige alguien de A y su pareja en B.";
            case 2 -> "Cap. II · La Prueba del Ágora: tus parejas del Cap. I evolucionaron.";
            default -> "Cap. III · Banquete del Olimpo: desenlace según tus parejas del Cap. II.";
        };
        startOver(msg);
    }

    private void startOver(String message) {
        selectedA = null;
        hoverId = null;
        say(message);
        refresh();
    }

    private void say(String message) { status = message; }

    private void refresh() {
        finishButton.setEnabled(svc.completo());
        repaint();
    }

    // ---------- geometría ----------
    private Viewport viewport() { return new Viewport(getWidth(), getHeight(), LOGICAL_W, LOGICAL_H, 0); }

    private static Rectangle cardRect(int column, int row) {
        return new Rectangle(column == 0 ? COLUMN_A_X : COLUMN_B_X, TOP + row * (CARD_H + GAP), CARD_W, CARD_H);
    }

    private Rectangle rectOf(String id) {
        int i = indexIn(svc.grupoA(), id);
        return i >= 0 ? cardRect(0, i) : cardRect(1, indexIn(svc.grupoB(), id));
    }

    private static int indexIn(List<Personaje> list, String id) {
        for (int i = 0; i < list.size(); i++) if (list.get(i).id().equals(id)) return i;
        return -1;
    }

    private String idAt(Point2D p) {
        List<Personaje> a = svc.grupoA(), b = svc.grupoB();
        for (int i = 0; i < a.size(); i++) if (cardRect(0, i).contains(p)) return a.get(i).id();
        for (int j = 0; j < b.size(); j++) if (cardRect(1, j).contains(p)) return b.get(j).id();
        return null;
    }

    @Override public void doLayout() {
        Viewport vp = viewport();
        int total = 3 * BUTTON_W + 2 * BUTTON_GAP, x = CENTER_X - total / 2;
        PixelButton[] buttons = {undoButton, resetButton, finishButton};
        for (PixelButton b : buttons) {
            int h = (int) Math.round(BUTTON_W * b.aspect());
            Rectangle r = vp.toScreen(new Rectangle(x, BUTTON_Y, BUTTON_W, h));
            b.setBounds(r.x, r.y, r.width, r.height + 4);   // margen extra para el desplazamiento al presionar
            x += BUTTON_W + BUTTON_GAP;
        }
    }

    // ---------- interacción ----------
    private void onMove(Point p) {
        mouse = viewport().toLogical(p);
        hoverId = idAt(mouse);
        boolean free = hoverId != null && svc.estaLibre(hoverId);
        setCursor(Cursor.getPredefinedCursor(free ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        if (selectedA != null && free && hoverId.startsWith("B")) {
            Set<String> common = svc.comunes(selectedA, hoverId);
            say("Presagio: " + selectedA + " + " + hoverId + " = peso " + num(svc.peso(selectedA, hoverId))
                    + " (" + num(svc.compatibilidad(selectedA, hoverId)) + "%)"
                    + (common.isEmpty() ? "" : " | en común: " + String.join(", ", common)));
        }
        repaint();
    }

    private void onClick(Point p) {
        String id = idAt(viewport().toLogical(p));
        if (id == null) {
            selectedA = null;
        } else if (!svc.estaLibre(id)) {
            say(id + " ya fue unido por una flecha de Cupido.");
        } else if (id.startsWith("A")) {
            selectedA = id.equals(selectedA) ? null : id;
            if (selectedA == null) {
                say("Elige un personaje de la columna A.");
            } else {
                String prev = svc.parejaPrevia(selectedA);
                say(prev == null ? "Ahora elige su pareja en la columna B."
                        : selectedA + " (cita previa con " + prev + "): elige su pareja en B.");
            }
        } else if (selectedA != null) {
            svc.emparejar(selectedA, id).ifPresent(x -> say("¡Flecha lanzada! " + x.idA() + " + " + x.idB()
                    + " | peso " + num(x.peso()) + " | compatibilidad " + num(x.compatibilidad()) + "%"));
            selectedA = null;
            if (svc.completo()) say("¡Las 5 parejas están formadas! Pulsa FINALIZAR.");
        } else {
            say("Primero elige a alguien del grupo A.");
        }
        refresh();
    }

    // ---------- dibujo ----------
    @Override protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setColor(BARS);
        g.fillRect(0, 0, getWidth(), getHeight());
        viewport().apply(g);
        pixelArt(g);
        g.drawImage(background, 0, 0, LOGICAL_W, LOGICAL_H, null);

        drawArrows(g);
        List<Personaje> a = svc.grupoA(), b = svc.grupoB();
        for (int i = 0; i < a.size(); i++) drawCard(g, a.get(i), cardRect(0, i));
        for (int j = 0; j < b.size(); j++) drawCard(g, b.get(j), cardRect(1, j));

        textCentered(g, status, CENTER_X, STATUS_BASE, 8f, TEXT_W, INK);
        textCentered(g, String.format(Locale.ROOT, "Nivel %d/%d  Parejas %d/%d  W(M) = %s  Σy(x) = %d",
                svc.nivel(), svc.totalNiveles(), svc.pares().size(), a.size(), num(svc.pesoActual()), svc.cotaSuperior()),
                CENTER_X, SCORE_BASE, 8f, TEXT_W, GOLD_DK);
        g.dispose();
    }

    private void drawArrows(Graphics2D g) {
        for (Par p : svc.pares()) {
            Rectangle ra = rectOf(p.idA()), rb = rectOf(p.idB());
            double x1 = ra.getMaxX() + 3, y1 = ra.getCenterY(), x2 = rb.getX() - 3, y2 = rb.getCenterY();
            arrow(g, x1, y1, x2, y2, GOLD, 3.2f);
            double mx = (x1 + x2) / 2, my = (y1 + y2) / 2;
            g.setColor(LOVE);
            g.fill(heart(mx, my - 2, 13));
            g.setColor(Color.WHITE);
            g.fill(new RoundRectangle2D.Double(mx - 24, my + 14, 48, 16, 8, 8));
            textCentered(g, num(p.peso()), (int) mx, (int) my + 26, 8f, 44, GOLD_DK);
        }
        if (selectedA != null) {
            Rectangle ra = rectOf(selectedA);
            g.setColor(LOVE);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{8, 6}, 0));
            g.drawLine((int) ra.getMaxX() + 3, (int) ra.getCenterY(), (int) mouse.getX(), (int) mouse.getY());
        }
    }

    private void drawCard(Graphics2D g, Personaje p, Rectangle r) {
        boolean free = svc.estaLibre(p.id());
        boolean selected = p.id().equals(selectedA);
        boolean hovered = p.id().equals(hoverId) && free;

        g.drawImage(parchment, r.x, r.y, r.width, r.height, null);

        BufferedImage face = AssetLoader.portrait(p.nombre());
        double k = Math.min((double) PORTRAIT_W / face.getWidth(), (double) PORTRAIT_H / face.getHeight());
        int fw = (int) Math.round(face.getWidth() * k), fh = (int) Math.round(face.getHeight() * k);
        g.drawImage(face, r.x + PORTRAIT_CX - fw / 2, r.y + PORTRAIT_CY - fh / 2, fw, fh, null);

        Color ink = free ? INK : TEXT_DONE;
        text(g, p.id() + " " + p.nombre(), r.x + TEXT_X, r.y + NAME_BASE, 8f, 92, ink);
        String potential = "y=" + p.potencial();
        g.setFont(fit(g, potential, 8f, 36));
        g.setColor(LOVE);
        g.drawString(potential, r.x + POTENTIAL_RIGHT - g.getFontMetrics().stringWidth(potential), r.y + NAME_BASE);

        Set<String> common = (selectedA != null && p.grupo().equals("B") && free)
                ? svc.comunes(selectedA, p.id()) : Set.of();
        int row = 0;
        for (Map.Entry<String, Integer> t : p.caracteristicas().entrySet()) {
            boolean shared = common.contains(t.getKey());
            int base = r.y + TRAIT_BASES[row++];
            g.setColor(shared ? LOVE : GOLD_DK);
            if (shared) g.fill(heart(r.x + TEXT_X + 4, base - 5, 4.5));
            else g.fillRect(r.x + TEXT_X + 1, base - 6, 5, 5);
            text(g, t.getKey() + " " + t.getValue(), r.x + TRAIT_X, base, 8f, 118, shared ? LOVE : ink);
        }

        if (!free) {
            g.setColor(new Color(201, 162, 39, 70));
            g.fillRoundRect(r.x + 4, r.y + 4, r.width - 8, r.height - 8, 8, 8);
        }
        if (selected || hovered) {
            g.setColor(selected ? LOVE : GOLD);
            g.setStroke(new BasicStroke(selected ? 3f : 2f));
            g.drawRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 8, 8);
        }
    }

    private static String num(double v) { return String.format(Locale.ROOT, "%.2f", v); }
}
