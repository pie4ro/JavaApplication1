package javaapplication1;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class PowerUp {
    private int x, y;
    private int tamano = 20;
    private boolean activo = true;

    public PowerUp(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void dibujar(Graphics g) {
        if (activo) {
            g.setColor(Color.YELLOW);
            g.fillOval(x, y, tamano, tamano);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, tamano, tamano);
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}