package javaapplication1;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

// Imports de audio optimizados
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.io.File;
import javax.sound.sampled.DataLine;

public class Botiquin {
    private int x, y;
    private int ancho = 25;
    private int alto = 20;
    
    // Caché de audio estática para precargar el archivo en la RAM y evitar retrasos
    private static Clip clipPrecargado = null;
    private static boolean audioCargado = false;

    public Botiquin(int x, int y) {
        this.x = x;
        this.y = y;
        precargarAudio();
    }

    // Precarga el archivo de audio en la memoria RAM al crear el objeto
    private void precargarAudio() {
        if (audioCargado) return;
        try {
            File archivo = GestorAudio.resolverArchivo("curacion.wav");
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
            
            DataLine.Info info = new DataLine.Info(Clip.class, audioIn.getFormat());
            clipPrecargado = (Clip) AudioSystem.getLine(info);
            clipPrecargado.open(audioIn);
            audioCargado = true;
        } catch (Exception ex) {
            System.out.println("No se pudo precargar el sonido curacion.wav: " + ex.getMessage());
        }
    }

    public void dibujar(Graphics g) {
        // Dibujo clásico de botiquín (Maletín blanco con cruz roja)
        g.setColor(Color.WHITE);
        g.fillRect(x, y, ancho, alto);
        
        g.setColor(Color.BLACK);
        g.drawRect(x, y, ancho, alto);
        
        g.setColor(Color.RED);
        g.fillRect(x + 10, y + 4, 5, 12); // Barra vertical de la cruz
        g.fillRect(x + 6, y + 8, 13, 4);  // Barra horizontal de la cruz
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, ancho, alto);
    }

    // Reproducción instantánea desde la memoria RAM
    public void reproducirSonidoCuracion() {
        if (clipPrecargado != null) {
            new Thread(() -> {
                try {
                    if (clipPrecargado.isRunning()) {
                        clipPrecargado.stop();
                    }
                    clipPrecargado.setFramePosition(0);
                    
                    try {
                        FloatControl controlVolumen = (FloatControl) clipPrecargado.getControl(FloatControl.Type.MASTER_GAIN);
                        controlVolumen.setValue(-20.0f); // Volumen configurado a -20dB (ajústalo si lo deseas)
                    } catch (Exception e) {}
                    
                    clipPrecargado.start();
                } catch (Exception ex) {
                    System.out.println("Error al reproducir sonido de curación: " + ex.getMessage());
                }
            }).start();
        }
    }
}