package com.lovecharm.frontend;

import com.lovecharm.backend.GameService;

import javax.swing.*;
import java.awt.*;

/** Punto de entrada: ventana con CardLayout (menú ↔ tablero) y el modal de resultados como glass pane. */
public final class LoveCharmApp {
    private static final String MENU = "menu", BOARD = "board";

    private final GameService svc = new GameService();
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final JFrame frame = new JFrame("LoveCharm · Cupido en la Hélade");
    private ResultsOverlay resultsOverlay;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoveCharmApp().start());
    }

    private void start() {
        BoardPanel board = new BoardPanel(svc, this::showResults);
        MenuPanel menu = new MenuPanel(() -> { board.newGame(); cards.show(root, BOARD); }, () -> System.exit(0));
        root.add(menu, MENU);
        root.add(board, BOARD);

        resultsOverlay = new ResultsOverlay(svc, () -> {
            resultsOverlay.setVisible(false);
            if (svc.siguienteNivel()) {
                board.onLevelChanged();
            } else {
                svc.nuevoNivel();
                cards.show(root, MENU);
            }
        });
        frame.setGlassPane(resultsOverlay);
        resultsOverlay.setVisible(false);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(root);
        frame.setMinimumSize(new Dimension(640, 360));
        frame.pack();
        frame.setLocationRelativeTo(null);
        cards.show(root, MENU);
        frame.setVisible(true);
    }

    private void showResults() {
        resultsOverlay.mostrar(svc.evaluar());
    }
}
