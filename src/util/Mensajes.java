
package util;

import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;

public class Mensajes {

    // MENSAJE INFORMATIVO
    public static void informar(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    // MENSAJE DE EXITO
    public static void exito(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    // MENSAJE DE ERROR
    public static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // MENSAJE DE ADVERTENCIA
    public static void advertencia(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Advertencia", JOptionPane.WARNING_MESSAGE);
    }

    // CONFIRMAR UNA ACCION
    public static boolean confirmar(Component padre, String mensaje) {
        int opcion = JOptionPane.showConfirmDialog(padre, mensaje, "Confirmar acción", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        return opcion == JOptionPane.YES_OPTION;
    }

    // MOSTRAR REPORTE SIN ICONO
    public static void reporte(Component padre, JScrollPane scroll, String titulo) {
        JOptionPane.showMessageDialog(padre, scroll, titulo, JOptionPane.PLAIN_MESSAGE);
    }
}
