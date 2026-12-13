package com.simonpastel;

import com.simonpastel.controller.GameController;
import com.simonpastel.model.GameModel;
import com.simonpastel.model.ScoreRepository;
import com.simonpastel.view.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de Simón Pastel.
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Si el look and feel del sistema falla, Swing usa el predeterminado.
        }

        SwingUtilities.invokeLater(() -> {
            GameModel modelo = new GameModel();
            ScoreRepository repositorio = new ScoreRepository();
            MainFrame ventana = new MainFrame();
            GameController controlador = new GameController(modelo, repositorio, ventana);
            controlador.iniciar();
            ventana.setVisible(true);
        });
    }
}
