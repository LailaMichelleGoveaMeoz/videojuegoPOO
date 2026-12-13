package com.simonpastel.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;

/**
 * Tarjeta blanca redondeada que se usa como superficie para el marcador
 * y la tabla de puntajes.
 */
public class TarjetaPastel extends JPanel {
    private final Color fondo;
    private final int radio;
    private final Color acento;

    public TarjetaPastel(LayoutManager layout) {
        this(layout, PastelTheme.TARJETA, null, 24);
    }

    public TarjetaPastel(LayoutManager layout, Color fondo, Color acento, int radio) {
        super(layout);
        this.fondo = fondo;
        this.acento = acento;
        this.radio = radio;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            PastelTheme.preparar(g2);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(PastelTheme.conAlfa(new Color(0x6B, 0x4D, 0x62), 18));
            g2.fillRoundRect(3, 6, Math.max(1, w - 6), Math.max(1, h - 9),
                    radio, radio);

            g2.setColor(acento != null
                    ? PastelTheme.mezclar(fondo, acento, 0.055f)
                    : fondo);
            g2.fillRoundRect(0, 0, Math.max(1, w - 4), Math.max(1, h - 6),
                    radio, radio);

            g2.setStroke(new BasicStroke(1f));
            g2.setColor(PastelTheme.conAlfa(PastelTheme.BORDE, 210));
            g2.drawRoundRect(0, 0, Math.max(1, w - 5), Math.max(1, h - 7),
                    radio, radio);
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
