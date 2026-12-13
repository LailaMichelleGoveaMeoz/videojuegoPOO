package com.simonpastel.controller;

import com.simonpastel.model.ColorPastel;
import com.simonpastel.model.GameModel;
import com.simonpastel.model.ScoreEntry;
import com.simonpastel.model.ScoreRepository;
import com.simonpastel.view.GamePanel;
import com.simonpastel.view.MainFrame;
import com.simonpastel.view.PastelTheme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Coordina el modelo, la vista y los temporizadores. Toda la interacción
 * ocurre en el Event Dispatch Thread de Swing.
 */
public class GameController {
    private static final int RETARDO_INICIAL_DEMO_MS = 700;
    private static final int PAUSA_ENTRE_RONDAS_MS = 1000;

    private final GameModel modelo;
    private final ScoreRepository repositorio;
    private final MainFrame vista;

    private Timer timerDemo;
    private Timer timerTransicion;

    public GameController(GameModel modelo, ScoreRepository repositorio, MainFrame vista) {
        if (modelo == null || repositorio == null || vista == null) {
            throw new IllegalArgumentException("El controlador necesita modelo, repositorio y vista.");
        }
        this.modelo = modelo;
        this.repositorio = repositorio;
        this.vista = vista;
        conectarEventos();
    }

    private void conectarEventos() {
        vista.getMainMenuPanel().setOnJugar(this::nuevaPartida);
        vista.getMainMenuPanel().setOnPuntajes(this::mostrarPuntajes);
        vista.getMainMenuPanel().setOnSalir(this::salir);

        vista.getGamePanel().setOnColor(this::entradaJugadora);
        vista.getGamePanel().setOnMenu(this::volverAlMenu);
        vista.getGamePanel().setOnReiniciar(this::nuevaPartida);

        vista.getScoreboardPanel().setOnVolver(this::volverAlMenu);
        vista.getScoreboardPanel().setOnJugar(this::nuevaPartida);
    }

    public void iniciar() {
        detenerTimers();
        modelo.volverAlMenu();
        vista.actualizarMejorPuntajeMenu(repositorio.mejorPuntaje());
        vista.mostrarMenu();
    }

    private void nuevaPartida() {
        detenerTimers();
        modelo.iniciarPartida();

        GamePanel panel = vista.getGamePanel();
        panel.reiniciarVista();
        panel.setControlesHabilitados(false);
        vista.mostrarJuego();
        actualizarMarcador();
        panel.mensajeEstado("Observa la secuencia...", PastelTheme.TEXTO_SUAVE);
        panel.mostrarTextoProgreso("Ronda 1 · " + modelo.getLongitudSecuencia()
                + " colores por recordar");
        iniciarDemostracion();
    }

    /**
     * Reproduce la secuencia con UN solo Timer reutilizado y controlado.
     * Cada vez que se inicia una demo se detiene el anterior, evitando que dos
     * secuencias se iluminen al mismo tiempo.
     */
    private void iniciarDemostracion() {
        if (modelo.getEstado() != GameModel.EstadoJuego.DEMOSTRANDO) {
            return;
        }
        detenerTimers();
        modelo.prepararDemostracion();

        GamePanel panel = vista.getGamePanel();
        panel.apagarTodos();
        panel.setControlesHabilitados(false);
        actualizarMarcador();

        int longitud = modelo.getLongitudSecuencia();
        int ronda = modelo.getRondaActual();
        int duracionEncendido = Math.max(320, 500 - (ronda - 1) * 20);
        int duracionApagado = Math.max(150, 240 - (ronda - 1) * 10);

        panel.mensajeEstado("Observa con atención...", PastelTheme.TEXTO_SUAVE);
        panel.mostrarTextoProgreso("Ronda " + ronda + " · " + longitud + " colores");

        final int[] indice = {0};
        final boolean[] encendido = {false};
        final ColorPastel[] colorActual = {null};

        Timer nuevoTimer = new Timer(duracionEncendido, e -> {
            if (timerDemo != e.getSource()) {
                return;
            }

            if (!encendido[0]) {
                if (indice[0] >= longitud) {
                    detenerTimerDemo();
                    comenzarTurnoJugadora();
                    return;
                }
                colorActual[0] = modelo.getSecuencia().obtenerPaso(indice[0]);
                panel.iluminar(colorActual[0], true);
                encendido[0] = true;
                ((Timer) e.getSource()).setDelay(duracionEncendido);
            } else {
                if (colorActual[0] != null) {
                    panel.iluminar(colorActual[0], false);
                }
                encendido[0] = false;
                indice[0]++;

                if (indice[0] >= longitud) {
                    detenerTimerDemo();
                    comenzarTurnoJugadora();
                } else {
                    ((Timer) e.getSource()).setDelay(duracionApagado);
                }
            }
        });

        nuevoTimer.setInitialDelay(RETARDO_INICIAL_DEMO_MS);
        nuevoTimer.setCoalesce(true);
        timerDemo = nuevoTimer;
        nuevoTimer.start();
    }

