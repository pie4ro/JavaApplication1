package javaapplication1;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class ProyectilVillano {
    private int x, y;
    private double velocidad = 3; 
    private int tamano = 10;

    public ProyectilVillano(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void mover() {
        y += velocidad; // Al sumar, el proyectil baja por la pantalla
    }

    public void dibujar(Graphics g) {
        g.setColor(Color.MAGENTA); // Color del disparo del villano
        g.fillOval(x, y, tamano, tamano);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, tamano, tamano);
    }
}