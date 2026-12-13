package com.simonpastel.view;

import com.simonpastel.model.ColorPastel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

/**
 * Vista principal de la partida: marcador, estado y los cuatro botones pastel.
 */
public class GamePanel extends FondoPastel {
    private final Map<ColorPastel, BotonPastel> botones = new EnumMap<>(ColorPastel.class);
    private final JLabel puntajeValor;
    private final JLabel rondaValor;
    private final JLabel rachaValor;
    private final JLabel mejorRachaValor;
    private final JLabel estadoLabel;
    private final JLabel progresoLabel;
    private Consumer<ColorPastel> onColor;
    private Runnable onMenu;
    private Runnable onReiniciar;

    public GamePanel() {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(22, 30, 18, 30));

        add(crearCabecera(), BorderLayout.NORTH);

        JPanel contenido = new JPanel(new BorderLayout(0, 10));
        contenido.setOpaque(false);
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel zonaSuperior = new JPanel();
        zonaSuperior.setOpaque(false);
        zonaSuperior.setLayout(new BoxLayout(zonaSuperior, BoxLayout.Y_AXIS));

        JPanel filaEstadisticas = new JPanel(new GridLayout(1, 4, 14, 0));
        filaEstadisticas.setOpaque(false);
        filaEstadisticas.setAlignmentX(Component.CENTER_ALIGNMENT);
        filaEstadisticas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        filaEstadisticas.setPreferredSize(new Dimension(900, 90));
        rondaValor = crearEstadistica(filaEstadisticas, "RONDA", PastelTheme.LAVANDA_FUERTE);
        puntajeValor = crearEstadistica(filaEstadisticas, "PUNTAJE", PastelTheme.ROSA_FUERTE);
        rachaValor = crearEstadistica(filaEstadisticas, "RACHA", PastelTheme.MENTA_FUERTE);
        mejorRachaValor = crearEstadistica(filaEstadisticas, "MEJOR RACHA",
                PastelTheme.MANTEQUILLA_FUERTE);
        zonaSuperior.add(filaEstadisticas);
        zonaSuperior.add(Box.createVerticalStrut(12));

        TarjetaPastel panelEstado = new TarjetaPastel(new BorderLayout(0, 2));
        panelEstado.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        panelEstado.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelEstado.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
        panelEstado.setPreferredSize(new Dimension(900, 78));

        estadoLabel = new JLabel("Observa la secuencia...", SwingConstants.CENTER);
        estadoLabel.setFont(PastelTheme.fuente(Font.BOLD, 19f));
        estadoLabel.setForeground(PastelTheme.TEXTO_SUAVE);
        progresoLabel = new JLabel("La partida está por comenzar", SwingConstants.CENTER);
        progresoLabel.setFont(PastelTheme.fuente(Font.PLAIN, 12f));
        progresoLabel.setForeground(PastelTheme.TEXTO_SUAVE);
        panelEstado.add(estadoLabel, BorderLayout.CENTER);
        panelEstado.add(progresoLabel, BorderLayout.SOUTH);
        zonaSuperior.add(panelEstado);

        contenido.add(zonaSuperior, BorderLayout.NORTH);

        JPanel zonaJuego = new JPanel(new GridBagLayout());
        zonaJuego.setOpaque(false);
        JPanel cuadricula = new JPanel(new GridLayout(2, 2, 18, 16));
        cuadricula.setOpaque(false);
        cuadricula.setPreferredSize(new Dimension(630, 310));
        cuadricula.setMinimumSize(new Dimension(420, 230));

        for (ColorPastel color : ColorPastel.values()) {
            BotonPastel boton = new BotonPastel(color);
            boton.addActionListener(e -> {
                if (onColor != null) {
                    onColor.accept(color);
                }
            });
            botones.put(color, boton);
            cuadricula.add(boton);
        }

        zonaJuego.add(cuadricula);
        contenido.add(zonaJuego, BorderLayout.CENTER);

        JLabel pistaTeclas = new JLabel(
                "Haz clic en un color o usa las teclas  1 – 4  ·  A – S – D – F",
                SwingConstants.CENTER);
        pistaTeclas.setFont(PastelTheme.fuente(Font.PLAIN, 12f));
        pistaTeclas.setForeground(PastelTheme.TEXTO_SUAVE);
        pistaTeclas.setBorder(BorderFactory.createEmptyBorder(9, 0, 0, 0));
        contenido.add(pistaTeclas, BorderLayout.SOUTH);

        add(contenido, BorderLayout.CENTER);
        configurarAtajos();
        setControlesHabilitados(false);
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        izquierda.setOpaque(false);
        BotonRedondeado menu = new BotonRedondeado("Menú", PastelTheme.TARJETA,
                PastelTheme.mezclar(PastelTheme.TARJETA, PastelTheme.LAVANDA_FUERTE, 0.12f),
                PastelTheme.TEXTO, true, 17);
        menu.setFont(PastelTheme.fuente(Font.BOLD, 13f));
        menu.setPreferredSize(new Dimension(104, 40));
        menu.setToolTipText("Volver al menú principal");
        menu.addActionListener(e -> {
            if (onMenu != null) {
                onMenu.run();
            }
        });
        izquierda.add(menu);