    private void comenzarTurnoJugadora() {
        if (modelo.getEstado() != GameModel.EstadoJuego.DEMOSTRANDO) {
            return;
        }
        modelo.iniciarTurnoJugador();

        GamePanel panel = vista.getGamePanel();
        panel.apagarTodos();
        panel.setControlesHabilitados(true);
        panel.mensajeEstado("¡Tu turno! Repite la secuencia", PastelTheme.TEXTO);
        panel.mostrarTextoProgreso("Ronda " + modelo.getRondaActual() + " · "
                + modelo.getLongitudSecuencia() + " colores · ¡adelante!");
        actualizarMarcador();
    }

    private void entradaJugadora(ColorPastel color) {
        if (modelo.getEstado() != GameModel.EstadoJuego.TURNO_JUGADOR) {
            return;
        }

        ColorPastel esperado = modelo.getColorEsperadoActual();
        GameModel.ResultadoJugada resultado = modelo.verificarEntradaJugador(color);
        GamePanel panel = vista.getGamePanel();

        switch (resultado) {
            case ACIERTO_PARCIAL -> {
                panel.destacarEntrada(color);
                actualizarMarcador();
                panel.mostrarProgreso(modelo.getIndiceEsperado(),
                        modelo.getLongitudSecuencia());
                boolean casi = modelo.getIndiceEsperado() == modelo.getLongitudSecuencia() - 1;
                panel.mensajeEstado(casi ? "¡Casi lo tienes! Un color más" : "¡Bien! Sigue así",
                        PastelTheme.EXITO);
            }
            case RONDA_COMPLETADA -> {
                panel.destacarEntrada(color);
                panel.setControlesHabilitados(false);
                actualizarMarcador();
                panel.mensajeEstado("¡Ronda completada!  +" + modelo.getUltimoBono() + " pts",
                        PastelTheme.EXITO);
                panel.mostrarTextoProgreso("La secuencia crece... prepárate para la ronda "
                        + modelo.getRondaActual());
                programarSiguienteDemostracion();
            }
            case FALLO -> {
                panel.setControlesHabilitados(false);
                actualizarMarcador();
                String nombreEsperado = esperado == null
                        ? "otro color" : esperado.getNombreVisible();
                panel.mensajeEstado("¡Ups! La secuencia se cortó. Era " + nombreEsperado,
                        PastelTheme.ERROR);
                panel.mostrarTextoProgreso("Ronda " + modelo.getRondaActual()
                        + " · puntaje final " + modelo.getPuntaje());
                SwingUtilities.invokeLater(() -> manejarFinDePartida(esperado));
            }
            case ENTRADA_INVALIDA -> {
                // Los clics y las teclas fuera de turno se ignoran silenciosamente.
            }
        }
    }

