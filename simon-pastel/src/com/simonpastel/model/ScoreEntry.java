package com.simonpastel.model;

import java.io.Serial;
import java.io.Serializable;

/**
 * Una entrada de la tabla de puntajes. Es serializable para poder guardarse
 * directamente dentro de scores.dat.
 */
public class ScoreEntry implements Serializable, Comparable<ScoreEntry> {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String nombre;
    private final int puntos;
    private final int rondaAlcanzada;
    private final int mejorRacha;
    private final long fechaMillis;

    public ScoreEntry(String nombre, int puntos, int rondaAlcanzada, int mejorRacha) {
        this(nombre, puntos, rondaAlcanzada, mejorRacha, System.currentTimeMillis());
    }

    public ScoreEntry(String nombre, int puntos, int rondaAlcanzada,
                      int mejorRacha, long fechaMillis) {
        String nombreLimpio = nombre == null ? "" : nombre.trim();
        if (nombreLimpio.isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        if (puntos < 0 || rondaAlcanzada < 0 || mejorRacha < 0) {
            throw new IllegalArgumentException("Los valores del puntaje no pueden ser negativos.");
        }
        this.nombre = nombreLimpio;
        this.puntos = puntos;
        this.rondaAlcanzada = rondaAlcanzada;
        this.mejorRacha = mejorRacha;
        this.fechaMillis = fechaMillis;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPuntos() {
        return puntos;
    }

    public int getRondaAlcanzada() {
        return rondaAlcanzada;
    }

    public int getMejorRacha() {
        return mejorRacha;
    }

    public long getFechaMillis() {
        return fechaMillis;
    }

    @Override
    public int compareTo(ScoreEntry otro) {
        int porPuntos = Integer.compare(otro.puntos, this.puntos);
        if (porPuntos != 0) {
            return porPuntos;
        }
        int porRonda = Integer.compare(otro.rondaAlcanzada, this.rondaAlcanzada);
        if (porRonda != 0) {
            return porRonda;
        }
        int porRacha = Integer.compare(otro.mejorRacha, this.mejorRacha);
        if (porRacha != 0) {
            return porRacha;
        }
        return Long.compare(this.fechaMillis, otro.fechaMillis);
    }

    @Override
    public String toString() {
        return nombre + " - " + puntos + " pts (ronda " + rondaAlcanzada + ")";
    }
}
