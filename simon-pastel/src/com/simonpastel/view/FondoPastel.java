package com.simonpastel.view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.LayoutManager;
import javax.swing.JPanel;

/**
 * Fondo común con degradado pastel y formas suaves decorativas.
 */
public class FondoPastel extends JPanel {
    protected FondoPastel(LayoutManager layout) {
        super(layout);
        setOpaque(true);
        setBackground(PastelTheme.FONDO);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            PastelTheme.preparar(g2);
            int ancho = getWidth();
            int alto = getHeight();

            g2.setPaint(new GradientPaint(0, 0, PastelTheme.FONDO,
                    ancho, alto, PastelTheme.FONDO_ROSADO));
            g2.fillRect(0, 0, ancho, alto);

            g2.setColor(PastelTheme.conAlfa(new Color(0xD8, 0xC4, 0xF0), 64));
            g2.fillOval(ancho - 310, -170, 520, 430);

            g2.setColor(PastelTheme.conAlfa(new Color(0xBD, 0xEB, 0xD2), 58));
            g2.fillOval(-190, alto - 230, 390, 360);

            g2.setColor(PastelTheme.conAlfa(new Color(0xF9, 0xE7, 0xA0), 62));
            g2.fillOval(ancho - 135, alto - 155, 245, 245);

            g2.setColor(PastelTheme.conAlfa(new Color(0xF7, 0xB7, 0xCE), 54));
            g2.fillOval(ancho / 2 - 170, -190, 340, 340);

            // Puntitos decorativos.
            g2.setColor(PastelTheme.conAlfa(Color.WHITE, 130));
            for (int i = 0; i < 16; i++) {
                int x = 34 + (i * 97) % Math.max(1, ancho - 60);
                int y = 42 + (i * 61) % Math.max(1, alto - 80);
                int d = 3 + (i % 3);
                g2.fillOval(x, y, d, d);
            }
        } finally {
            g2.dispose();
        }
    }
}