    private void programarSiguienteDemostracion() {
        if (timerTransicion != null) {
            timerTransicion.stop();
        }

        Timer nuevoTimer = new Timer(PAUSA_ENTRE_RONDAS_MS, e -> {
            if (timerTransicion == e.getSource()) {
                timerTransicion.stop();
                timerTransicion = null;
            }
            if (modelo.getEstado() == GameModel.EstadoJuego.DEMOSTRANDO) {
                iniciarDemostracion();
            }
        });
        nuevoTimer.setRepeats(false);
        timerTransicion = nuevoTimer;
        nuevoTimer.start();
    }

    private void manejarFinDePartida(ColorPastel esperado) {
        if (modelo.getEstado() != GameModel.EstadoJuego.GAME_OVER) {
            return;
        }
        detenerTimers();

        int puntos = modelo.getPuntaje();
        int ronda = modelo.getRondaActual();
        int mejorRacha = modelo.getMejorRacha();

        boolean califica = repositorio.califica(puntos);
        String nombre = null;
        boolean guardado = false;
        String errorGuardado = null;

        if (califica) {
            nombre = pedirNombre(puntos);
            if (nombre != null) {
                try {
                    guardado = repositorio.agregar(
                            new ScoreEntry(nombre, puntos, ronda, mejorRacha));
                    if (!guardado) {
                        errorGuardado = "El puntaje no alcanzó a entrar en el top 10.";
                    }
                } catch (IOException ex) {
                    errorGuardado = "No se pudo escribir scores.dat: " + ex.getMessage();
                }
            }
        }

        actualizarRanking();
        vista.actualizarMejorPuntajeMenu(repositorio.mejorPuntaje());

        JPanel resumen = new JPanel();
        resumen.setOpaque(false);
        resumen.setLayout(new BoxLayout(resumen, BoxLayout.Y_AXIS));
        resumen.setBorder(BorderFactory.createEmptyBorder(6, 16, 4, 16));
        resumen.setPreferredSize(new Dimension(360, 190));

        JLabel titulo = new JLabel("Fin de la partida", SwingConstants.CENTER);
        titulo.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        titulo.setFont(PastelTheme.fuente(Font.BOLD, 22f));
        titulo.setForeground(PastelTheme.TEXTO);
        resumen.add(titulo);
        resumen.add(Box.createVerticalStrut(14));

        JLabel puntosLabel = new JLabel(puntos + " puntos", SwingConstants.CENTER);
        puntosLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        puntosLabel.setFont(PastelTheme.fuente(Font.BOLD, 30f));
        puntosLabel.setForeground(PastelTheme.ROSA_FUERTE);
        resumen.add(puntosLabel);
        resumen.add(Box.createVerticalStrut(6));

        JLabel detalles = new JLabel("Ronda " + ronda + "  ·  Mejor racha " + mejorRacha,
                SwingConstants.CENTER);
        detalles.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        detalles.setFont(PastelTheme.fuente(Font.PLAIN, 14f));
        detalles.setForeground(PastelTheme.TEXTO_SUAVE);
        resumen.add(detalles);

        if (esperado != null) {
            JLabel pista = new JLabel("El color que tocaba era " + esperado.getNombreVisible(),
                    SwingConstants.CENTER);
            pista.setAlignmentX(JLabel.CENTER_ALIGNMENT);
            pista.setFont(PastelTheme.fuente(Font.PLAIN, 12f));
            pista.setForeground(PastelTheme.TEXTO_SUAVE);
            resumen.add(Box.createVerticalStrut(8));
            resumen.add(pista);
        }

        resumen.add(Box.createVerticalStrut(12));
        JLabel guardadoLabel = new JLabel();
        guardadoLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        guardadoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        guardadoLabel.setFont(PastelTheme.fuente(Font.BOLD, 13f));
        if (guardado) {
            guardadoLabel.setText("Guardado en el top 10 como " + nombre);
            guardadoLabel.setForeground(PastelTheme.EXITO);
        } else if (errorGuardado != null) {
            guardadoLabel.setText(errorGuardado);
            guardadoLabel.setForeground(PastelTheme.ERROR);
        } else if (califica) {
            guardadoLabel.setText("Puntaje no guardado.");
            guardadoLabel.setForeground(PastelTheme.TEXTO_SUAVE);
        } else {
            guardadoLabel.setText("El top 10 sigue esperando tu mejor racha.");
            guardadoLabel.setForeground(PastelTheme.TEXTO_SUAVE);
        }
        resumen.add(guardadoLabel);

        Object[] opciones = {"Jugar otra vez", "Ver Top 10", "Menú"};
        int eleccion = JOptionPane.showOptionDialog(
                vista,
                resumen,
                "Simón Pastel · Fin del juego",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                opciones,
                opciones[0]);

        if (eleccion == 0) {
            nuevaPartida();
        } else if (eleccion == 1) {
            mostrarPuntajes();
        } else {
            volverAlMenu();
        }
    }

