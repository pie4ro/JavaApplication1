package javaapplication1;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

public final class GestorAudio {
    private GestorAudio() {}

    public static File resolverArchivo(String nombreArchivo) {
        Path directorioActual = Paths.get(System.getProperty("user.dir", ".")).toAbsolutePath().normalize();
        List<Path> candidatos = new ArrayList<>();

        candidatos.add(directorioActual.resolve(nombreArchivo));
        candidatos.add(directorioActual.resolve("JavaApplication1").resolve(nombreArchivo));
        candidatos.add(directorioActual.resolveSibling("JavaApplication1").resolve(nombreArchivo));

        for (Path directorio = directorioActual; directorio != null; directorio = directorio.getParent()) {
            candidatos.add(directorio.resolve(nombreArchivo));
            candidatos.add(directorio.resolve("JavaApplication1").resolve(nombreArchivo));
        }

        for (Path candidato : candidatos) {
            if (Files.isRegularFile(candidato)) {
                return candidato.toFile();
            }
        }

        return directorioActual.resolve(nombreArchivo).toFile();
    }

    public static void reproducir(String nombreArchivo, float decibelios) {
        Thread hilo = new Thread(() -> {
            Clip clip = null;
            try {
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(resolverArchivo(nombreArchivo));
                AudioFormat formato = audioIn.getFormat();

                if (formato.getEncoding() != AudioFormat.Encoding.PCM_SIGNED
                        || formato.getSampleSizeInBits() != 16) {
                    AudioFormat formatoConvertido = new AudioFormat(
                            AudioFormat.Encoding.PCM_SIGNED,
                            formato.getSampleRate(),
                            16,
                            formato.getChannels(),
                            formato.getChannels() * 2,
                            formato.getSampleRate(),
                            false);
                    audioIn = AudioSystem.getAudioInputStream(formatoConvertido, audioIn);
                }

                clip = AudioSystem.getClip();
                clip.open(audioIn);

                try {
                    FloatControl controlVolumen = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                    float minimo = controlVolumen.getMinimum();
                    float maximo = controlVolumen.getMaximum();
                    controlVolumen.setValue(Math.max(minimo, Math.min(maximo, decibelios)));
                } catch (Exception ignorado) {
                }

                clip.start();
            } catch (Exception ex) {
                System.out.println("No se pudo reproducir el sonido (" + resolverArchivo(nombreArchivo).getAbsolutePath() + "): " + ex.getMessage());
            }
        }, "audio-" + nombreArchivo);
        hilo.setDaemon(true);
        hilo.start();
    }
}
