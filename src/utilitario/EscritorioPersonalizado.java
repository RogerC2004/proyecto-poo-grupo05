package utilitario;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.JDesktopPane;

/**
 * Fondo de la ventana principal: la imagen /imagenes/fondo.png ocupa toda la
 * ventana (sin deformarse) y encima, en la franja vacía de arriba de la imagen,
 * va la banda con el nombre de la empresa.
 */
public class EscritorioPersonalizado extends JDesktopPane {

    private static final Color COLOR_BANDA = new Color(51, 65, 85, 235);   // mismo tono que los íconos
    private static final Color COLOR_SUBTITULO = new Color(203, 213, 225);
    private static final Color COLOR_FONDO = new Color(253, 253, 253);     // color de fondo de la ilustración
    private static final int FRANJA_VACIA = 64;  // filas vacías en la parte de arriba de fondo.png

    private BufferedImage imagen;

    public EscritorioPersonalizado() {
        try {
            URL ruta = getClass().getResource("/imagenes/fondo.png");
            if (ruta != null) {
                imagen = ImageIO.read(ruta);
            }
        } catch (Exception e) {
            imagen = null; // si no hay imagen, se muestra solo la banda con el título
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        g2.setColor(COLOR_FONDO);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // 1) La imagen cubre toda la ventana: se escala al lado más grande y se
        //    alinea arriba (si sobra, se recorta la parte de abajo)
        int altoBanda = 110;
        if (imagen != null) {
            double escala = Math.max((double) getWidth() / imagen.getWidth(),
                                     (double) getHeight() / imagen.getHeight());
            int w = (int) Math.ceil(imagen.getWidth() * escala);
            int h = (int) Math.ceil(imagen.getHeight() * escala);
            int x = (getWidth() - w) / 2;
            g2.drawImage(imagen, x, 0, w, h, this);
            // la banda ocupa la franja vacía de la imagen (entre 90 y 140 píxeles)
            altoBanda = (int) Math.max(90, Math.min(140, FRANJA_VACIA * escala));
        }

        // 2) Banda superior con el nombre de la empresa, encima de la imagen
        g2.setColor(COLOR_BANDA);
        g2.fillRect(0, 0, getWidth(), altoBanda);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 42));
        g2.drawString("Nexo Textil", 40, altoBanda / 2 + 8);
        g2.setColor(COLOR_SUBTITULO);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        g2.drawString("Sistema de gestión de prendas, materia prima y pedidos de producción", 42, altoBanda / 2 + 38);
    }
}
