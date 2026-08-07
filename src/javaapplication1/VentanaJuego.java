package javaapplication1;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.io.File;

public class VentanaJuego extends JPanel implements KeyListener, ActionListener, MouseListener {

    private Villano villano;
    private Heroe heroe; 
    private Timer temporizador;
    private HashSet<Integer> teclasPresionadas;
    
    private ArrayList<PowerUp> bolasAmarillas;
    private int temporizadorAparicion = 0;
    private int tiempoParaProximaBola = 600; 
    
    private ArrayList<Botiquin> botiquines;
    private int temporizadorBotiquin = 0;
    private int tiempoParaProximoBotiquin = 1200; 
    
    private ArrayList<BotasVelocidad> botasRapidas;
    private int temporizadorBotas = 0;
    private int tiempoParaProximasBotas = 900; 
    
    private ArrayList<Metralleta> metralletas;
    private int temporizadorMetralleta = 0;
    private int tiempoParaProximaMetralleta = 1500; 
    
    private ArrayList<ZonaAcido> zonasAcido;
    private int tickAcido = 0;
    
    private int framesPartida = 0; 
    private int framesProximoMinion = 1800; 
    private int tickDanMinion = 0; 
    
    private Random random;
    private ArrayList<Obstaculo> obstaculos;
    
    private int estadoJuego = 0; // 0: Menú, 1: Nivel 1, 2: Derrota, 3: Victoria, 4: Nivel 2, 5: Selección Nivel, 6: Tienda
    private boolean contraBot = false; 
    
    private Rectangle botonOpcion1; 
    private Rectangle botonOpcion2; 
    private Rectangle botonTiendaMenu; 
    private Rectangle botonVolverMenu; 
    private Rectangle botonVolverSeleccionNivel; // --- NUEVO: Botón para volver al menú desde la selección de niveles ---
    
    // Botones de la Tienda
    private Rectangle botonComprarPeluca;
    private Rectangle botonComprarOjos;
    private Rectangle botonComprarTraje;
    private Rectangle botonSalirTienda;

    public VentanaJuego() {
        villano = new Villano();
        heroe = new Heroe(); 
        bolasAmarillas = new ArrayList<>();
        botiquines = new ArrayList<>(); 
        botasRapidas = new ArrayList<>(); 
        metralletas = new ArrayList<>(); 
        obstaculos = new ArrayList<>();
        zonasAcido = new ArrayList<>(); 
        random = new Random();
        teclasPresionadas = new HashSet<>();
        
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this); 
        
        botonOpcion1 = new Rectangle(350, 310, 300, 50);
        botonOpcion2 = new Rectangle(350, 380, 300, 50); 
        botonTiendaMenu = new Rectangle(350, 450, 300, 50); 
        botonVolverMenu = new Rectangle(350, 650, 300, 50); 
        
        // --- NUEVO: Posición del botón Volver en la pantalla de selección de nivel ---
        botonVolverSeleccionNivel = new Rectangle(350, 550, 300, 50);
        
        // Coordenadas de los botones de la Tienda
        botonComprarPeluca = new Rectangle(380, 220, 340, 50);
        botonComprarOjos = new Rectangle(380, 290, 340, 50);
        botonComprarTraje = new Rectangle(380, 360, 340, 50);
        botonSalirTienda = new Rectangle(380, 480, 340, 50);
        
