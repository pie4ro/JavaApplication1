package javaapplication1;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.ArrayList;

// Imports necesarios para el audio avanzado y control de volumen
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.io.File;

public class Heroe {
    private int x = 475; 
    private int y = 750; 
    
    private int ancho = 50;
    private int alto = 50;
    private double velocidad = 2.5; 
    
    private int vida = 100;
    
    private ArrayList<Proyectil> proyectiles = new ArrayList<>();
    private int tiempoRecarga = 0;
    private int balasDisparadas = 0;
    
    private ArrayList<ProyectilEspecial> proyectilesEspeciales = new ArrayList<>();
    private int cargasPoder = 0;
    private int cooldownEspecial = 0; 
    
    private boolean escudoActivo = false;
    private int tiempoEscudo = 0; 
    private int cooldownEscudo = 0; 
    
    private int tiempoParpadeo = 0;
    private int tiempoVelocidad = 0;
    private int tiempoMetralleta = 0;

    // --- MÉTODO DE SONIDO AVANZADO E INDEPENDIENTE ---
    private void reproducirSonido(String rutaArchivo, float decibelios) {
        new Thread(() -> {
            try {
                File archivo = new File(rutaArchivo);
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(archivo);
                AudioFormat formato = audioIn.getFormat();
                
                if (formato.getSampleSizeInBits() > 16 || formato.getEncoding() != AudioFormat.Encoding.PCM_SIGNED) {
                    AudioFormat formatoConvertido = new AudioFormat(
                        AudioFormat.Encoding.PCM_SIGNED,
                        formato.getSampleRate(),
                        16, 
                        formato.getChannels(),
                        formato.getChannels() * 2,
                        formato.getSampleRate(),
                        false
                    );
                    audioIn = AudioSystem.getAudioInputStream(formatoConvertido, audioIn);
                }
                
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);
                
                try {
                    FloatControl controlVolumen = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                    controlVolumen.setValue(decibelios); 
                } catch (Exception e) {}
                
                clip.start();
            } catch (Exception ex) {
                System.out.println("No se pudo reproducir el sonido (" + rutaArchivo + "): " + ex.getMessage());
            }
        }).start();
    }
    
    // Método específico para reproducir la metralleta
    public void reproducirSonidoMetralleta() {
        reproducirSonido("ametralladora.wav", -40.0f); 
    }
    
    // --- NUEVO: Método específico para reproducir el sonido de velocidad ---
    public void reproducirSonidoVelocidad() {
        reproducirSonido("fast.wav", -15.0f); // Volumen a -22.0f (ajústalo si lo prefieres más alto o bajo)
    }
    // ----------------------------------------------------------------------

    public void mover(boolean arriba, boolean abajo, boolean izquierda, boolean derecha, int limiteAncho, int limiteAlto, ArrayList<Obstaculo> obstaculos, Rectangle hitboxRival) {
        
        if (tiempoVelocidad > 0) {
            tiempoVelocidad--;
            velocidad = 7.0; 
        } else {
            velocidad = 4.5; 
        }
        
        if (tiempoMetralleta > 0) {
            tiempoMetralleta--;
        }
        
        int futuroX = x;
        if (izquierda) futuroX -= velocidad;
        if (derecha) futuroX += velocidad;
        if (futuroX < 0) futuroX = 0;
        if (futuroX > limiteAncho - ancho) futuroX = limiteAncho - ancho;
        
        Rectangle hitboxFuturoX = new Rectangle(futuroX, y, ancho, alto);
        boolean colisionX = false;
        
        if (hitboxFuturoX.intersects(hitboxRival)) { colisionX = true; }
        for (Obstaculo obs : obstaculos) {
            if (hitboxFuturoX.intersects(obs.getBounds())) {
                colisionX = true; break;
            }
        }
        if (!colisionX) x = futuroX;

        int futuroY = y;
        if (arriba) futuroY -= velocidad;
        if (abajo) futuroY += velocidad;
        if (futuroY < 0) futuroY = 0;
        if (futuroY > limiteAlto - alto) futuroY = limiteAlto - alto;
        
        Rectangle hitboxFuturoY = new Rectangle(x, futuroY, ancho, alto);
        boolean colisionY = false;
        
        if (hitboxFuturoY.intersects(hitboxRival)) { colisionY = true; }
        for (Obstaculo obs : obstaculos) {
            if (hitboxFuturoY.intersects(obs.getBounds())) {
                colisionY = true; break;
            }
        }
        if (!colisionY) y = futuroY; 
        
        if (tiempoRecarga > 0) tiempoRecarga--;
        if (cooldownEspecial > 0) cooldownEspecial--;
        
        if (tiempoEscudo > 0) {
            tiempoEscudo--; escudoActivo = true;
        } else {
            escudoActivo = false;
        }
        if (cooldownEscudo > 0) cooldownEscudo--;
        
        tiempoParpadeo++;
        if (tiempoParpadeo > 180) { tiempoParpadeo = 0; }
        
        for (Proyectil p : proyectiles) { p.mover(); }
        for (ProyectilEspecial pe : proyectilesEspeciales) { pe.mover(); }
    }
    
    public void disparar() {
        if (tiempoRecarga == 0) {
            proyectiles.add(new Proyectil(x + (ancho/2) - 5, y));
            
            reproducirSonido("disparos.wav", -22.0f); 
            
            if (tiempoMetralleta > 0) {
                tiempoRecarga = 4; 
                balasDisparadas = 0; 
            } else {
                balasDisparadas++; 
                if (balasDisparadas >= 7) { 
                    tiempoRecarga = 120; balasDisparadas = 0; 
                } else {
                    tiempoRecarga = 15; 
                }
            }
        }
    }
    
    public void dispararEspecial() {
        if (cargasPoder > 0 && cooldownEspecial == 0) {
            proyectilesEspeciales.add(new ProyectilEspecial(x + (ancho/2) - 15, y));
            
            reproducirSonido("disparos.wav", -22.0f); 
            
            cargasPoder--; cooldownEspecial = 60; 
        }
    }

    public void activarPoder() { cargasPoder++; }
    public void activarEscudo() {
        if (cooldownEscudo == 0) { tiempoEscudo = 600; cooldownEscudo = 1200; }
    }
    public void activarVelocidad() { tiempoVelocidad = 300; }
    public void activarMetralleta() { tiempoMetralleta = 300; }
    
    public void recibirDano(int cantidad) { 
        if (!escudoActivo) {
            vida -= cantidad; 
            if (vida < 0) vida = 0; 
        }
    }
    
    public void curar(int cantidad) {
        vida += cantidad;
        if (vida > 100) { vida = 100; }
    }
    
    public int getVida() { return vida; }
    
    public Rectangle getBounds() { return new Rectangle(x, y, ancho, alto); }
    public ArrayList<Proyectil> getProyectiles() { return proyectiles; }
    public ArrayList<ProyectilEspecial> getProyectilesEspeciales() { return proyectilesEspeciales; }

