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

public class BotasVelocidad {
    private int x, y;
    private int tamano = 20;
    
    // Caché de audio estática para precargar el archivo en la RAM y evitar retrasos
    private static Clip clipPrecaragdo = null;
    private static boolean audioCargado = false;

    public BotasVelocidad(int x, int y) {
        this.x = x;
        this.y = y;
        precargarAudio();
    }

    // Precarga el archivo de audio en la memoria RAM al crear el objeto para que suene al instante
    private void precargarAudio() {
        if (audioCargado) return;
        try {
            File archivo = GestorAudio.resolverArchivo("fast.wav");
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
            clipPrecaragdo = (Clip) AudioSystem.getLine(info);
            clipPrecaragdo.open(audioIn);
            audioCargado = true;
        } catch (Exception ex) {
            System.out.println("No se pudo precargar el sonido fast.wav: " + ex.getMessage());
        }
    }

    public void dibujar(Graphics g) {
        g.setColor(Color.CYAN); // Color celeste
        
        // Coordenadas para dibujar un rayito (zigzag)
        int[] puntosX = {x + 12, x + 4, x + 12, x + 8, x + 16, x + 10};
        int[] puntosY = {y, y + 10, y + 10, y + 20, y + 8, y + 8};
        
        g.fillPolygon(puntosX, puntosY, 6);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, tamano, tamano);
    }

    // Reproducción instantánea desde la memoria RAM
    public void reproducirSonidoFast() {
        if (clipPrecaragdo != null) {
            new Thread(() -> {
                try {
                    // Si ya se está reproduciendo, lo reiniciamos al inicio para que suene rápido
                    if (clipPrecaragdo.isRunning()) {
                        clipPrecaragdo.stop();
                    }
                    clipPrecaragdo.setFramePosition(0);
                    
                    try {
                        FloatControl controlVolumen = (FloatControl) clipPrecaragdo.getControl(FloatControl.Type.MASTER_GAIN);
                        controlVolumen.setValue(-22.0f); // Volumen configurado a -22dB
                    } catch (Exception e) {}
                    
                    clipPrecaragdo.start();
                } catch (Exception ex) {
                    System.out.println("Error al reproducir sonido instantáneo: " + ex.getMessage());
                }
            }).start();
        }
    }
}