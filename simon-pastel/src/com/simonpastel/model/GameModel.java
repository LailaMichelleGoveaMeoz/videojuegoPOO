package com.simonpastel.model;

import java.util.Random;

/**
 * Máquina de estados y reglas de Simón Pastel. No conoce nada de Swing.
 */
public class GameModel {
    public enum EstadoJuego {
        MENU,
        DEMOSTRANDO,
        TURNO_JUGADOR,
        GAME_OVER
    }

    public enum ResultadoJugada {
        ACIERTO_PARCIAL,
        RONDA_COMPLETADA,
        FALLO,
        ENTRADA_INVALIDA
    }

    private static final int PASOS_INICIALES = 3;
    private static final int BONO_RONDA_BASE = 40;

    private final SecuenciaJuego secuencia;
    private final Random random;

    private EstadoJuego estado;
    private int puntaje;
    private int racha;
    private int mejorRacha;
    private int rondaActual;
    private int indiceEsperado;
    private int ultimoBono;

    public GameModel() {
        this(new Random());
    }

    public GameModel(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("El generador aleatorio no puede ser null.");
        }
        this.random = random;
        this.secuencia = new SecuenciaJuego();
        this.estado = EstadoJuego.MENU;
    }

    /** Reinicia todos los valores y prepara una partida nueva. */
    public void iniciarPartida() {
        secuencia.reiniciar();
        for (int i = 0; i < PASOS_INICIALES; i++) {
            secuencia.agregarPasoAleatorio(random);
        }

        puntaje = 0;
        racha = 0;
        mejorRacha = 0;
        rondaActual = 1;
        indiceEsperado = 0;
        ultimoBono = 0;
        estado = EstadoJuego.DEMOSTRANDO;
    }

    /** Deja el modelo listo para que el controlador reproduzca la secuencia. */
    public void prepararDemostracion() {
        if (estado == EstadoJuego.GAME_OVER) {
            return;
        }
        indiceEsperado = 0;
        estado = EstadoJuego.DEMOSTRANDO;
    }

    /** La demostración terminó: la jugadora ya puede pulsar los botones. */
    public void iniciarTurnoJugador() {
        if (estado == EstadoJuego.DEMOSTRANDO) {
            indiceEsperado = 0;
            estado = EstadoJuego.TURNO_JUGADOR;
        }
    }

    /**
     * Comprueba la entrada de la jugadora. La puntuación de cada acierto es
     * el valor base del color multiplicado por la ronda actual. Al completar
     * una ronda se suma un bono y se alarga la secuencia.
     */
    public ResultadoJugada verificarEntradaJugador(ColorPastel elegido) {
        if (estado != EstadoJuego.TURNO_JUGADOR || elegido == null) {
            return ResultadoJugada.ENTRADA_INVALIDA;
        }

        ColorPastel esperado = secuencia.obtenerPaso(indiceEsperado);
        if (elegido != esperado) {
            finalizarPartida();
            return ResultadoJugada.FALLO;
        }

        puntaje += elegido.getPuntos() * rondaActual;
        racha++;
        mejorRacha = Math.max(mejorRacha, racha);
        indiceEsperado++;

        if (indiceEsperado >= secuencia.longitud()) {
            ultimoBono = BONO_RONDA_BASE * rondaActual;
            puntaje += ultimoBono;
            rondaActual++;
            secuencia.agregarPasoAleatorio(random);
            indiceEsperado = 0;
            estado = EstadoJuego.DEMOSTRANDO;
            return ResultadoJugada.RONDA_COMPLETADA;
        }

        return ResultadoJugada.ACIERTO_PARCIAL;
    }

    public void finalizarPartida() {
        racha = 0;
        estado = EstadoJuego.GAME_OVER;
    }

    public void volverAlMenu() {
        estado = EstadoJuego.MENU;
        indiceEsperado = 0;
    }

    public EstadoJuego getEstado() {
        return estado;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public int getRacha() {
        return racha;
    }

    public int getMejorRacha() {
        return mejorRacha;
    }

    public int getRondaActual() {
        return rondaActual;
    }

    public int getIndiceEsperado() {
        return indiceEsperado;
    }

    /** Bono obtenido al completar la última ronda, para mostrarlo en la vista. */
    public int getUltimoBono() {
        return ultimoBono;
    }

    public int getLongitudSecuencia() {
        return secuencia.longitud();
    }

    public SecuenciaJuego getSecuencia() {
        return secuencia;
    }

    /** Color que toca repetir, o null si no es el turno de la jugadora. */
    public ColorPastel getColorEsperadoActual() {
        if (estado != EstadoJuego.TURNO_JUGADOR
                || indiceEsperado < 0
                || indiceEsperado >= secuencia.longitud()) {
            return null;
        }
        return secuencia.obtenerPaso(indiceEsperado);
    }
}
