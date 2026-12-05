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


public class EscritorioPersonalizado extends JDesktopPane {

    private static final Color COLOR_BANDA = new Color(51, 65, 85, 235);   
    private static final Color COLOR_SUBTITULO = new Color(203, 213, 225);
    private static final Color COLOR_FONDO = new Color(253, 253, 253);     
    private static final int FRANJA_VACIA = 64;  

    private BufferedImage imagen;

    public EscritorioPersonalizado() {
        try {
            URL ruta = getClass().getResource("/imagenes/fondo.png");
            if (ruta != null) {
                imagen = ImageIO.read(ruta);
            }
        } catch (Exception e) {
            imagen = null; 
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

        
        int altoBanda = 110;
        if (imagen != null) {
            double escala = Math.max((double) getWidth() / imagen.getWidth(),
                                     (double) getHeight() / imagen.getHeight());
            int w = (int) Math.ceil(imagen.getWidth() * escala);
            int h = (int) Math.ceil(imagen.getHeight() * escala);
            int x = (getWidth() - w) / 2;
            g2.drawImage(imagen, x, 0, w, h, this);
            
            altoBanda = (int) Math.max(90, Math.min(140, FRANJA_VACIA * escala));
        }

       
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