    private String pedirNombre(int puntos) {
        JTextField campo = new JTextField(16);
        campo.setFont(PastelTheme.fuente(Font.PLAIN, 16f));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PastelTheme.BORDE, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(4, 8, 2, 8));

        JLabel mensaje = new JLabel("<html>¡Entraste al top 10 con <b>" + puntos
                + " puntos</b>!<br>Escribe tu nombre (máximo 18 caracteres):</html>");
        mensaje.setFont(PastelTheme.fuente(Font.PLAIN, 14f));
        mensaje.setForeground(PastelTheme.TEXTO);
        panel.add(mensaje, BorderLayout.NORTH);
        panel.add(campo, BorderLayout.CENTER);

        SwingUtilities.invokeLater(campo::requestFocusInWindow);

        while (true) {
            int opcion = JOptionPane.showConfirmDialog(
                    vista,
                    panel,
                    "¡Nuevo récord pastel!",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (opcion != JOptionPane.OK_OPTION) {
                return null;
            }

            String nombre = campo.getText() == null ? "" : campo.getText().trim();
            if (!nombre.isEmpty()) {
                if (nombre.length() > 18) {
                    nombre = nombre.substring(0, 18).trim();
                }
                return nombre.isEmpty() ? null : nombre;
            }

            JOptionPane.showMessageDialog(vista,
                    "Escribe un nombre para guardar tu puntaje.",
                    "Nombre vacío",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void actualizarMarcador() {
        vista.getGamePanel().actualizarMarcador(
                modelo.getPuntaje(),
                modelo.getRondaActual(),
                modelo.getRacha(),
                modelo.getMejorRacha());
    }

    private void actualizarRanking() {
        vista.getScoreboardPanel().actualizarPuntajes(repositorio.cargar());
    }

    private void mostrarPuntajes() {
        detenerTimers();
        modelo.volverAlMenu();
        vista.getGamePanel().setControlesHabilitados(false);
        actualizarRanking();
        vista.actualizarMejorPuntajeMenu(repositorio.mejorPuntaje());
        vista.mostrarPuntajes();
    }

    private void volverAlMenu() {
        detenerTimers();
        modelo.volverAlMenu();
        vista.getGamePanel().setControlesHabilitados(false);
        vista.actualizarMejorPuntajeMenu(repositorio.mejorPuntaje());
        vista.mostrarMenu();
    }

    private void salir() {
        detenerTimers();
        vista.dispose();
        System.exit(0);
    }

    private void detenerTimerDemo() {
        if (timerDemo != null) {
            timerDemo.stop();
            timerDemo = null;
        }
    }

    /**
     * Punto único de parada de temporizadores. Se invoca al iniciar partida,
     * volver al menú, abrir el ranking, salir o terminar la partida.
     */
    private void detenerTimers() {
        detenerTimerDemo();
        if (timerTransicion != null) {
            timerTransicion.stop();
            timerTransicion = null;
        }
        vista.getGamePanel().apagarTodos();
    }
}
