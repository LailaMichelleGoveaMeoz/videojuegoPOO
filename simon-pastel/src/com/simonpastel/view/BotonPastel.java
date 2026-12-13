package com.simonpastel.view;

import com.simonpastel.model.ColorPastel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.Timer;

/**
 * Botón grande de color pastel. Se pinta a mano para lograr esquinas
 * redondeadas, sombra y un resplandor claro cuando la secuencia lo ilumina.
 */
public class BotonPastel extends JButton {
    private final ColorPastel colorPastel;
    private boolean iluminado;
    private Timer timerDestello;

    public BotonPastel(ColorPastel colorPastel) {
        this.colorPastel = colorPastel;
        setText(colorPastel.getNombreVisible());
        setToolTipText("Color " + colorPastel.getNombreVisible()
                + " · teclas " + colorPastel.getTeclaNumero()
                + " o " + colorPastel.getTeclaLetra());
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(245, 148));
        setMinimumSize(new Dimension(170, 105));

        getModel().addChangeListener(e -> repaint());
    }

    public ColorPastel getColorPastel() {
        return colorPastel;
    }

    public boolean estaIluminado() {
        return iluminado;
    }

    public void iluminar(boolean valor) {
        if (iluminado != valor) {
            iluminado = valor;
            repaint();
        }
    }

    /** Pequeño destello de confirmación cuando la jugadora acierta. */
    public void destellar(int milisegundos) {
        if (timerDestello != null) {
            timerDestello.stop();
        }
        iluminar(true);
        timerDestello = new Timer(milisegundos, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                iluminar(false);
                timerDestello.stop();
                timerDestello = null;
            }
        });
        timerDestello.setRepeats(false);
        timerDestello.start();
    }

    public void cancelarEfectos() {
        if (timerDestello != null) {
            timerDestello.stop();
            timerDestello = null;
        }
        iluminar(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            PastelTheme.preparar(g2);

            int ancho = getWidth();
            int alto = getHeight();
            int margen = 9;
            int x = margen;
            int y = margen;
            int w = Math.max(1, ancho - margen * 2);
            int h = Math.max(1, alto - margen * 2 - 4);
            int arco = 28;

            boolean activo = isEnabled();
            boolean resaltado = iluminado || (activo && getModel().isRollover());
            Color base = activo || iluminado
                    ? colorPastel.getColorBase()
                    : PastelTheme.mezclar(colorPastel.getColorBase(), Color.WHITE, 0.36f);

            if (iluminado) {
                for (int i = 5; i >= 1; i--) {
                    g2.setColor(PastelTheme.conAlfa(colorPastel.getColorIluminado(), 15 + i * 5));
                    g2.fillRoundRect(x - i * 2, y - i * 2, w + i * 4, h + i * 4,
                            arco + i * 3, arco + i * 3);
                }
            }

            g2.setColor(PastelTheme.conAlfa(new Color(0x66, 0x4A, 0x5D), 34));
            g2.fillRoundRect(x + 2, y + 7, w, h, arco, arco);

            Color arriba;
            Color abajo;
            if (iluminado) {
                arriba = PastelTheme.mezclar(colorPastel.getColorIluminado(), Color.WHITE, 0.24f);
                abajo = colorPastel.getColorIluminado();
            } else {
                arriba = resaltado
                        ? PastelTheme.mezclar(base, Color.WHITE, 0.16f)
                        : base;
                abajo = PastelTheme.mezclar(base, Color.WHITE, 0.04f);
            }
            g2.setPaint(new GradientPaint(0, y, arriba, 0, y + h, abajo));
            g2.fillRoundRect(x, y, w, h, arco, arco);

            // Brillo superior.
            g2.setColor(PastelTheme.conAlfa(Color.WHITE, iluminado ? 130 : 78));
            g2.fillRoundRect(x + 12, y + 9, Math.max(1, w - 24), Math.max(1, h / 3),
                    arco - 8, arco - 8);

            g2.setStroke(new BasicStroke(iluminado ? 3.2f : 1.8f));
            g2.setColor(iluminado
                    ? PastelTheme.conAlfa(Color.WHITE, 245)
                    : PastelTheme.conAlfa(Color.WHITE, 150));
            g2.drawRoundRect(x, y, w, h, arco, arco);

            if (activo && hasFocus()) {
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(PastelTheme.conAlfa(colorPastel.getColorTexto(), 150));
                g2.drawRoundRect(x + 5, y + 5, Math.max(1, w - 10), Math.max(1, h - 10),
                        arco - 4, arco - 4);
            }

            Color texto = colorPastel.getColorTexto();
            if (!activo && !iluminado) {
                texto = PastelTheme.conAlfa(texto, 160);
            }

            int tamTitulo = Math.max(16, Math.min(28, alto / 5));
            Font fuenteTitulo = PastelTheme.fuente(Font.BOLD, tamTitulo);
            g2.setFont(fuenteTitulo);
            FontMetrics fmTitulo = g2.getFontMetrics();
            String nombre = colorPastel.getNombreVisible();
            int textoX = (ancho - fmTitulo.stringWidth(nombre)) / 2;
            int textoY = y + h / 2 + fmTitulo.getAscent() / 2 - 5;
            g2.setColor(texto);
            g2.drawString(nombre, textoX, textoY);

            Font fuenteTeclas = PastelTheme.fuente(Font.PLAIN, Math.max(11, tamTitulo * 0.48f));
            g2.setFont(fuenteTeclas);
            FontMetrics fmTeclas = g2.getFontMetrics();
            String teclas = colorPastel.getEtiquetaTeclas();
            g2.setColor(PastelTheme.conAlfa(texto, activo || iluminado ? 190 : 120));
            g2.drawString(teclas,
                    (ancho - fmTeclas.stringWidth(teclas)) / 2,
                    textoY + fmTitulo.getDescent() + 17);
        } finally {
            g2.dispose();
        }
    }
}
