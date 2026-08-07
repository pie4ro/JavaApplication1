package javaapplication1;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.Random;

public class ZonaAcido {
    private int x, y, ancho, alto;
    private Random random;

    public ZonaAcido(int x, int y, int ancho, int alto) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.random = new Random();
    }

    public void dibujar(Graphics g) {
        // Color verde tóxico con transparencia (Alpha = 150)
        g.setColor(new Color(50, 205, 50, 150)); 
        g.fillRect(x, y, ancho, alto);
        
        // Borde verde brillante
        g.setColor(Color.GREEN);
        g.drawRect(x, y, ancho, alto);
        
        // Efecto visual de burbujas aleatorias dentro del ácido
        g.setColor(new Color(173, 255, 47, 180)); // Verde amarillento
        for (int i = 0; i < 5; i++) {
            int burbujaX = x + random.nextInt(ancho - 10);
            int burbujaY = y + random.nextInt(alto - 10);
            g.fillOval(burbujaX, burbujaY, 8, 8);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, ancho, alto);
    }
}