        temporizador = new Timer(16, this);
        temporizador.start();
    }
    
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
    
    private void reiniciarJuego(int nivelSeleccionado) {
        villano = new Villano();
        heroe = new Heroe();
        bolasAmarillas.clear();
        botiquines.clear(); 
        botasRapidas.clear(); 
        metralletas.clear(); 
        teclasPresionadas.clear();
        obstaculos.clear();
        zonasAcido.clear(); 
        tickAcido = 0;
        framesPartida = 0; 
        framesProximoMinion = 1800; 
        
        temporizadorAparicion = 0;
        tiempoParaProximaBola = random.nextInt(600) + 600;
        
        temporizadorBotiquin = 0;
        tiempoParaProximoBotiquin = random.nextInt(600) + 1200; 
        
        temporizadorBotas = 0;
        tiempoParaProximasBotas = random.nextInt(600) + 900; 
        
        temporizadorMetralleta = 0;
        tiempoParaProximaMetralleta = random.nextInt(600) + 1500; 
        
        if (nivelSeleccionado == 1) {
            obstaculos.add(new Obstaculo(150, 180, 200, 40)); 
            obstaculos.add(new Obstaculo(650, 180, 200, 40)); 
            obstaculos.add(new Obstaculo(300, 380, 40, 200)); 
            obstaculos.add(new Obstaculo(660, 380, 40, 200)); 
            obstaculos.add(new Obstaculo(400, 680, 200, 40)); 
            villano.setTipoNivel(1);
            
        } else if (nivelSeleccionado == 2) {
            obstaculos.add(new Obstaculo(200, 200, 100, 100)); 
            obstaculos.add(new Obstaculo(700, 200, 100, 100)); 
            obstaculos.add(new Obstaculo(450, 400, 100, 100)); 
            obstaculos.add(new Obstaculo(200, 600, 100, 100)); 
            obstaculos.add(new Obstaculo(700, 600, 100, 100)); 
            
            zonasAcido.add(new ZonaAcido(200, 350, 100, 200)); 
            zonasAcido.add(new ZonaAcido(700, 350, 100, 200)); 
            
            villano.setTipoNivel(2); 
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (estadoJuego == 0) {
            g.setColor(Color.WHITE); g.setFont(new Font("Arial", Font.BOLD, 45));
            g.drawString("EL VILLANO DE VALLE OCULTO", 140, 200);
            
            g.setColor(Color.DARK_GRAY); g.fillRect(botonOpcion1.x, botonOpcion1.y, botonOpcion1.width, botonOpcion1.height);
            g.setColor(Color.WHITE); g.drawRect(botonOpcion1.x, botonOpcion1.y, botonOpcion1.width, botonOpcion1.height);
            g.setFont(new Font("Arial", Font.BOLD, 22)); g.drawString("1 Jugador (Bot)", botonOpcion1.x + 71, botonOpcion1.y + 32);
            
            g.setColor(Color.DARK_GRAY); g.fillRect(botonOpcion2.x, botonOpcion2.y, botonOpcion2.width, botonOpcion2.height);
            g.setColor(Color.WHITE); g.drawRect(botonOpcion2.x, botonOpcion2.y, botonOpcion2.width, botonOpcion2.height);
            g.drawString("2 Jugadores (1v1)", botonOpcion2.x + 65, botonOpcion2.y + 32);
            
            g.setColor(new Color(180, 100, 0)); g.fillRect(botonTiendaMenu.x, botonTiendaMenu.y, botonTiendaMenu.width, botonTiendaMenu.height);
            g.setColor(Color.WHITE); g.drawRect(botonTiendaMenu.x, botonTiendaMenu.y, botonTiendaMenu.width, botonTiendaMenu.height);
            g.drawString("Tienda de Accesorios", botonTiendaMenu.x + 44, botonTiendaMenu.y + 32);
            
            g.setColor(Color.YELLOW);
            g.drawString("Monedas: " + Tienda.getMonedas(), 445, 540);
            
        } else if (estadoJuego == 5) {
            // --- PANTALLA DE SELECCIÓN DE NIVEL ---
            g.setColor(Color.WHITE); g.setFont(new Font("Arial", Font.BOLD, 50));
            g.drawString("SELECCIONA EL NIVEL", 230, 200);
            
            // Botón Nivel 1
            g.setColor(Color.DARK_GRAY); g.fillRect(botonOpcion1.x, botonOpcion1.y, botonOpcion1.width, botonOpcion1.height);
            g.setColor(Color.WHITE); g.drawRect(botonOpcion1.x, botonOpcion1.y, botonOpcion1.width, botonOpcion1.height);
            g.setFont(new Font("Arial", Font.BOLD, 30)); g.drawString("Nivel 1", botonOpcion1.x + 102, botonOpcion1.y + 36);
            
            // Botón Nivel 2
            g.setColor(new Color(150, 0, 0)); g.fillRect(botonOpcion2.x, botonOpcion2.y, botonOpcion2.width, botonOpcion2.height);
            g.setColor(Color.WHITE); g.drawRect(botonOpcion2.x, botonOpcion2.y, botonOpcion2.width, botonOpcion2.height);
            g.setFont(new Font("Arial", Font.BOLD, 30)); g.drawString("Nivel 2", botonOpcion2.x + 102, botonOpcion2.y + 36);
            
            // --- NUEVO: Botón Volver al Menú debajo del Nivel 1 y 2 ---
            g.setColor(Color.DARK_GRAY); g.fillRect(botonVolverSeleccionNivel.x, botonVolverSeleccionNivel.y, botonVolverSeleccionNivel.width, botonVolverSeleccionNivel.height);
            g.setColor(Color.WHITE); g.drawRect(botonVolverSeleccionNivel.x, botonVolverSeleccionNivel.y, botonVolverSeleccionNivel.width, botonVolverSeleccionNivel.height);
            g.setFont(new Font("Arial", Font.BOLD, 22)); g.drawString("Volver al Menú", botonVolverSeleccionNivel.x + 75, botonVolverSeleccionNivel.y + 32);
            
        } else if (estadoJuego == 6) {
            g.setColor(Color.YELLOW); g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("TIENDA E INVENTARIO", 290, 80);
            
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Monedas: " + Tienda.getMonedas(), 420, 120);
            
            int pX = 180;
            int pY = 280;
            int pAncho = 90;
            int pAlto = 90;
            
            g.setColor(Color.DARK_GRAY); g.fillRect(pX - 30, pY - 40, 150, 180);
            g.setColor(Color.WHITE); g.drawRect(pX - 30, pY - 40, 150, 180);
            
            if (Tienda.isTrajeEquipado()) {
                g.setColor(new Color(255, 215, 0)); 
            } else {
                g.setColor(Color.BLUE); 
            }
            g.fillRect(pX, pY, pAncho, pAlto);
            
            g.setColor(Color.WHITE); 
            g.fillRect(pX + 18, pY + 20, 16, 22); 
            g.fillRect(pX + 54, pY + 20, 16, 22); 
            
            if (Tienda.isOjosEquipados()) {
                g.setColor(Color.MAGENTA); 
                g.fillRect(pX + 22, pY + 24, 8, 14);
                g.fillRect(pX + 58, pY + 24, 8, 14);
            }
            
            g.setColor(Color.BLACK);
            g.drawLine(pX + 14, pY + 12, pX + 36, pY + 4); 
            g.drawLine(pX + 14, pY + 14, pX + 36, pY + 6);
            g.drawLine(pX + 54, pY + 4, pX + 76, pY + 12); 
            g.drawLine(pX + 54, pY + 6, pX + 76, pY + 14);
            
            if (Tienda.isPelucaEquipada()) {
                g.setColor(new Color(139, 69, 19)); 
                g.fillOval(pX - 4, pY - 22, 99, 32);
            }
            
            g.setColor(new Color(135, 206, 235)); 
            int[] puntosX = {pX + 85, pX + 78, pX + 94};
            int[] puntosY = {pY + 10, pY + 24, pY + 24};
            g.fillPolygon(puntosX, puntosY, 3);
            g.fillOval(pX + 78, pY + 18, 16, 16);
            
            g.setColor(Color.WHITE); g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString("Vista previa", pX + 15, pY + 125);
            
            g.setFont(new Font("Arial", Font.BOLD, 16));
            
            g.setColor(Color.DARK_GRAY); g.fillRect(botonComprarPeluca.x, botonComprarPeluca.y, botonComprarPeluca.width, botonComprarPeluca.height);
            g.setColor(Color.WHITE); g.drawRect(botonComprarPeluca.x, botonComprarPeluca.y, botonComprarPeluca.width, botonComprarPeluca.height);
            String textoPeluca = Tienda.isPelucaComprada() ? (Tienda.isPelucaEquipada() ? "Peluca: EQUIPADA (Desequipar)" : "Peluca: INVENTARIO (Equipar)") : "Peluca (50 Monedas)";
            g.drawString(textoPeluca, botonComprarPeluca.x + 15, botonComprarPeluca.y + 30);
            
            g.setColor(Color.DARK_GRAY); g.fillRect(botonComprarOjos.x, botonComprarOjos.y, botonComprarOjos.width, botonComprarOjos.height);
            g.setColor(Color.WHITE); g.drawRect(botonComprarOjos.x, botonComprarOjos.y, botonComprarOjos.width, botonComprarOjos.height);
            String textoOjos = Tienda.isOjosComprados() ? (Tienda.isOjosEquipados() ? "Ojos: EQUIPADOS (Desequipar)" : "Ojos: INVENTARIO (Equipar)") : "Ojos Láser (30 Monedas)";
            g.drawString(textoOjos, botonComprarOjos.x + 15, botonComprarOjos.y + 30);
            
            g.setColor(Color.DARK_GRAY); g.fillRect(botonComprarTraje.x, botonComprarTraje.y, botonComprarTraje.width, botonComprarTraje.height);
            g.setColor(Color.WHITE); g.drawRect(botonComprarTraje.x, botonComprarTraje.y, botonComprarTraje.width, botonComprarTraje.height);
            String textoTraje = Tienda.isTrajeComprado() ? (Tienda.isTrajeEquipado() ? "Traje: EQUIPADO (Desequipar)" : "Traje: INVENTARIO (Equipar)") : "Traje Dorado (100 Monedas)";
            g.drawString(textoTraje, botonComprarTraje.x + 15, botonComprarTraje.y + 30);
            
            g.setColor(new Color(150, 0, 0)); g.fillRect(botonSalirTienda.x, botonSalirTienda.y, botonSalirTienda.width, botonSalirTienda.height);
            g.setColor(Color.WHITE); g.drawRect(botonSalirTienda.x, botonSalirTienda.y, botonSalirTienda.width, botonSalirTienda.height);
            g.drawString("Volver al Menú", botonSalirTienda.x + 110, botonSalirTienda.y + 30);
            
        } else if (estadoJuego == 1 || estadoJuego == 4) {
            if (estadoJuego == 4) {
                g.setColor(new Color(100, 0, 0)); g.fillRect(0, 0, getWidth(), getHeight());
            }
            
            for (ZonaAcido acido : zonasAcido) { acido.dibujar(g); }
            for (Obstaculo obs : obstaculos) { obs.dibujar(g); }
            
            for (PowerUp bola : bolasAmarillas) { bola.dibujar(g); }
            for (Botiquin b : botiquines) { b.dibujar(g); }
            for (BotasVelocidad botas : botasRapidas) { botas.dibujar(g); }
            for (Metralleta met : metralletas) { met.dibujar(g); }
            
            villano.dibujar(g);
            heroe.dibujar(g); 
            
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 16));
            int segundosTotales = framesPartida / 60;
            int minutos = segundosTotales / 60;
            int segundos = segundosTotales % 60;
            g.drawString(String.format("Tiempo: %02d:%02d", minutos, segundos), 20, 30);
            
            int framesRestantesMinion = framesProximoMinion - framesPartida;
            if (framesRestantesMinion <= 0) {
                g.setColor(Color.GREEN);
                g.drawString("Minions (R): ¡DISPONIBLES!", 20, 55);
            } else {
                g.setColor(Color.GRAY);
                g.drawString("Minions en: " + (framesRestantesMinion / 60 + 1) + "s", 20, 55);
            }
            
        } else if (estadoJuego == 2) {
            g.setColor(Color.RED); g.setFont(new Font("Arial", Font.BOLD, 50));
            g.drawString(contraBot ? "¡El Bot Gana!" : "¡Ganaste Villano!", 345, 300);
            g.setColor(Color.DARK_GRAY); g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("Héroe Muerto", 370, 380);
            
            g.setColor(Color.DARK_GRAY); g.fillRect(botonVolverMenu.x, botonVolverMenu.y, botonVolverMenu.width, botonVolverMenu.height);
            g.setColor(Color.WHITE); g.drawRect(botonVolverMenu.x, botonVolverMenu.y, botonVolverMenu.width, botonVolverMenu.height);
            g.setFont(new Font("Arial", Font.BOLD, 30)); g.drawString("Volver al Menú", botonVolverMenu.x + 40, botonVolverMenu.y + 40);
            
        } else if (estadoJuego == 3) {
            g.setColor(Color.WHITE); g.setFont(new Font("Arial", Font.BOLD, 50));
            g.drawString("¡Ganaste Héroe!", 319, 300);
            g.setColor(Color.RED); g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString(contraBot ? "Bot Destruido" : "Villano Muerto", 380, 380);
            
            g.setColor(Color.YELLOW); g.setFont(new Font("Arial", Font.BOLD, 24));
            g.drawString("+50 Monedas obtenidas", 380, 440);
            
            g.setColor(Color.DARK_GRAY); g.fillRect(botonVolverMenu.x, botonVolverMenu.y, botonVolverMenu.width, botonVolverMenu.height);
            g.setColor(Color.WHITE); g.drawRect(botonVolverMenu.x, botonVolverMenu.y, botonVolverMenu.width, botonVolverMenu.height);
            g.setFont(new Font("Arial", Font.BOLD, 30)); g.drawString("Volver al Menú", botonVolverMenu.x + 40, botonVolverMenu.y + 42);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (estadoJuego == 1 || estadoJuego == 4) {
            framesPartida++; 
            
            Rectangle hitboxHeroeActual = heroe.getBounds();
            Rectangle hitboxVillanoActual = villano.getBounds();

            if (contraBot) {
                villano.inteligenciaArtificial(hitboxHeroeActual, getWidth(), getHeight(), obstaculos);
                if (framesPartida >= framesProximoMinion && villano.getMinions().size() < 4) {
                    villano.lanzarMinion();
                    framesProximoMinion = framesPartida + (int) ((framesProximoMinion - framesPartida + 1800) * 1.02);
                }
            } else {
                boolean vArriba = teclasPresionadas.contains(KeyEvent.VK_W);
                boolean vAbajo = teclasPresionadas.contains(KeyEvent.VK_S);
                boolean vIzquierda = teclasPresionadas.contains(KeyEvent.VK_A);
                boolean vDerecha = teclasPresionadas.contains(KeyEvent.VK_D);
                villano.mover(vArriba, vAbajo, vIzquierda, vDerecha, getWidth(), getHeight(), obstaculos, hitboxHeroeActual, hitboxHeroeActual.x, hitboxHeroeActual.y);
                
                if (teclasPresionadas.contains(KeyEvent.VK_F)) { villano.disparar(); }
                if (teclasPresionadas.contains(KeyEvent.VK_G)) { villano.activarEscudo(); } 
                if (teclasPresionadas.contains(KeyEvent.VK_H)) { villano.dispararRayo(); }  
                
                if (teclasPresionadas.contains(KeyEvent.VK_R)) {
                    if (framesPartida >= framesProximoMinion) {
                        villano.lanzarMinion();
                        int intervaloBase = 1800;
                        framesProximoMinion = framesPartida + (int) (intervaloBase * 1.02);
                        teclasPresionadas.remove(KeyEvent.VK_R); 
                    }
                }
            }

            boolean hArriba = teclasPresionadas.contains(KeyEvent.VK_UP);
            boolean hAbajo = teclasPresionadas.contains(KeyEvent.VK_DOWN);
            boolean hIzquierda = teclasPresionadas.contains(KeyEvent.VK_LEFT);
            boolean hDerecha = teclasPresionadas.contains(KeyEvent.VK_RIGHT);
            heroe.mover(hArriba, hAbajo, hIzquierda, hDerecha, getWidth(), getHeight(), obstaculos, hitboxVillanoActual);
            
            if (teclasPresionadas.contains(KeyEvent.VK_M)) { heroe.disparar(); }
            if (teclasPresionadas.contains(KeyEvent.VK_B)) { heroe.dispararEspecial(); } 
            if (teclasPresionadas.contains(KeyEvent.VK_N)) { heroe.activarEscudo(); }    
            
            temporizadorAparicion++;
            if (temporizadorAparicion >= tiempoParaProximaBola) {
                boolean posicionValida = false;
                int posX = 0, posY = 0;
                while (!posicionValida) {
                    posX = random.nextInt(940) + 10; posY = random.nextInt(650) + 100; 
                    Rectangle hitbox = new Rectangle(posX, posY, 20, 20);
                    boolean choca = false;
                    for (Obstaculo obs : obstaculos) { if (hitbox.intersects(obs.getBounds())) { choca = true; break; } }
                    if (!choca) posicionValida = true;
                }
                bolasAmarillas.add(new PowerUp(posX, posY));
                temporizadorAparicion = 0;
                tiempoParaProximaBola = random.nextInt(600) + 600; 
            }
            
            temporizadorBotiquin++;
            if (temporizadorBotiquin >= tiempoParaProximoBotiquin) {
                boolean posicionValida = false;
                int posX = 0, posY = 0;
                while (!posicionValida) {
                    posX = random.nextInt(940) + 10; posY = random.nextInt(650) + 100; 
                    Rectangle hitbox = new Rectangle(posX, posY, 20, 20);
                    boolean choca = false;
                    for (Obstaculo obs : obstaculos) { if (hitbox.intersects(obs.getBounds())) { choca = true; break; } }
                    if (!choca) posicionValida = true;
                }
                botiquines.add(new Botiquin(posX, posY));
                temporizadorBotiquin = 0;
                tiempoParaProximoBotiquin = random.nextInt(600) + 1200; 
            }
            
            temporizadorBotas++;
            if (temporizadorBotas >= tiempoParaProximasBotas) {
                boolean posicionValida = false;
                int posX = 0, posY = 0;
                while (!posicionValida) {
                    posX = random.nextInt(940) + 10; posY = random.nextInt(650) + 100; 
                    Rectangle hitbox = new Rectangle(posX, posY, 20, 20);
                    boolean choca = false;
                    for (Obstaculo obs : obstaculos) { if (hitbox.intersects(obs.getBounds())) { choca = true; break; } }
                    if (!choca) posicionValida = true;
                }
                botasRapidas.add(new BotasVelocidad(posX, posY));
                temporizadorBotas = 0;
                tiempoParaProximasBotas = random.nextInt(600) + 900; 
            }
            
            temporizadorMetralleta++;
            if (temporizadorMetralleta >= tiempoParaProximaMetralleta) {
                boolean posicionValida = false;
                int posX = 0, posY = 0;
                while (!posicionValida) {
                    posX = random.nextInt(940) + 10; posY = random.nextInt(650) + 100; 
                    Rectangle hitbox = new Rectangle(posX, posY, 20, 20);
                    boolean choca = false;
                    for (Obstaculo obs : obstaculos) { if (hitbox.intersects(obs.getBounds())) { choca = true; break; } }
                    if (!choca) posicionValida = true;
                }
                metralletas.add(new Metralleta(posX, posY));
                temporizadorMetralleta = 0;
                tiempoParaProximaMetralleta = random.nextInt(600) + 1500; 
            }
            
            tickAcido++;
            if (tickAcido >= 20) { 
                for (ZonaAcido acido : zonasAcido) {
                    if (heroe.getBounds().intersects(acido.getBounds())) {
                        heroe.recibirDano(2); 
                    }
                }
                tickAcido = 0;
            }
            
            for (int i = 0; i < bolasAmarillas.size(); i++) {
                if (heroe.getBounds().intersects(bolasAmarillas.get(i).getBounds())) {
                    heroe.activarPoder(); 
                    reproducirSonido("poder.wav", -22.0f); 
                    bolasAmarillas.remove(i); 
                    i--;
                }
            }
            for (int i = 0; i < botiquines.size(); i++) {
                if (heroe.getBounds().intersects(botiquines.get(i).getBounds())) {
                    heroe.curar(25); 
                    botiquines.get(i).reproducirSonidoCuracion(); 
                    botiquines.remove(i); 
                    i--;
                }
            }
            
            for (int i = 0; i < botasRapidas.size(); i++) {
                if (heroe.getBounds().intersects(botasRapidas.get(i).getBounds())) {
                    heroe.activarVelocidad(); 
                    botasRapidas.get(i).reproducirSonidoFast(); 
                    botasRapidas.remove(i); 
                    i--;
                }
            }
            
            for (int i = 0; i < metralletas.size(); i++) {
                if (heroe.getBounds().intersects(metralletas.get(i).getBounds())) {
                    heroe.activarMetralleta(); 
                    heroe.reproducirSonidoMetralleta(); 
                    metralletas.remove(i); 
                    i--;
                }
            }
            
            Rectangle hitboxVillanoFinal = villano.getBounds();
            Rectangle hitboxHeroeFinal = heroe.getBounds();
            
            ArrayList<Proyectil> proyectilesHeroe = heroe.getProyectiles();
            for (int i = 0; i < proyectilesHeroe.size(); i++) {
                Proyectil bala = proyectilesHeroe.get(i);
                boolean eliminada = false;
                for (Obstaculo obs : obstaculos) {
                    if (bala.getBounds().intersects(obs.getBounds())) {
                        proyectilesHeroe.remove(i); i--; eliminada = true; break;
                    }
                }
                if (eliminada) continue;
                if (bala.getBounds().intersects(hitboxVillanoFinal)) {
                    villano.recibirDano(10); proyectilesHeroe.remove(i); i--; 
                }
            }
            
            ArrayList<ProyectilEspecial> proyectilesEspeciales = heroe.getProyectilesEspeciales();
            for (int i = 0; i < proyectilesEspeciales.size(); i++) {
                ProyectilEspecial balaEsp = proyectilesEspeciales.get(i);
                boolean eliminada = false;
                for (Obstaculo obs : obstaculos) {
                    if (balaEsp.getBounds().intersects(obs.getBounds())) {
                        proyectilesEspeciales.remove(i); i--; eliminada = true; break;
                    }
                }
                if (eliminada) continue;
                if (balaEsp.getBounds().intersects(hitboxVillanoFinal)) {
                    villano.recibirDano(15); proyectilesEspeciales.remove(i); i--; 
                }
            }
            
            ArrayList<ProyectilVillano> proyectilesVillano = villano.getProyectiles();
            for (int i = 0; i < proyectilesVillano.size(); i++) {
                ProyectilVillano balaV = proyectilesVillano.get(i);
                boolean eliminada = false;
                for (Obstaculo obs : obstaculos) {
                    if (balaV.getBounds().intersects(obs.getBounds())) {
                        proyectilesVillano.remove(i); i--; eliminada = true; break;
                    }
                }
                if (eliminada) continue;
                if (balaV.getBounds().intersects(hitboxHeroeFinal)) {
                    heroe.recibirDano(13); 
                    villano.registrarImpacto(); 
                    proyectilesVillano.remove(i); i--;
                }
            }
            
            ArrayList<RayoLaser> rayosVillano = villano.getRayos();
            for (int i = 0; i < rayosVillano.size(); i++) {
                RayoLaser rayo = rayosVillano.get(i);
                if (rayo.getBounds().intersects(hitboxHeroeFinal)) {
                    heroe.recibirDano(10); 
                    rayosVillano.remove(i); 
                    i--;
                }
            }
            
            tickDanMinion++;
            ArrayList<Minion> listaMinions = villano.getMinions();
            for (int i = 0; i < listaMinions.size(); i++) {
                Minion m = listaMinions.get(i);
                
                if (m.getBounds().intersects(hitboxHeroeFinal)) {
                    if (tickDanMinion >= 30) { 
                        heroe.recibirDano(2);
                    }
                }
                
                for (int j = 0; j < proyectilesHeroe.size(); j++) {
                    if (proyectilesHeroe.get(j).getBounds().intersects(m.getBounds())) {
                        m.recibirDano(10);
                        proyectilesHeroe.remove(j);
                        j--;
                    }
                }
                
                for (int j = 0; j < proyectilesEspeciales.size(); j++) {
                    if (proyectilesEspeciales.get(j).getBounds().intersects(m.getBounds())) {
                        m.recibirDano(25); 
                        proyectilesEspeciales.remove(j);
                        j--;
                    }
                }
                
                if (m.getVida() <= 0) {
                    listaMinions.remove(i);
                    i--;
                }
            }
            if (tickDanMinion >= 30) tickDanMinion = 0;
            
            if (heroe.getVida() <= 0) { 
                estadoJuego = 2; 
            } else if (villano.getVida() <= 0) { 
                if (estadoJuego != 3) {
                    Tienda.agregarMonedas(50);
                }
                estadoJuego = 3; 
            }
        }
        repaint();
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (estadoJuego == 0) { 
            if (botonOpcion1.contains(e.getPoint())) { 
                contraBot = true; estadoJuego = 5; 
            } else if (botonOpcion2.contains(e.getPoint())) {
                contraBot = false; estadoJuego = 5; 
            } else if (botonTiendaMenu.contains(e.getPoint())) {
                estadoJuego = 6; 
            }
        } else if (estadoJuego == 5) {
            // --- GESTIÓN DE CLICS EN LA SELECCIÓN DE NIVEL ---
            if (botonOpcion1.contains(e.getPoint())) { 
                reiniciarJuego(1); estadoJuego = 1; 
            } else if (botonOpcion2.contains(e.getPoint())) {
                reiniciarJuego(2); estadoJuego = 4; 
            } else if (botonVolverSeleccionNivel.contains(e.getPoint())) {
                estadoJuego = 0; // Vuelve al menú principal
            }
        } else if (estadoJuego == 6) {
            if (botonComprarPeluca.contains(e.getPoint())) {
                Tienda.comprarPeluca();
            } else if (botonComprarOjos.contains(e.getPoint())) {
                Tienda.comprarOjos();
            } else if (botonComprarTraje.contains(e.getPoint())) {
                Tienda.comprarTraje();
            } else if (botonSalirTienda.contains(e.getPoint())) {
                estadoJuego = 0; 
            }
        } else if (estadoJuego == 2 || estadoJuego == 3) {
            if (botonVolverMenu.contains(e.getPoint())) {
                estadoJuego = 0; 
            }
        }
    }
    
    @Override
    public void mousePressed(MouseEvent e) {}
    @Override
    public void mouseReleased(MouseEvent e) {}
    @Override
    public void mouseEntered(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) { teclasPresionadas.add(e.getKeyCode()); }
    @Override
    public void keyReleased(KeyEvent e) { teclasPresionadas.remove(e.getKeyCode()); }
    @Override
    public void keyTyped(KeyEvent e) { }

    public static void main(String[] args) {
        JFrame ventana = new JFrame("El Villano de Valle Oculto");
        VentanaJuego juego = new VentanaJuego();
        ventana.add(juego);
        ventana.setSize(1000, 900);
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setLocationRelativeTo(null);
        ventana.setResizable(false);
        ventana.setVisible(true);
    }
}