        JPanel marca = new JPanel();
        marca.setOpaque(false);
        marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("Simón Pastel", SwingConstants.CENTER);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setFont(PastelTheme.fuenteTitulo(27f));
        titulo.setForeground(PastelTheme.TEXTO);
        JLabel subtitulo = new JLabel("Repite la secuencia sin perder el ritmo",
                SwingConstants.CENTER);
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitulo.setFont(PastelTheme.fuente(Font.PLAIN, 11f));
        subtitulo.setForeground(PastelTheme.TEXTO_SUAVE);
        marca.add(titulo);
        marca.add(subtitulo);
        cabecera.add(izquierda, BorderLayout.WEST);
        cabecera.add(marca, BorderLayout.CENTER);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        derecha.setOpaque(false);
        BotonRedondeado reiniciar = new BotonRedondeado("Reiniciar",
                PastelTheme.MANTEQUILLA_FUERTE,
                PastelTheme.mezclar(PastelTheme.MANTEQUILLA_FUERTE, Color.WHITE, 0.18f),
                new Color(0x54, 0x40, 0x10), false, 17);
        reiniciar.setFont(PastelTheme.fuente(Font.BOLD, 13f));
        reiniciar.setPreferredSize(new Dimension(120, 40));
        reiniciar.setToolTipText("Empezar una partida nueva");
        reiniciar.addActionListener(e -> {
            if (onReiniciar != null) {
                onReiniciar.run();
            }
        });
        derecha.add(reiniciar);
        cabecera.add(derecha, BorderLayout.EAST);
        return cabecera;
    }

    private JLabel crearEstadistica(JPanel fila, String titulo, Color acento) {
        TarjetaPastel tarjeta = new TarjetaPastel(null, PastelTheme.TARJETA, acento, 20);
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(10, 14, 8, 14));

        JLabel labelTitulo = new JLabel(titulo);
        labelTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        labelTitulo.setFont(PastelTheme.fuente(Font.BOLD, 10f));
        labelTitulo.setForeground(acento);

        JLabel valor = new JLabel("0", SwingConstants.CENTER);
        valor.setAlignmentX(Component.CENTER_ALIGNMENT);
        valor.setFont(PastelTheme.fuente(Font.BOLD, 25f));
        valor.setForeground(PastelTheme.TEXTO);

        tarjeta.add(labelTitulo);
        tarjeta.add(Box.createVerticalStrut(2));
        tarjeta.add(valor);
        fila.add(tarjeta);
        return valor;
    }

    private void configurarAtajos() {
        int[] numeros = {KeyEvent.VK_1, KeyEvent.VK_2, KeyEvent.VK_3, KeyEvent.VK_4};
        int[] tecladoNumerico = {KeyEvent.VK_NUMPAD1, KeyEvent.VK_NUMPAD2,
                KeyEvent.VK_NUMPAD3, KeyEvent.VK_NUMPAD4};
        int[] letras = {KeyEvent.VK_A, KeyEvent.VK_S, KeyEvent.VK_D, KeyEvent.VK_F};
        ColorPastel[] colores = ColorPastel.values();

        for (int i = 0; i < colores.length; i++) {
            ColorPastel color = colores[i];
            String accion = "colorPastel" + i;
            getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(numeros[i], 0), accion);
            getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(tecladoNumerico[i], 0), accion);
            getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(letras[i], 0), accion);
            getActionMap().put(accion, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (onColor != null) {
                        onColor.accept(color);
                    }
                }
            });
        }
    }

    public void setOnColor(Consumer<ColorPastel> onColor) {
        this.onColor = onColor;
    }

    public void setOnMenu(Runnable onMenu) {
        this.onMenu = onMenu;
    }

    public void setOnReiniciar(Runnable onReiniciar) {
        this.onReiniciar = onReiniciar;
    }

    public void reiniciarVista() {
        actualizarMarcador(0, 1, 0, 0);
        mensajeEstado("Observa la secuencia...", PastelTheme.TEXTO_SUAVE);
        progresoLabel.setText("La partida está por comenzar");
        apagarTodos();
        setControlesHabilitados(false);
    }

    public void actualizarMarcador(int puntaje, int ronda, int racha, int mejorRacha) {
        puntajeValor.setText(String.valueOf(puntaje));
        rondaValor.setText(String.valueOf(ronda));
        rachaValor.setText(String.valueOf(racha));
        mejorRachaValor.setText(String.valueOf(mejorRacha));
    }

    public void mensajeEstado(String mensaje, Color color) {
        estadoLabel.setText(mensaje);
        estadoLabel.setForeground(color);
    }

    public void mostrarProgreso(int paso, int total) {
        if (total <= 0) {
            progresoLabel.setText(" ");
        } else {
            progresoLabel.setText("Paso " + Math.min(paso, total) + " de " + total);
        }
    }

    public void mostrarTextoProgreso(String texto) {
        progresoLabel.setText(texto);
    }

    public void setControlesHabilitados(boolean habilitados) {
        for (BotonPastel boton : botones.values()) {
            boton.setEnabled(habilitados);
        }
    }

    public void iluminar(ColorPastel color, boolean encendido) {
        BotonPastel boton = botones.get(color);
        if (boton != null) {
            boton.iluminar(encendido);
        }
    }

    public void apagarTodos() {
        for (BotonPastel boton : botones.values()) {
            boton.cancelarEfectos();
        }
    }

    public void destacarEntrada(ColorPastel color) {
        BotonPastel boton = botones.get(color);
        if (boton != null) {
            boton.destellar(150);
        }
    }

    public void enfocarPanel() {
        requestFocusInWindow();
    }
}
