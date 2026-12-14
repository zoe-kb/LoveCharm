package com.lovecharm.frontend;

import com.lovecharm.backend.GameService;

import javax.swing.*;
import java.awt.*;

/** Punto de entrada: ventana sin barra de título, con CardLayout y carga diferida de pantallas. */
public final class LoveCharmApp {
    private static final String MENU = "menu", BOARD = "board", ENDING = "ending";

    private final GameService svc = new GameService();
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final JFrame frame = new JFrame("LoveCharm · Cupido en la Hélade");
    private BoardPanel board;
    private ResultsOverlay resultsOverlay;
    private EndingPanel ending;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoveCharmApp().start());
    }

    private void start() {
        MenuPanel menu = new MenuPanel(this::openBoard, () -> System.exit(0));
        root.add(menu, MENU);

        frame.setUndecorated(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(root);
        frame.setMinimumSize(new Dimension(640, 360));
        frame.pack();
        frame.setLocationRelativeTo(null);
        cards.show(root, MENU);
        frame.setVisible(true);
    }

    private void openBoard() {
        if (board == null) {
            board = new BoardPanel(svc, this::showResults);
            root.add(board, BOARD);
        }
        board.newGame();
        cards.show(root, BOARD);
        root.revalidate();
    }

    private void showResults() {
        if (resultsOverlay == null) {
            resultsOverlay = new ResultsOverlay(svc, () -> {
                resultsOverlay.setVisible(false);
                if (svc.siguienteNivel()) {
                    board.onLevelChanged();
                } else {
                    openEnding();
                }
            });
            frame.setGlassPane(resultsOverlay);
        }
        resultsOverlay.mostrar(svc.evaluar());
    }

    private void openEnding() {
        if (ending == null) {
            ending = new EndingPanel(svc, () -> {
                svc.nuevoNivel();
                cards.show(root, MENU);
            });
            root.add(ending, ENDING);
        }
        ending.start();
        cards.show(root, ENDING);
        root.revalidate();
    }
}
