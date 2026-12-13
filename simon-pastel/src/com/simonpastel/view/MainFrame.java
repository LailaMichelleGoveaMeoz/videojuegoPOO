package com.simonpastel.view;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Ventana principal. Usa CardLayout para alternar entre menú, juego y ranking.
 */
public class MainFrame extends JFrame {
    private static final String TARJETA_MENU = "menu";
    private static final String TARJETA_JUEGO = "juego";
    private static final String TARJETA_PUNTAJES = "puntajes";

    private final CardLayout cardLayout;
    private final JPanel contenedor;
    private final MainMenuPanel mainMenuPanel;
    private final GamePanel gamePanel;
    private final ScoreboardPanel scoreboardPanel;

    public MainFrame() {
        super("Simón Pastel · Arcade de memoria");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(920, 660));
        setSize(1080, 740);
        setLocationRelativeTo(null);
        setIconImage(crearIcono());

        cardLayout = new CardLayout();
        contenedor = new JPanel(cardLayout);
        contenedor.setBackground(PastelTheme.FONDO);

        mainMenuPanel = new MainMenuPanel();
        gamePanel = new GamePanel();
        scoreboardPanel = new ScoreboardPanel();

        contenedor.add(mainMenuPanel, TARJETA_MENU);
        contenedor.add(gamePanel, TARJETA_JUEGO);
        contenedor.add(scoreboardPanel, TARJETA_PUNTAJES);
        setContentPane(contenedor);
        mostrarMenu();
    }

    public void mostrarMenu() {
        cardLayout.show(contenedor, TARJETA_MENU);
        mainMenuPanel.requestFocusInWindow();
    }

    public void mostrarJuego() {
        cardLayout.show(contenedor, TARJETA_JUEGO);
        gamePanel.enfocarPanel();
    }

    public void mostrarPuntajes() {
        cardLayout.show(contenedor, TARJETA_PUNTAJES);
        scoreboardPanel.requestFocusInWindow();
    }

    public MainMenuPanel getMainMenuPanel() {
        return mainMenuPanel;
    }

    public GamePanel getGamePanel() {
        return gamePanel;
    }

    public ScoreboardPanel getScoreboardPanel() {
        return scoreboardPanel;
    }

    public void actualizarMejorPuntajeMenu(int puntos) {
        mainMenuPanel.setMejorPuntaje(puntos);
    }

    private BufferedImage crearIcono() {
        BufferedImage imagen = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = imagen.createGraphics();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(PastelTheme.FONDO_ROSADO);
            g2.fillRoundRect(0, 0, 64, 64, 20, 20);

            Color[] colores = {
                    new Color(0xF7, 0xB7, 0xCE),
                    new Color(0xD8, 0xC4, 0xF0),
                    new Color(0xBD, 0xEB, 0xD2),
                    new Color(0xF9, 0xE7, 0xA0)
            };
            int[][] posiciones = {{9, 9}, {34, 9}, {9, 34}, {34, 34}};
            for (int i = 0; i < colores.length; i++) {
                g2.setColor(colores[i]);
                g2.fillRoundRect(posiciones[i][0], posiciones[i][1], 22, 22, 8, 8);
                g2.setColor(PastelTheme.conAlfa(Color.WHITE, 190));
                g2.drawRoundRect(posiciones[i][0], posiciones[i][1], 22, 22, 8, 8);
            }
        } finally {
            g2.dispose();
        }
        return imagen;
    }
}
