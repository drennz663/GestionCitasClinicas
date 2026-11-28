
package util;

import java.awt.*;
import javax.swing.*;

public class Placeholder extends JTextField {

    private static final long serialVersionUID = 1L;
    private String texto;

    public Placeholder(int columnas, String texto) {
        super(columnas);
        this.texto = texto;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty()) {
            g.setColor(Color.GRAY);
            g.setFont(getFont());
            g.drawString(texto, 8, getHeight() / 2 + 5);
        }
    }
}
