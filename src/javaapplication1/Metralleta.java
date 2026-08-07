package javaapplication1;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Metralleta {
    private int x, y;
    private int tamano = 20;

    public Metralleta(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void dibujar(Graphics g) {
        g.setColor(new Color(255, 140, 0)); // Naranja oscuro
        g.fillRect(x, y, tamano, tamano);
        
        g.setColor(Color.BLACK);
        g.drawRect(x, y, tamano, tamano);
        
        g.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 14));
        g.drawString("M", x + 4, y + 15);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, tamano, tamano);
    }
}