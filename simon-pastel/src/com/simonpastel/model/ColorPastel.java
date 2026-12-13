package com.simonpastel.model;

import java.awt.Color;

/**
 * Los cuatro colores disponibles en Simón Pastel.
 *
 * Cada color conoce su estética y el puntaje base que otorga al ser acertado.
 */
public enum ColorPastel {
    ROSA("Rosa", new Color(0xF7, 0xB7, 0xCE), new Color(0xFF, 0x5C, 0x9A),
            new Color(0x8B, 0x35, 0x5A), 10, "1", "A"),
    LAVANDA("Lavanda", new Color(0xD8, 0xC4, 0xF0), new Color(0xA8, 0x6C, 0xFF),
            new Color(0x5C, 0x3D, 0x8B), 12, "2", "S"),
    MENTA("Menta", new Color(0xBD, 0xEB, 0xD2), new Color(0x38, 0xC9, 0x8B),
            new Color(0x1F, 0x69, 0x4C), 14, "3", "D"),
    MANTEQUILLA("Mantequilla", new Color(0xF9, 0xE7, 0xA0), new Color(0xF2, 0xC2, 0x30),
            new Color(0x7A, 0x5B, 0x13), 16, "4", "F");

    private final String nombreVisible;
    private final Color colorBase;
    private final Color colorIluminado;
    private final Color colorTexto;
    private final int puntos;
    private final String teclaNumero;
    private final String teclaLetra;

    ColorPastel(String nombreVisible, Color colorBase, Color colorIluminado,
                Color colorTexto, int puntos, String teclaNumero, String teclaLetra) {
        this.nombreVisible = nombreVisible;
        this.colorBase = colorBase;
        this.colorIluminado = colorIluminado;
        this.colorTexto = colorTexto;
        this.puntos = puntos;
        this.teclaNumero = teclaNumero;
        this.teclaLetra = teclaLetra;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    public Color getColorBase() {
        return colorBase;
    }

    public Color getColorIluminado() {
        return colorIluminado;
    }

    public Color getColorTexto() {
        return colorTexto;
    }

    public int getPuntos() {
        return puntos;
    }

    public String getTeclaNumero() {
        return teclaNumero;
    }

    public String getTeclaLetra() {
        return teclaLetra;
    }

    /** Texto corto que se muestra dentro del botón, por ejemplo "1 / A". */
    public String getEtiquetaTeclas() {
        return teclaNumero + "  ·  " + teclaLetra;
    }

    public static ColorPastel porIndice(int indice) {
        ColorPastel[] valores = values();
        if (indice < 0 || indice >= valores.length) {
            throw new IllegalArgumentException("Índice de color fuera de rango: " + indice);
        }
        return valores[indice];
    }
}
