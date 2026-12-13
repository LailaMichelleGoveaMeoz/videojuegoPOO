package com.simonpastel.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Encapsula la secuencia de colores que la jugadora debe memorizar.
 */
public class SecuenciaJuego {
    private final List<ColorPastel> pasos = new ArrayList<>();

    public void reiniciar() {
        pasos.clear();
    }

    /**
     * Añade un color aleatorio. Se evita repetir el color inmediatamente anterior
     * para que la secuencia resulte más clara y entretenida.
     */
    public void agregarPasoAleatorio(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("El generador aleatorio no puede ser null.");
        }

        ColorPastel[] colores = ColorPastel.values();
        ColorPastel nuevo;
        ColorPastel ultimo = pasos.isEmpty() ? null : pasos.get(pasos.size() - 1);

        do {
            nuevo = colores[random.nextInt(colores.length)];
        } while (ultimo == nuevo);

        pasos.add(nuevo);
    }

    public ColorPastel obtenerPaso(int indice) {
        if (indice < 0 || indice >= pasos.size()) {
            throw new IndexOutOfBoundsException("Paso de secuencia fuera de rango: " + indice);
        }
        return pasos.get(indice);
    }

    public int longitud() {
        return pasos.size();
    }

    public List<ColorPastel> copia() {
        return Collections.unmodifiableList(new ArrayList<>(pasos));
    }
}
