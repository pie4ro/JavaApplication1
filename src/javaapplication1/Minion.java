package javaapplication1;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Minion {
    private int x, y;
    private int ancho = 25;
    private int alto = 25;
    private int vida = 20;
    private double velocidad = 2.5; // Ligeramente más equilibrada para que no sea imbatible

    public Minion(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void moverHacia(int heroeX, int heroeY) {
        // Calculamos la distancia actual respecto al centro del héroe
        int distanciaX = heroeX - x;
        int distanciaY = heroeY - y;
        double distanciaTotal = Math.sqrt(distanciaX * distanciaX + distanciaY * distanciaY);

        // Si está muy lejos, lo persigue; si está a una distancia corta (ej. 35 píxeles), 
        // se frena o rodea para que NO se pegue por completo ni se meta detrás a la fuerza.
        if (distanciaTotal > 35) {
            if (x < heroeX) x += velocidad;
            if (x > heroeX) x -= velocidad;
            if (y < heroeY) y += velocidad;
            if (y > heroeY) y -= velocidad;
        }
    }

    public void recibirDano(int cantidad) {
        vida -= cantidad;
        if (vida < 0) vida = 0;
    }

    public int getVida() {
        return vida;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, ancho, alto);
    }

    public void dibujar(Graphics g) {
        g.setColor(new Color(128, 0, 128)); // Morado oscuro
        g.fillRect(x, y, ancho, alto);
        
        g.setColor(Color.BLACK);
        g.drawRect(x, y, ancho, alto);
        
        // Ojos brillosos
        g.setColor(Color.YELLOW);
        g.fillRect(x + 4, y + 6, 5, 5);
        g.fillRect(x + 16, y + 6, 5, 5);
    }
}