package javaapplication1;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class RayoLaser {
    private int x, y;
    private int ancho = 10;
    private int alto = 35; // Láser alargado de color rojo brillante o amarillo
    private double velocidad = 8; // Más rápido que un proyectil normal

    public RayoLaser(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void mover() {
        y += velocidad; // Desciende hacia el héroe
    }

    public void dibujar(Graphics g) {
        g.setColor(Color.RED);
        g.fillRect(x, y, ancho, alto);
        g.setColor(Color.YELLOW);
        g.drawRect(x, y, ancho, alto);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, ancho, alto);
    }
}