package app;

import javax.swing.SwingUtilities;
import vista.VentanaPrincipal;

public class Principal {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new VentanaPrincipal().setVisible(true);
        });
    }
}