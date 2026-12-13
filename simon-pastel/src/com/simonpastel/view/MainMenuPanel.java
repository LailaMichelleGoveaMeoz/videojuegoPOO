package com.simonpastel.view;

import com.simonpastel.model.ColorPastel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Pantalla inicial con acceso a la partida, al ranking y a la salida.
 */
public class MainMenuPanel extends FondoPastel {
    private final JLabel mejorPuntajeLabel;
    private Runnable onJugar;
    private Runnable onPuntajes;
    private Runnable onSalir;

    public MainMenuPanel() {
        super(new GridBagLayout());
        setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 40, 28, 40));

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));

        JLabel etiqueta = new JLabel("ARCADE DE MEMORIA");
        etiqueta.setAlignmentX(Component.CENTER_ALIGNMENT);
        etiqueta.setFont(PastelTheme.fuente(Font.BOLD, 13f));
        etiqueta.setForeground(PastelTheme.LAVANDA_FUERTE);
        contenido.add(etiqueta);
        contenido.add(Box.createVerticalStrut(8));

        JLabel titulo = new JLabel("Simón Pastel");
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setFont(PastelTheme.fuenteTitulo(64f));
        titulo.setForeground(PastelTheme.TEXTO);
        contenido.add(titulo);
        contenido.add(Box.createVerticalStrut(4));

        JLabel subtitulo = new JLabel("Memoria dulce, cuatro colores y una racha que cuidar.");
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitulo.setFont(PastelTheme.fuente(Font.PLAIN, 17f));
        subtitulo.setForeground(PastelTheme.TEXTO_SUAVE);
        contenido.add(subtitulo);
        contenido.add(Box.createVerticalStrut(18));

        PaletaDecorativa paleta = new PaletaDecorativa();
        paleta.setAlignmentX(Component.CENTER_ALIGNMENT);
        paleta.setPreferredSize(new Dimension(310, 76));
        paleta.setMaximumSize(new Dimension(310, 76));
        contenido.add(paleta);
        contenido.add(Box.createVerticalStrut(20));

        TarjetaPastel record = new TarjetaPastel(new FlowLayout(FlowLayout.CENTER, 8, 9));
        record.setAlignmentX(Component.CENTER_ALIGNMENT);
        record.setMaximumSize(new Dimension(350, 52));
        record.setPreferredSize(new Dimension(350, 52));
        JLabel estrella = new JLabel("●");
        estrella.setFont(PastelTheme.fuente(Font.BOLD, 14f));
        estrella.setForeground(PastelTheme.MANTEQUILLA_FUERTE);
        record.add(estrella);
        JLabel recordTexto = new JLabel("Mejor puntaje:");
        recordTexto.setFont(PastelTheme.fuente(Font.PLAIN, 14f));
        recordTexto.setForeground(PastelTheme.TEXTO_SUAVE);
        record.add(recordTexto);
        mejorPuntajeLabel = new JLabel("0 pts");
        mejorPuntajeLabel.setFont(PastelTheme.fuente(Font.BOLD, 16f));
        mejorPuntajeLabel.setForeground(PastelTheme.TEXTO);
        record.add(mejorPuntajeLabel);
        contenido.add(record);
        contenido.add(Box.createVerticalStrut(24));

        BotonRedondeado jugar = new BotonRedondeado("Jugar", PastelTheme.ROSA_FUERTE,
                Color.WHITE);
        jugar.setFont(PastelTheme.fuente(Font.BOLD, 18f));
        jugar.setAlignmentX(Component.CENTER_ALIGNMENT);
        jugar.setMaximumSize(new Dimension(310, 56));
        jugar.setPreferredSize(new Dimension(310, 56));
        jugar.setToolTipText("Empezar una partida nueva");
        jugar.addActionListener(e -> {
            if (onJugar != null) {
                onJugar.run();
            }
        });
        contenido.add(jugar);
        contenido.add(Box.createVerticalStrut(12));

        BotonRedondeado puntajes = new BotonRedondeado("Top Scores",
                PastelTheme.TARJETA,
                PastelTheme.mezclar(PastelTheme.TARJETA, PastelTheme.LAVANDA_FUERTE, 0.12f),
                PastelTheme.TEXTO, true, 20);
        puntajes.setFont(PastelTheme.fuente(Font.BOLD, 16f));
        puntajes.setAlignmentX(Component.CENTER_ALIGNMENT);
        puntajes.setMaximumSize(new Dimension(310, 50));
        puntajes.setPreferredSize(new Dimension(310, 50));
        puntajes.addActionListener(e -> {
            if (onPuntajes != null) {
                onPuntajes.run();
            }
        });
        contenido.add(puntajes);
        contenido.add(Box.createVerticalStrut(10));

        BotonRedondeado salir = new BotonRedondeado("Salir",
                PastelTheme.TARJETA,
                PastelTheme.mezclar(PastelTheme.TARJETA, PastelTheme.ERROR, 0.10f),
                PastelTheme.ERROR, true, 20);
        salir.setFont(PastelTheme.fuente(Font.PLAIN, 14f));
        salir.setAlignmentX(Component.CENTER_ALIGNMENT);
        salir.setMaximumSize(new Dimension(310, 42));
        salir.setPreferredSize(new Dimension(310, 42));
        salir.addActionListener(e -> {
            if (onSalir != null) {
                onSalir.run();
            }
        });
        contenido.add(salir);

        contenido.add(Box.createVerticalStrut(24));
        JLabel pie = new JLabel("4 colores  ·  teclado o ratón  ·  top 10 persistente",
                SwingConstants.CENTER);
        pie.setAlignmentX(Component.CENTER_ALIGNMENT);
        pie.setFont(PastelTheme.fuente(Font.PLAIN, 12f));
        pie.setForeground(PastelTheme.TEXTO_SUAVE);
        contenido.add(pie);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 0, 0);
        add(contenido, gbc);
    }

    public void setOnJugar(Runnable onJugar) {
        this.onJugar = onJugar;
    }

    public void setOnPuntajes(Runnable onPuntajes) {
        this.onPuntajes = onPuntajes;
    }

    public void setOnSalir(Runnable onSalir) {
        this.onSalir = onSalir;
    }

    public void setMejorPuntaje(int puntos) {
        mejorPuntajeLabel.setText(puntos + " pts");
    }

    /** Cuatro círculos pastel que recuerdan los botones del juego. */
    private static final class PaletaDecorativa extends JComponent {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                PastelTheme.preparar(g2);
                int diametro = 58;
                int separacion = 26;
                int total = diametro + separacion * 3;
                int inicioX = (getWidth() - total) / 2;
                int y = (getHeight() - diametro) / 2;
                ColorPastel[] colores = ColorPastel.values();

                for (int i = 0; i < colores.length; i++) {
                    int x = inicioX + i * separacion;
                    g2.setColor(PastelTheme.conAlfa(PastelTheme.TEXTO, 20));
                    g2.fillOval(x + 2, y + 4, diametro, diametro);
                    g2.setColor(colores[i].getColorBase());
                    g2.fillOval(x, y, diametro, diametro);
                    g2.setColor(PastelTheme.conAlfa(Color.WHITE, 190));
                    g2.drawOval(x, y, diametro, diametro);
                    g2.setColor(PastelTheme.conAlfa(colores[i].getColorIluminado(), 160));
                    g2.fillOval(x + 14, y + 10, 15, 10);
                }
            } finally {
                g2.dispose();
            }
        }
    }
}
