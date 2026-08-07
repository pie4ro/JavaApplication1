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

public class Villano {
    private int x = 425; 
    private int y = 30;  
    
    private int ancho = 50;
    private int alto = 40;
    private double velocidadBase = 2.5;
    
    private int vida = 100;
    
    private ArrayList<ProyectilVillano> proyectiles = new ArrayList<>();
    private ArrayList<RayoLaser> rayos = new ArrayList<>(); 
    private ArrayList<Minion> minions = new ArrayList<>(); // Lista de minions activos
    private int tiempoRecarga = 0;
    private int balasDisparadas = 0;
    
    private int tipoNivel = 1; 
    private int tiempoParpadeo = 0;

    private boolean escudoActivo = false;
    private int tiempoEscudo = 0; 
    private int cooldownEscudo = 0; 
    private boolean escudoYaActivadoPorVida = false; 

    private int impactosAcumulados = 0; 
    private int rayosDisponibles = 0;   

    private void reproducirSonidoVillano(String rutaArchivo, float decibelios) {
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
                System.out.println("No se pudo reproducir el sonido del villano (" + rutaArchivo + "): " + ex.getMessage());
            }
        }).start();
    }

    public void inteligenciaArtificial(Rectangle hitboxHeroe, int limiteAncho, int limiteAlto, ArrayList<Obstaculo> obstaculos) {
        if (vida < 50 && !escudoYaActivadoPorVida && cooldownEscudo == 0) {
            activarEscudo();
            escudoYaActivadoPorVida = true; 
        }
        
        if (rayosDisponibles > 0) {
            dispararRayo();
        }
        
        boolean vArriba = false;
        boolean vAbajo = false;
        boolean vIzquierda = false;
        boolean vDerecha = false;
        
        int miCentroX = x + (ancho / 2);
        int heroeCentroX = hitboxHeroe.x + (hitboxHeroe.width / 2);
        
        if (miCentroX < heroeCentroX - 15) vDerecha = true;
        if (miCentroX > heroeCentroX + 15) vIzquierda = true;
        
        if (y < hitboxHeroe.y - 250) vAbajo = true; 
        if (y > hitboxHeroe.y - 150) vArriba = true; 
        
        mover(vArriba, vAbajo, vIzquierda, vDerecha, limiteAncho, limiteAlto, obstaculos, hitboxHeroe, heroeCentroX, hitboxHeroe.y);
        
        if (Math.abs(miCentroX - heroeCentroX) < 40 && y < hitboxHeroe.y) {
            int distanciaY = hitboxHeroe.y - (y + 85); 
            if (distanciaY > 0) {
                Rectangle lineaDeVision = new Rectangle(miCentroX - 2, y + 85, 4, distanciaY);
                boolean visionBloqueada = false;
                
                for (Obstaculo obs : obstaculos) {
                    if (lineaDeVision.intersects(obs.getBounds())) {
                        visionBloqueada = true; 
                        break; 
                    }
                }
                if (!visionBloqueada) {
                    disparar();
                }
            }
        }
    }

    public void mover(boolean arriba, boolean abajo, boolean izquierda, boolean derecha, int limiteAncho, int limiteAlto, ArrayList<Obstaculo> obstaculos, Rectangle hitboxRival, int heroeX, int heroeY) {
        
        double velocidadActual = velocidadBase;
        if (vida < 25) {
            if (tipoNivel == 1) {
                velocidadActual = velocidadBase * 1.15; 
            } else if (tipoNivel == 2) {
                velocidadActual = velocidadBase * 1.30; 
            }
        }

        int futuroX = x;
        if (izquierda) futuroX -= velocidadActual;
        if (derecha) futuroX += velocidadActual;
        
        if (futuroX < 0) futuroX = 0;
        if (futuroX > limiteAncho - ancho) futuroX = limiteAncho - ancho;
        
        Rectangle hitboxFuturoX = new Rectangle(futuroX, y, ancho, 85);
        boolean colisionX = false;
        
        if (hitboxFuturoX.intersects(hitboxRival)) { colisionX = true; }
        for (Obstaculo obs : obstaculos) {
            if (hitboxFuturoX.intersects(obs.getBounds())) {
                colisionX = true; break;
            }
        }
        if (!colisionX) x = futuroX;

        int futuroY = y;
        if (arriba) futuroY -= velocidadActual;
        if (abajo) futuroY += velocidadActual;
        
        if (futuroY < 0) futuroY = 0;
        if (futuroY > limiteAlto - 85) futuroY = limiteAlto - 85; 
        
        Rectangle hitboxFuturoY = new Rectangle(x, futuroY, ancho, 85);
        boolean colisionY = false;
        
        if (hitboxFuturoY.intersects(hitboxRival)) { colisionY = true; }
        for (Obstaculo obs : obstaculos) {
            if (hitboxFuturoY.intersects(obs.getBounds())) {
                colisionY = true; break;
            }
        }
        if (!colisionY) y = futuroY;
        
        if (tiempoRecarga > 0) { tiempoRecarga--; }
        
        if (tiempoEscudo > 0) {
            tiempoEscudo--; 
            escudoActivo = true;
        } else {
            escudoActivo = false;
        }
        if (cooldownEscudo > 0) cooldownEscudo--;
        
        tiempoParpadeo++;
        if (tiempoParpadeo > 200) { tiempoParpadeo = 0; }
        
        for (ProyectilVillano p : proyectiles) { p.mover(); }
        for (RayoLaser r : rayos) { r.mover(); }
        
        // Mover minions hacia el héroe
        for (Minion m : minions) {
            m.moverHacia(heroeX, heroeY);
        }
    }
    
    public void disparar() {
        if (tiempoRecarga == 0) {
            proyectiles.add(new ProyectilVillano(x + (ancho/2) - 5, y + 85));
            reproducirSonidoVillano("disparovillano.wav", -22.0f); 
            
            balasDisparadas++; 
            int limiteBalas = (vida < 25) ? 3 : 5; 
            int tiempoEntreDisparos = (vida < 25) ? 10 : 20; 
            int tiempoRecargaLarga = (vida < 25) ? 93 : 187; 
            
            if (balasDisparadas >= limiteBalas) {
                tiempoRecarga = tiempoRecargaLarga; 
                balasDisparadas = 0; 
            } else {
                tiempoRecarga = tiempoEntreDisparos; 
            }
        }
    }
    
    public void lanzarMinion() {
        minions.add(new Minion(x + (ancho/2) - 12, y + 85));
        reproducirSonidoVillano("minion.wav", -20.0f);
    }

    public void registrarImpacto() {
        impactosAcumulados++;
        if (impactosAcumulados >= 3) { 
            rayosDisponibles++;
            impactosAcumulados = 0; 
        }
    }

    public void dispararRayo() {
        if (rayosDisponibles > 0) {
            rayos.add(new RayoLaser(x + (ancho/2) - 5, y + 85)); 
            reproducirSonidoVillano("rayo.wav", -15.0f); 
            rayosDisponibles--; 
        }
    }

    public int getRayosDisponibles() {
        return rayosDisponibles;
    }

    public ArrayList<RayoLaser> getRayos() {
        return rayos;
    }

    public ArrayList<Minion> getMinions() {
        return minions;
    }
    
    public void activarEscudo() {
        if (cooldownEscudo == 0) { 
            tiempoEscudo = 60; 
            cooldownEscudo = 600; 
        }
    }
    
    public void recibirDano(int cantidad) { 
        if (!escudoActivo) {
            vida -= cantidad; 
            if (vida < 0) vida = 0; 
        }
    }
    
    public int getVida() { return vida; }
    public Rectangle getBounds() { return new Rectangle(x, y, ancho, 85); }
    public ArrayList<ProyectilVillano> getProyectiles() { return proyectiles; }
    
    public void setTipoNivel(int nivel) { this.tipoNivel = nivel; }

    public void dibujar(Graphics g) {
        if (vida < 25) {
            if (tiempoParpadeo % 20 < 10) {
                g.setColor(new Color(255, 0, 0, 100));
                g.drawRect(x - 2, y - 17, 54, 89);
            }
        }

        if (tiempoRecarga > 20 || (vida < 25 && tiempoRecarga > 10)) { 
            g.setColor(Color.ORANGE); g.fillRect(x, y - 25, ancho, 5); 
        }

        g.setColor(Color.RED); g.fillRect(x, y - 15, 50, 5); 
        g.setColor(Color.GREEN); g.fillRect(x, y - 15, vida / 2, 5); 
        
        g.setColor(Color.YELLOW);
        g.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 12));
        g.drawString("Rayo: " + rayosDisponibles, x, y - 45);

        if (tipoNivel == 2) {
            g.setColor(Color.RED); 
        } else {
            g.setColor(Color.DARK_GRAY); 
        }
        g.fillRect(x, y, ancho, alto);
        
        boolean parpadeando = (tiempoParpadeo > 190); 
        
        if (parpadeando) {
            g.setColor(Color.BLACK); 
            g.fillRect(x + 8, y + 17, 10, 3); 
            if (tipoNivel == 2) g.setColor(Color.BLACK); else g.setColor(Color.GRAY);
            g.fillRect(x + 30, y + 17, 10, 3); 
        } else {
            g.setColor(Color.BLACK); g.fillRect(x + 8, y + 10, 10, 17); 
            if (tipoNivel == 2) g.setColor(Color.BLACK); else g.setColor(Color.GRAY);
            g.fillRect(x + 30, y + 10, 10, 17);
        }
        
        if (tipoNivel == 2) {
            g.setColor(new Color(50, 205, 50)); 
            g.fillOval(x + 35, y + 5, 8, 8); 
        }
        
        g.setColor(Color.RED); g.fillRect(x + 11, y + 30, 30, 55);
        
        g.setColor(Color.WHITE);
        g.fillRect(x + 14, y + 30, 4, 12); g.fillRect(x + 20, y + 30, 4, 12);
        g.fillRect(x + 26, y + 30, 4, 12); g.fillRect(x + 32, y + 30, 4, 12);
        g.fillRect(x + 14, y + 73, 4, 12); g.fillRect(x + 20, y + 73, 4, 12);
        g.fillRect(x + 26, y + 73, 4, 12); g.fillRect(x + 32, y + 73, 4, 12);  
        
        if (escudoActivo) {
            g.setColor(new Color(255, 0, 0, 80)); g.fillOval(x - 15, y - 15, ancho + 30, 85 + 30);
            g.setColor(Color.RED); g.drawOval(x - 15, y - 15, ancho + 30, 85 + 30);
        }
        
        for (ProyectilVillano p : proyectiles) { p.dibujar(g); }
        for (RayoLaser r : rayos) { r.dibujar(g); }
        for (Minion m : minions) { m.dibujar(g); }
    }
}