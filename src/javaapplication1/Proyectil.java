package javaapplication1;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Proyectil {
    private int x, y;
    private int velocidad = 3;
    private int tamano = 10;

    // Ya no pedimos la dirección, solo de dónde sale la bala
    public Proyectil(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void mover() {
        // Al restar a la 'y', la bala SIEMPRE subirá en la pantalla
        y -= velocidad;
    }

    public void dibujar(Graphics g) {
        g.setColor(Color.CYAN); 
        g.fillOval(x, y, tamano, tamano);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, tamano, tamano);
    }
}