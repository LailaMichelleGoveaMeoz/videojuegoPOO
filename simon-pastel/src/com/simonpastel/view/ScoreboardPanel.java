package com.simonpastel.view;

import com.simonpastel.model.ScoreEntry;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Tabla con el top 10 de puntajes guardado en el archivo binario.
 */
public class ScoreboardPanel extends FondoPastel {
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yy HH:mm").withZone(ZoneId.systemDefault());

    private final PuntajeTableModel modeloTabla;
    private final JTable tabla;
    private final JLabel etiquetaVacia;
    private final JLabel resumen;
    private Runnable onVolver;
    private Runnable onJugar;

    public ScoreboardPanel() {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(28, 54, 26, 54));

        JPanel cabecera = new JPanel();
        cabecera.setOpaque(false);
        cabecera.setLayout(new javax.swing.BoxLayout(cabecera, javax.swing.BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("SALÓN DE LA FAMA");
        eyebrow.setAlignmentX(Component.CENTER_ALIGNMENT);
        eyebrow.setFont(PastelTheme.fuente(Font.BOLD, 12f));
        eyebrow.setForeground(PastelTheme.MANTEQUILLA_FUERTE);
        cabecera.add(eyebrow);
        cabecera.add(javax.swing.Box.createVerticalStrut(3));

        JLabel titulo = new JLabel("Top 10 Pastel");
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setFont(PastelTheme.fuenteTitulo(40f));
        titulo.setForeground(PastelTheme.TEXTO);
        cabecera.add(titulo);

        JLabel subtitulo = new JLabel("Las mejores rachas de la repostería.");
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitulo.setFont(PastelTheme.fuente(Font.PLAIN, 14f));
        subtitulo.setForeground(PastelTheme.TEXTO_SUAVE);
        cabecera.add(subtitulo);
        cabecera.add(javax.swing.Box.createVerticalStrut(18));
        add(cabecera, BorderLayout.NORTH);

        modeloTabla = new PuntajeTableModel();
        tabla = new JTable(modeloTabla);
        configurarTabla();

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        etiquetaVacia = new JLabel(
                "Todavía no hay puntajes. ¡Juega una partida y estrena la tabla!",
                SwingConstants.CENTER);
        etiquetaVacia.setFont(PastelTheme.fuente(Font.PLAIN, 13f));
        etiquetaVacia.setForeground(PastelTheme.TEXTO_SUAVE);
        etiquetaVacia.setBorder(BorderFactory.createEmptyBorder(12, 0, 2, 0));

        TarjetaPastel tarjetaTabla = new TarjetaPastel(new BorderLayout());
        tarjetaTabla.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        tarjetaTabla.add(scroll, BorderLayout.CENTER);
        tarjetaTabla.add(etiquetaVacia, BorderLayout.SOUTH);
        add(tarjetaTabla, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(16, 0));
        pie.setOpaque(false);
        pie.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        resumen = new JLabel("0 de 10 posiciones ocupadas");
        resumen.setFont(PastelTheme.fuente(Font.PLAIN, 12f));
        resumen.setForeground(PastelTheme.TEXTO_SUAVE);
        pie.add(resumen, BorderLayout.WEST);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setOpaque(false);

        BotonRedondeado volver = new BotonRedondeado("Volver al menú",
                PastelTheme.TARJETA,
                PastelTheme.mezclar(PastelTheme.TARJETA, PastelTheme.LAVANDA_FUERTE, 0.12f),
                PastelTheme.TEXTO, true, 18);
        volver.setFont(PastelTheme.fuente(Font.BOLD, 14f));
        volver.setPreferredSize(new Dimension(160, 44));
        volver.addActionListener(e -> {
            if (onVolver != null) {
                onVolver.run();
            }
        });
        acciones.add(volver);

        BotonRedondeado jugar = new BotonRedondeado("Jugar ahora",
                PastelTheme.ROSA_FUERTE, Color.WHITE);
        jugar.setFont(PastelTheme.fuente(Font.BOLD, 14f));
        jugar.setPreferredSize(new Dimension(150, 44));
        jugar.addActionListener(e -> {
            if (onJugar != null) {
                onJugar.run();
            }
        });
        acciones.add(jugar);
        pie.add(acciones, BorderLayout.EAST);
        add(pie, BorderLayout.SOUTH);
    }

    private void configurarTabla() {
        tabla.setFont(PastelTheme.fuente(Font.PLAIN, 14f));
        tabla.setForeground(PastelTheme.TEXTO);
        tabla.setBackground(PastelTheme.TARJETA);
        tabla.setRowHeight(38);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowSelectionAllowed(false);
        tabla.setFocusable(false);
        tabla.setAutoCreateRowSorter(false);

        Color[] acentos = {PastelTheme.LAVANDA_FUERTE, PastelTheme.TEXTO,
                PastelTheme.ROSA_FUERTE, PastelTheme.MENTA_FUERTE,
                PastelTheme.MANTEQUILLA_FUERTE, PastelTheme.TEXTO_SUAVE};
        RendererPastel renderer = new RendererPastel(acentos);
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        tabla.getColumnModel().getColumn(0).setPreferredWidth(48);
        tabla.getColumnModel().getColumn(0).setMaxWidth(64);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(270);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(95);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(170);

        JTableHeader header = tabla.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));
        header.setBackground(PastelTheme.FONDO_ROSADO);
        header.setForeground(PastelTheme.TEXTO_SUAVE);
        header.setFont(PastelTheme.fuente(Font.BOLD, 11f));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, PastelTheme.BORDE));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected,
                                                           boolean hasFocus,
                                                           int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);
                label.setOpaque(true);
                label.setBackground(PastelTheme.FONDO_ROSADO);
                label.setForeground(PastelTheme.TEXTO_SUAVE);
                label.setFont(PastelTheme.fuente(Font.BOLD, 11f));
                label.setHorizontalAlignment(column == 0 || column == 1
                        ? SwingConstants.LEFT : SwingConstants.CENTER);
                label.setBorder(BorderFactory.createEmptyBorder(0, 13, 0, 13));
                return label;
            }
        });
    }

    public void actualizarPuntajes(List<ScoreEntry> puntajes) {
        modeloTabla.setPuntajes(puntajes == null ? new ArrayList<>() : puntajes);
        boolean vacio = modeloTabla.getRowCount() == 0;
        etiquetaVacia.setVisible(vacio);
        resumen.setText(modeloTabla.getRowCount() + " de 10 posiciones ocupadas");
        tabla.repaint();
    }

    public void setOnVolver(Runnable onVolver) {
        this.onVolver = onVolver;
    }

    public void setOnJugar(Runnable onJugar) {
        this.onJugar = onJugar;
    }

    private static final class RendererPastel extends DefaultTableCellRenderer {
        private final Color[] acentos;

        private RendererPastel(Color[] acentos) {
            this.acentos = acentos;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected,
                                                       boolean hasFocus,
                                                       int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value,
                    false, false, row, column);
            label.setOpaque(true);
            label.setBackground(row % 2 == 0 ? PastelTheme.TARJETA
                    : new Color(0xFD, 0xF7, 0xFB));
            label.setForeground(column < acentos.length
                    ? acentos[column] : PastelTheme.TEXTO);
            label.setFont(PastelTheme.fuente(column == 2 || column == 1
                    ? Font.BOLD : Font.PLAIN, 14f));
            label.setHorizontalAlignment(column == 0 || column == 1
                    ? SwingConstants.LEFT : SwingConstants.CENTER);
            label.setBorder(BorderFactory.createEmptyBorder(0, 13, 0, 13));

            if (column == 2 && value instanceof Number numero && numero.intValue() > 0) {
                label.setText(numero + " pts");
            }
            return label;
        }
    }

    private static final class PuntajeTableModel extends AbstractTableModel {
        private static final String[] COLUMNAS = {
                "#", "Jugadora", "Puntos", "Ronda", "Mejor racha", "Fecha"
        };
        private List<ScoreEntry> puntajes = new ArrayList<>();

        private void setPuntajes(List<ScoreEntry> nuevos) {
            puntajes = new ArrayList<>(nuevos);
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return puntajes.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNAS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNAS[column];
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return switch (column) {
                case 0, 2, 3, 4 -> Integer.class;
                default -> String.class;
            };
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            if (rowIndex < 0 || rowIndex >= puntajes.size()) {
                return null;
            }
            ScoreEntry puntaje = puntajes.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> rowIndex + 1;
                case 1 -> puntaje.getNombre();
                case 2 -> puntaje.getPuntos();
                case 3 -> puntaje.getRondaAlcanzada();
                case 4 -> puntaje.getMejorRacha();
                case 5 -> FORMATO_FECHA.format(Instant.ofEpochMilli(puntaje.getFechaMillis()));
                default -> "";
            };
        }
    }
}
