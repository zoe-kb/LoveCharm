package com.lovecharm.frontend;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/** Botón gráfico basado en un PNG: mantiene proporción, cursor de mano y efectos hover/presionado sin copias extra. */
public final class PixelButton extends JComponent {
    private static final long serialVersionUID = 1L;
    private final BufferedImage image;
    private final Runnable action;
    private boolean hover;
    private boolean pressed;

    public PixelButton(String imageName, Runnable action) {
        this.image = AssetLoader.image(imageName);
        this.action = action;
        setOpaque(false);
        setEnabled(true);

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; pressed = false; repaint(); }
            @Override public void mousePressed(MouseEvent e) { pressed = isEnabled(); repaint(); }
            @Override public void mouseReleased(MouseEvent e) {
                boolean fire = pressed && contains(e.getPoint());
                pressed = false;
                repaint();
                if (fire) PixelButton.this.action.run();
            }
        });
    }

    /** Relación alto/ancho original de la imagen. */
    public double aspect() { return (double) image.getHeight() / image.getWidth(); }

    @Override public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setCursor(Cursor.getPredefinedCursor(enabled ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        repaint();
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        GreekTheme.pixelArt(g);
        int w = getWidth(), h = (int) Math.round(w * aspect());
        int y = Math.max(0, (getHeight() - h) / 2) + (pressed ? Math.max(1, h / 30) : 0);
        if (!isEnabled()) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.42f));
        g.drawImage(image, 0, y, w, h, null);
        if (isEnabled() && (hover || pressed)) {
            g.setColor(pressed ? new Color(0, 0, 0, 50) : new Color(255, 255, 255, 40));
            g.fillRoundRect(2, y + 2, w - 4, h - 4, 10, 10);
        }
        g.dispose();
    }
}