public void dibujar(Graphics g) {
        g.setColor(Color.RED); g.fillRect(x, y - 35, 50, 5); 
        g.setColor(Color.GREEN); g.fillRect(x, y - 35, vida / 2, 5);
        
        if (cooldownEscudo > 0 && tiempoEscudo == 0) {
            g.setColor(Color.CYAN); g.fillRect(x, y - 42, (int) ((cooldownEscudo / 1200.0) * ancho), 3);
        }
        if (cargasPoder > 0) {
            g.setColor(Color.YELLOW); g.drawRect(x - 2, y - 2, ancho + 4, alto + 4);
            g.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
            g.drawString("Especial: " + cargasPoder, x - 5, y - 45); 
        }
        
        if (tiempoMetralleta > 0) {
            g.setColor(new Color(255, 140, 0));
            g.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 12));
            g.drawString("¡METRALLETA!", x - 15, y - 55); 
        }
        
        // --- TRAJE PERSONALIZADO (Si está equipado, cambia el color base del héroe) ---
        if (Tienda.isTrajeEquipado()) {
            g.setColor(new Color(255, 215, 0)); // Traje Dorado / Épico
        } else {
            g.setColor(Color.BLUE); // Color normal
        }
        g.fillRect(x, y, ancho, alto);
        
        boolean parpadeando = (tiempoParpadeo > 170); 
        
        if (parpadeando) {
            g.setColor(Color.BLACK);
            g.fillRect(x + 10, y + 16, 10, 3); 
            g.fillRect(x + 30, y + 16, 10, 3); 
        } else {
            g.setColor(Color.WHITE); 
            g.fillRect(x + 10, y + 10, 10, 14); 
            g.fillRect(x + 30, y + 10, 10, 14); 
        }
        
        // --- OJOS PERSONALIZADOS (Si están equipados, cambian a color láser/morado) ---
        if (Tienda.isOjosEquipados()) {
            g.setColor(Color.MAGENTA); // Ojos láser
            g.fillRect(x + 13, y + 13, 4, 8);
            g.fillRect(x + 33, y + 13, 4, 8);
        }
        
        g.setColor(Color.BLACK);
        g.drawLine(x + 8, y + 6, x + 20, y + 2); 
        g.drawLine(x + 8, y + 7, x + 20, y + 3);
        
        g.drawLine(x + 30, y + 2, x + 42, y + 6); 
        g.drawLine(x + 30, y + 3, x + 42, y + 7);
        
        // --- PELUCA PERSONALIZADA (Se dibuja sobre la cabeza si está equipada) ---
        if (Tienda.isPelucaEquipada()) {
            g.setColor(new Color(139, 69, 19)); // Peluca estilo afro / castaña o punk
            g.fillOval(x - 5, y - 8, 60, 18);
        }
        
        g.setColor(new Color(135, 206, 235)); 
        int[] puntosX = {x + 47, x + 43, x + 52};
        int[] puntosY = {y + 5, y + 13, y + 13};
        g.fillPolygon(puntosX, puntosY, 3);
        g.fillOval(x + 43, y + 10, 9, 9);
        
        if (tiempoRecarga > 15 && tiempoMetralleta == 0) { 
            g.setColor(Color.ORANGE); g.fillRect(x, y - 25, (int) ((tiempoRecarga / 187.0) * ancho), 5); 
        } else if (tiempoMetralleta > 0) {
            g.setColor(Color.RED); g.fillRect(x, y - 25, ancho, 5); 
        }
        
        if (escudoActivo) {
            g.setColor(new Color(0, 255, 255, 80)); g.fillOval(x - 15, y - 15, ancho + 30, alto + 30);
            g.setColor(Color.CYAN); g.drawOval(x - 15, y - 15, ancho + 30, alto + 30);
        }
        
        if (tiempoVelocidad > 0) {
            g.setColor(Color.CYAN);
            g.drawLine(x - 10, y + 10, x - 5, y + 10);
            g.drawLine(x - 15, y + 25, x - 5, y + 25);
            g.drawLine(x + ancho + 5, y + 10, x + ancho + 10, y + 10);
            g.drawLine(x + ancho + 5, y + 25, x + ancho + 15, y + 25);
        }
        
        for (Proyectil p : proyectiles) { p.dibujar(g); }
        for (ProyectilEspecial pe : proyectilesEspeciales) { pe.dibujar(g); }
    }
}