package com.lovecharm.frontend;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

/** Pantalla de inicio: fondo pixel art con zonas clicables sobre los botones dibujados en la imagen. */
public final class MenuPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int LOGICAL_W = 1344, LOGICAL_H = 756;
    private static final Rectangle PLAY_AREA = new Rectangle(556, 572, 232, 66);
    private static final Rectangle EXIT_AREA = new Rectangle(556, 656, 232, 66);

    private final BufferedImage background = AssetLoader.image("pantalla_inicio.png");
    private final Runnable onPlay;
    private final Runnable onExit;
    private Rectangle hovered;

    public MenuPanel(Runnable onPlay, Runnable onExit) {
        this.onPlay = onPlay;
        this.onExit = onExit;
        setPreferredSize(new Dimension(1280, 720));
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                hovered = areaAt(e.getPoint());
                setCursor(Cursor.getPredefinedCursor(hovered != null ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                repaint();
            }
            @Override public void mouseExited(MouseEvent e) { hovered = null; repaint(); }
            @Override public void mouseClicked(MouseEvent e) {
                Rectangle area = areaAt(e.getPoint());
                if (area == PLAY_AREA) MenuPanel.this.onPlay.run();
                else if (area == EXIT_AREA) MenuPanel.this.onExit.run();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    private Viewport viewport() { return new Viewport(getWidth(), getHeight(), LOGICAL_W, LOGICAL_H, 0); }

    private Rectangle areaAt(Point p) {
        Point2D q = viewport().toLogical(p);
        if (PLAY_AREA.contains(q)) return PLAY_AREA;
        if (EXIT_AREA.contains(q)) return EXIT_AREA;
        return null;
    }

    @Override protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setColor(GreekTheme.BARS);
        g.fillRect(0, 0, getWidth(), getHeight());
        viewport().apply(g);
        GreekTheme.pixelArt(g);
        g.drawImage(background, 0, 0, LOGICAL_W, LOGICAL_H, null);
        if (hovered != null) {
            g.setColor(new Color(255, 255, 255, 45));
            g.fillRoundRect(hovered.x, hovered.y, hovered.width, hovered.height, 10, 10);
        }
        g.dispose();
    }
}
