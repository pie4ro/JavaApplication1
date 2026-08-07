package javaapplication1;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class ProyectilEspecial {
    private int x, y;
    private int velocidad = 7;
    private int tamano = 30; // 3 veces más grande que el normal

    public ProyectilEspecial(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void mover() {
        y -= velocidad;
    }

    public void dibujar(Graphics g) {
        g.setColor(Color.ORANGE); 
        g.fillOval(x, y, tamano, tamano);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, tamano, tamano);
    }
}