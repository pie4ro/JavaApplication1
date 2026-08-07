package javaapplication1;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Obstaculo {
    private int x, y, ancho, alto;

    public Obstaculo(int x, int y, int ancho, int alto) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
    }

    public void dibujar(Graphics g) {
        g.setColor(Color.LIGHT_GRAY); // Color del muro
        g.fillRect(x, y, ancho, alto);
        
        // Un pequeño borde oscuro para darle volumen
        g.setColor(Color.DARK_GRAY);
        g.drawRect(x, y, ancho, alto);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, ancho, alto);
    }
}