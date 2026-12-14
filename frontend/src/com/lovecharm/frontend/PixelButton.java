package com.lovecharm.frontend;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.awt.image.RescaleOp;

/** Botón gráfico basado en un PNG: mantiene proporción, cursor de mano y efectos hover/presionado. */
public final class PixelButton extends JComponent {
    private static final long serialVersionUID = 1L;
    private final BufferedImage normal;
    private final BufferedImage bright;
    private final BufferedImage dark;
    private final Runnable action;
    private boolean hover;
    private boolean pressed;

    public PixelButton(String imageName, Runnable action) {
        this.normal = AssetLoader.image(imageName);
        this.bright = rescale(normal, 1.15f);
        this.dark = rescale(normal, 0.8f);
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
    public double aspect() { return (double) normal.getHeight() / normal.getWidth(); }

    @Override public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setCursor(Cursor.getPredefinedCursor(enabled ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        repaint();
    }

    private static BufferedImage rescale(BufferedImage src, float factor) {
        return new RescaleOp(new float[]{factor, factor, factor, 1f}, new float[4], null).filter(src, null);
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        GreekTheme.pixelArt(g);
        int w = getWidth(), h = (int) Math.round(w * aspect());
        int y = Math.max(0, (getHeight() - h) / 2) + (pressed ? Math.max(1, h / 30) : 0);
        BufferedImage img = !isEnabled() ? dark : pressed ? dark : hover ? bright : normal;
        if (!isEnabled()) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        g.drawImage(img, 0, y, w, h, null);
        g.dispose();
    }
}
