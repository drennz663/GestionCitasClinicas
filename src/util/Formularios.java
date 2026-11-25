
package util;

import java.awt.*;
import javax.swing.*;

public class Formularios {

    // TITULO DE SECCION
    public static JPanel seccion(String nombre) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(15, 0, 12, 0)
        ));

        JLabel titulo = new JLabel(nombre);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 14));
        panel.add(titulo, BorderLayout.CENTER);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return panel;
    }

    // DOS CAMPOS POR FILA
    public static JPanel fila(String nombre1, JComponent campo1, String nombre2, JComponent campo2) {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 0));
        panel.add(campo(nombre1, campo1));
        panel.add(campo(nombre2, campo2));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        return panel;
    }

    // ETIQUETA ENCIMA DEL CAMPO
    public static JPanel campo(String nombre, JComponent componente) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JLabel etiqueta = new JLabel(nombre);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 12));

        componente.setFont(new Font("SansSerif", Font.PLAIN, 13));
        componente.setPreferredSize(new Dimension(150, 30));

        panel.add(etiqueta, BorderLayout.NORTH);
        panel.add(componente, BorderLayout.CENTER);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        return panel;
    }
}
