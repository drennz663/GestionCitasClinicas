
package util;

import java.awt.Image;
import java.awt.Window;
import java.util.Arrays;
import java.net.URL;
import javax.swing.ImageIcon;

public class Iconos {

    public static void configurarVentana(Window ventana, String nombre) {
        URL ruta = Iconos.class.getResource("/recursos/iconos/ventanas/" + nombre + ".png");
        if (ruta == null)
            return;

        Image imagen = new ImageIcon(ruta).getImage();
        ventana.setIconImages(Arrays.asList(
                imagen.getScaledInstance(16, 16, Image.SCALE_SMOOTH),
                imagen.getScaledInstance(32, 32, Image.SCALE_SMOOTH),
                imagen.getScaledInstance(48, 48, Image.SCALE_SMOOTH),
                imagen));
    }

    public static ImageIcon cargar(String nombre) {
        URL ruta = Iconos.class.getResource("/recursos/iconos/" + nombre + ".png");
        if (ruta == null)
            return null;

        Image imagen = new ImageIcon(ruta).getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
        return new ImageIcon(imagen);
    }
}
