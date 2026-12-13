package com.simonpastel.model;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Persiste el top 10 de puntajes en un archivo binario usando serialización Java.
 */
public class ScoreRepository {
    public static final int MAX_PUNTAJES = 10;

    private final Path archivo;

    public ScoreRepository() {
        this(Path.of("scores.dat"));
    }

    public ScoreRepository(Path archivo) {
        if (archivo == null) {
            throw new IllegalArgumentException("La ruta del archivo no puede ser null.");
        }
        this.archivo = archivo;
    }

    public Path getArchivo() {
        return archivo;
    }

    /**
     * Carga los puntajes guardados. Si el archivo no existe, está vacío o fue
     * dañado, devuelve una lista vacía en lugar de interrumpir el juego.
     */
    public List<ScoreEntry> cargar() {
        if (!Files.exists(archivo)) {
            return new ArrayList<>();
        }

        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivo))) {
            Object objeto = entrada.readObject();
            if (!(objeto instanceof List<?> listaLeida)) {
                return new ArrayList<>();
            }

            List<ScoreEntry> puntajes = new ArrayList<>();
            for (Object elemento : listaLeida) {
                if (elemento instanceof ScoreEntry entradaPuntaje) {
                    puntajes.add(entradaPuntaje);
                }
            }
            puntajes.sort(null);
            return limitarAlTop(puntajes);
        } catch (IOException | ClassNotFoundException | ClassCastException ex) {
            System.err.println("No se pudo leer " + archivo.toAbsolutePath()
                    + ". Se iniciará una tabla vacía. Detalle: " + ex.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Guarda el ranking ordenado y limitado a las 10 mejores entradas.
     * La escritura se hace primero en un archivo temporal y luego se reemplaza
     * el original para reducir el riesgo de dejar scores.dat a medias.
     */
    public void guardar(List<ScoreEntry> puntajes) throws IOException {
        List<ScoreEntry> ranking = puntajes == null
                ? new ArrayList<>()
                : new ArrayList<>(puntajes);
        ranking.sort(null);
        ranking = limitarAlTop(ranking);

        Path carpeta = archivo.toAbsolutePath().getParent();
        if (carpeta != null) {
            Files.createDirectories(carpeta);
        }

        Path temporal = archivo.resolveSibling(archivo.getFileName() + ".tmp");
        try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(temporal))) {
            salida.writeObject(new ArrayList<>(ranking));
        }

        try {
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException ex) {
            // En algunos sistemas (por ejemplo Windows) un reemplazo atómico
            // sobre un archivo existente puede no estar permitido.
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * Añade una entrada, guarda el top 10 y devuelve true si la entrada
     * realmente quedó dentro del ranking.
     */
    public boolean agregar(ScoreEntry entrada) throws IOException {
        if (entrada == null) {
            throw new IllegalArgumentException("La entrada no puede ser null.");
        }

        List<ScoreEntry> ranking = cargar();
        ranking.add(entrada);
        ranking.sort(null);
        ranking = limitarAlTop(ranking);

        boolean quedoEnElTop = ranking.stream().anyMatch(e -> e == entrada);
        guardar(ranking);
        return quedoEnElTop;
    }

    /** Indica si un puntaje tiene opción de entrar al top 10. */
    public boolean califica(int puntos) {
        List<ScoreEntry> ranking = cargar();
        if (ranking.size() < MAX_PUNTAJES) {
            return true;
        }
        return puntos >= ranking.get(ranking.size() - 1).getPuntos();
    }

    public int mejorPuntaje() {
        return cargar().stream().mapToInt(ScoreEntry::getPuntos).max().orElse(0);
    }

    private List<ScoreEntry> limitarAlTop(List<ScoreEntry> puntajes) {
        if (puntajes.size() <= MAX_PUNTAJES) {
            return puntajes;
        }
        return new ArrayList<>(puntajes.subList(0, MAX_PUNTAJES));
    }
}
