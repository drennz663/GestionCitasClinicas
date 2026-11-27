
package util;

import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;

public class Iconos {

    public static ImageIcon cargar(String nombre) {
        URL ruta = Iconos.class.getResource("/recursos/iconos/" + nombre + ".png");
        if (ruta == null) return null;

        Image imagen = new ImageIcon(ruta).getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
        return new ImageIcon(imagen);
    }
}
