package com.simonpastel.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import javax.swing.JButton;

/**
 * Botón redondeado reutilizable para menús y acciones secundarias.
 */
public class BotonRedondeado extends JButton {
    private final Color fondo;
    private final Color fondoHover;
    private final Color colorTexto;
    private final boolean contorno;
    private final int radio;

    public BotonRedondeado(String texto, Color fondo, Color colorTexto) {
        this(texto, fondo, PastelTheme.mezclar(fondo, Color.WHITE, 0.22f),
                colorTexto, false, 20);
    }

    public BotonRedondeado(String texto, Color fondo, Color fondoHover,
                           Color colorTexto, boolean contorno, int radio) {
        super(texto);
        this.fondo = fondo;
        this.fondoHover = fondoHover;
        this.colorTexto = colorTexto;
        this.contorno = contorno;
        this.radio = radio;

        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(PastelTheme.fuente(Font.BOLD, 16f));
        getModel().addChangeListener(e -> repaint());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            PastelTheme.preparar(g2);
            int w = getWidth();
            int h = getHeight();
            int x = 3;
            int y = 3;
            int ancho = Math.max(1, w - 6);
            int alto = Math.max(1, h - 8);
            boolean hovering = isEnabled() && getModel().isRollover();
            boolean pulsado = getModel().isPressed();

            g2.setColor(PastelTheme.conAlfa(new Color(0x66, 0x4A, 0x5D), 30));
            g2.fillRoundRect(x + 1, y + 4, ancho, alto, radio, radio);

            Color colorFondo = hovering ? fondoHover : fondo;
            if (contorno) {
                g2.setColor(colorFondo);
                g2.fillRoundRect(x, y, ancho, alto, radio, radio);
                g2.setStroke(new BasicStroke(1.6f));
                g2.setColor(PastelTheme.BORDE);
                g2.drawRoundRect(x, y, ancho, alto, radio, radio);
            } else {
                g2.setPaint(new GradientPaint(0, y, PastelTheme.mezclar(colorFondo, Color.WHITE, 0.16f),
                        0, y + alto, colorFondo));
                g2.fillRoundRect(x, y, ancho, alto, radio, radio);
            }

            if (!isEnabled()) {
                g2.setColor(PastelTheme.conAlfa(Color.WHITE, 120));
                g2.fillRoundRect(x, y, ancho, alto, radio, radio);
            }

            if (hasFocus()) {
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(PastelTheme.conAlfa(contorno ? PastelTheme.LAVANDA_FUERTE
                        : colorTexto, 110));
                g2.drawRoundRect(x + 4, y + 4, Math.max(1, ancho - 8),
                        Math.max(1, alto - 8), Math.max(1, radio - 4), Math.max(1, radio - 4));
            }

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            String texto = getText();
            int tx = (w - fm.stringWidth(texto)) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent() + (pulsado ? 1 : 0);
            g2.setColor(isEnabled() ? colorTexto : PastelTheme.conAlfa(colorTexto, 130));
            g2.drawString(texto, tx, ty);
        } finally {
            g2.dispose();
        }
    }
}
