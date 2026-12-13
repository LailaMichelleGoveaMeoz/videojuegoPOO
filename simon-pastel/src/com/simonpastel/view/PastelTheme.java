package com.simonpastel.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Paleta, tipografías y utilidades visuales compartidas por las vistas.
 */
public final class PastelTheme {
    public static final Color FONDO = new Color(0xFF, 0xF8, 0xFC);
    public static final Color FONDO_ROSADO = new Color(0xFF, 0xEE, 0xF6);
    public static final Color TARJETA = new Color(0xFF, 0xFF, 0xFF);
    public static final Color TARJETA_SUAVE = new Color(0xFB, 0xF1, 0xF8);
    public static final Color TEXTO = new Color(0x51, 0x44, 0x54);
    public static final Color TEXTO_SUAVE = new Color(0x8C, 0x7D, 0x8E);
    public static final Color BORDE = new Color(0xEE, 0xDC, 0xE8);
    public static final Color ROSA_FUERTE = new Color(0xE8, 0x76, 0xA3);
    public static final Color LAVANDA_FUERTE = new Color(0x9A, 0x7B, 0xD8);
    public static final Color MENTA_FUERTE = new Color(0x4E, 0xB8, 0x8D);
    public static final Color MANTEQUILLA_FUERTE = new Color(0xD3, 0xA4, 0x31);
    public static final Color EXITO = new Color(0x35, 0x9A, 0x76);
    public static final Color ERROR = new Color(0xC9, 0x56, 0x76);

    private PastelTheme() {
    }

    public static Font fuente(int estilo, float tamano) {
        Font base = new Font("Segoe UI", estilo, Math.round(tamano));
        if (!"Segoe UI".equals(base.getFamily())) {
            base = new Font(Font.SANS_SERIF, estilo, Math.round(tamano));
        }
        return base.deriveFont(tamano);
    }

    public static Font fuenteTitulo(float tamano) {
        Font base = new Font("Georgia", Font.BOLD, Math.round(tamano));
        if (!"Georgia".equals(base.getFamily())) {
            base = new Font(Font.SERIF, Font.BOLD, Math.round(tamano));
        }
        return base.deriveFont(tamano);
    }

    public static Color conAlfa(Color color, int alfa) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(),
                Math.max(0, Math.min(255, alfa)));
    }

    public static Color mezclar(Color a, Color b, float proporcionB) {
        float p = Math.max(0f, Math.min(1f, proporcionB));
        return new Color(
                Math.round(a.getRed() * (1 - p) + b.getRed() * p),
                Math.round(a.getGreen() * (1 - p) + b.getGreen() * p),
                Math.round(a.getBlue() * (1 - p) + b.getBlue() * p));
    }

    public static void preparar(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }
}
