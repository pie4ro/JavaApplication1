package javaapplication1;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.AmbientLight;
import javafx.scene.Camera;
import javafx.scene.DepthTest;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.Scene;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.Cylinder;
import javafx.scene.shape.Sphere;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;

public class Juego3D extends Application {

    private enum Estado { MENU, SELECCION, JUGANDO, TIENDA, RESULTADO }

    private Estado estado = Estado.MENU;
    private boolean contraBot = true;
    private int nivel = 1;
    private int monedas = cargarMonedas();
    private int vidaHeroe = 100;
    private int vidaVillano = 100;
    private int recargaHeroe;
    private int recargaVillano;
    private int escudoHeroe;
    private int escudoVillano;
    private int cargasEspeciales;
    private int rayosDisponibles;
    private int impactosVillano;
    private int tiempoPartida;
    private int tickPowerUp;
    private int vidaObjetivo;

    private final HashSet<String> teclas = new HashSet<>();
    private final ArrayList<Node> obstacles = new ArrayList<>();
    private final ArrayList<Node> acidZones = new ArrayList<>();
    private final ArrayList<Projectile> projectiles = new ArrayList<>();
    private final ArrayList<PowerUp3D> powerUps = new ArrayList<>();
    private final ArrayList<Minion3D> minions = new ArrayList<>();
    private final Random random = new Random();

    private Group world;
    private Sphere hero;
    private Sphere villain;
    private PerspectiveCamera camera;
    private StackPane root;
    private VBox pantalla;
    private javafx.scene.layout.BorderPane overlay;
    private Label hudHeroe;
    private Label hudVillano;
    private Label hudTiempo;
    private SubScene subScene;

    private final PhongMaterial materialHeroe = new PhongMaterial(Color.DODGERBLUE);
    private final PhongMaterial materialVillano = new PhongMaterial(Color.CRIMSON);

    private double yaw;
    private double pitch;
    private double ultimoMouseX = 500;
    private double ultimoMouseY = 380;

    private Group villainModel;
    private Pane mira;
    private Pane arma;

    @Override
    public void start(Stage stage) {
        root = new StackPane();
        root.setBackground(new Background(new BackgroundFill(Color.rgb(8, 12, 24), null, null)));

        world = crearMundo();
        camera = new PerspectiveCamera(true);
        camera.setNearClip(0.1);
        camera.setFarClip(3000);
        camera.setFieldOfView(65);
        camera.setTranslateY(-150);
        camera.getTransforms().clear();
        camera.getTransforms().addAll(
                new Rotate(0, 0, 0, 0, Rotate.Y_AXIS),
                new Rotate(0, 0, 0, 0, Rotate.X_AXIS));

        subScene = new SubScene(world, 1000, 760, true, SceneAntialiasing.BALANCED);
        subScene.setFill(Color.rgb(8, 12, 24));
        subScene.setCamera(camera);

        overlay = new BorderPane();
        overlay.setPickOnBounds(false);

        hudHeroe = crearLabel("Héroe: 100");
        hudVillano = crearLabel("Villano: 100");
        hudTiempo = crearLabel("00:00");
        HBox hud = new HBox(20, hudHeroe, hudVillano, hudTiempo);
        hud.setAlignment(Pos.TOP_CENTER);
        hud.setPadding(new Insets(14));
        hud.setPickOnBounds(false);
        overlay.setTop(hud);

        pantalla = crearMenuPrincipal();
        overlay.setCenter(pantalla);

        root.getChildren().addAll(subScene, overlay);

        Scene scene = new Scene(root, 1000, 760);
        scene.setOnKeyPressed(event -> teclas.add(event.getCode().toString()));
        scene.setOnKeyReleased(event -> teclas.remove(event.getCode().toString()));
        subScene.setOnMouseMoved(event -> {
            if (estado == Estado.JUGANDO) {
                double dx = event.getSceneX() - ultimoMouseX;
                double dy = event.getSceneY() - ultimoMouseY;
                yaw = normalizeYaw(yaw + dx * 0.15);
                pitch = Math.max(-55, Math.min(55, pitch - dy * 0.12));
                ultimoMouseX = event.getSceneX();
                ultimoMouseY = event.getSceneY();
            }
        });
        subScene.setOnMousePressed(event -> {
            if (estado == Estado.JUGANDO) teclas.add("M");
        });
        subScene.setOnMouseReleased(event -> teclas.remove("M"));

        stage.setTitle("El Villano de Valle Oculto — Edición 3D");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();

        AnimationTimer loop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                actualizar();
                actualizarCamara();
            }
        };
        loop.start();
    }

    private Group crearMundo() {
        Group nuevo = new Group();

        Box suelo = new Box(1000, 20, 700);
        suelo.setTranslateY(10);
        suelo.setMaterial(new PhongMaterial(nivel == 2 ? Color.rgb(55, 35, 65) : Color.rgb(35, 75, 55)));
        nuevo.getChildren().add(suelo);

        for (int i = -450; i <= 450; i += 50) {
            Box linea = new Box(2, 1, 700);
            linea.setTranslateX(i);
            linea.setTranslateY(-1);
            linea.setMaterial(new PhongMaterial(Color.rgb(70, 95, 75, 0.35)));
            nuevo.getChildren().add(linea);
        }

        AmbientLight ambiente = new AmbientLight(Color.rgb(100, 120, 140));
        PointLight luz = new PointLight(Color.WHITE);
        luz.setTranslateX(-300);
        luz.setTranslateY(-500);
        luz.setTranslateZ(-300);
        nuevo.getChildren().addAll(ambiente, luz);
        nuevo.setDepthTest(DepthTest.ENABLE);
        return nuevo;
    }

    private VBox crearMenuPrincipal() {
        VBox menu = new VBox(18);
        menu.setAlignment(Pos.CENTER);
        menu.setMaxSize(430, 420);
        menu.setPadding(new Insets(35));
        menu.setStyle("-fx-background-color: rgba(5, 10, 25, 0.92); -fx-border-color: cyan; -fx-border-width: 2;");

        Label titulo = new Label("EL VILLANO DE VALLE OCULTO");
        titulo.setTextFill(Color.WHITE);
        titulo.setFont(Font.font("Consolas", 24));

        Label subtitulo = new Label("EDICIÓN 3D");
        subtitulo.setTextFill(Color.CYAN);
        subtitulo.setFont(Font.font("Consolas", 18));

        Button contraBot = boton("1 Jugador — Contra Bot");
        contraBot.setOnAction(e -> { this.contraBot = true; mostrarSeleccionNivel(); });
        Button dosJugadores = boton("2 Jugadores — 1v1");
        dosJugadores.setOnAction(e -> { this.contraBot = false; mostrarSeleccionNivel(); });
        Button tienda = boton("Tienda (" + monedas + " monedas)");
        tienda.setOnAction(e -> mostrarTienda());

        menu.getChildren().addAll(titulo, subtitulo, contraBot, dosJugadores, tienda);
        return menu;
    }

    private void mostrarSeleccionNivel() {
        VBox menu = new VBox(18);
        menu.setAlignment(Pos.CENTER);
        menu.setMaxSize(430, 400);
        menu.setPadding(new Insets(35));
        menu.setStyle("-fx-background-color: rgba(5, 10, 25, 0.92); -fx-border-color: cyan; -fx-border-width: 2;");

        Label titulo = new Label("SELECCIONA NIVEL");
        titulo.setTextFill(Color.WHITE);
        titulo.setFont(Font.font("Consolas", 24));
        Button nivel1 = boton("Nivel 1 — Bosque de los Muros");
        nivel1.setOnAction(e -> iniciarJuego(1));
        Button nivel2 = boton("Nivel 2 — Zona Ácida");
        nivel2.setOnAction(e -> iniciarJuego(2));
        Button volver = boton("Volver");
        volver.setOnAction(e -> mostrarPrincipal());

        menu.getChildren().addAll(titulo, nivel1, nivel2, volver);
        reemplazarPantalla(menu);
    }

    private void mostrarTienda() {
        VBox menu = new VBox(14);
        menu.setAlignment(Pos.CENTER);
        menu.setMaxSize(470, 430);
        menu.setPadding(new Insets(30));
        menu.setStyle("-fx-background-color: rgba(5, 10, 25, 0.92); -fx-border-color: gold; -fx-border-width: 2;");

        Label titulo = new Label("TIENDA — " + monedas + " MONEDAS");
        titulo.setTextFill(Color.GOLD);
        titulo.setFont(Font.font("Consolas", 22));
        Button peluca = boton("Peluca — 50 monedas");
        peluca.setOnAction(e -> comprar("peluca", 50));
        Button ojos = boton("Ojos láser — 30 monedas");
        ojos.setOnAction(e -> comprar("ojos", 30));
        Button traje = boton("Traje dorado — 100 monedas");
        traje.setOnAction(e -> comprar("traje", 100));
        Button volver = boton("Volver");
        volver.setOnAction(e -> mostrarPrincipal());

        menu.getChildren().addAll(titulo, peluca, ojos, traje, volver);
        estado = Estado.TIENDA;
        reemplazarPantalla(menu);
    }

    private void comprar(String item, int precio) {
        if (monedas >= precio) {
            monedas -= precio;
            guardarMonedas();
            reproducir("poder.wav", -18);
            mostrarTienda();
        }
    }

    private void mostrarPrincipal() {
        estado = Estado.MENU;
        if (mira != null) mira.setVisible(false);
        if (arma != null) arma.setVisible(false);
        reemplazarPantalla(crearMenuPrincipal());
    }

    private void reemplazarPantalla(Parent nueva) {
        pantalla = (VBox) nueva;
        overlay.setCenter(pantalla);
    }

    private Button boton(String texto) {
        Button boton = new Button(texto);
        boton.setPrefWidth(340);
        boton.setPrefHeight(46);
        boton.setFont(Font.font("Consolas", 15));
        boton.setStyle("-fx-background-color: #142850; -fx-text-fill: white; -fx-border-color: #35d7ff; -fx-border-width: 1;");
        return boton;
    }

    private Label crearLabel(String texto) {
        Label label = new Label(texto);
        label.setTextFill(Color.WHITE);
        label.setFont(Font.font("Consolas", 16));
        label.setStyle("-fx-background-color: rgba(5, 10, 25, 0.75); -fx-padding: 8;");
        return label;
    }

    private void iniciarJuego(int nivelSeleccionado) {
        nivel = nivelSeleccionado;
        estado = Estado.JUGANDO;
        vidaHeroe = 100;
        vidaVillano = 100;
        vidaObjetivo = 100;
        recargaHeroe = 0;
        recargaVillano = 0;
        escudoHeroe = 0;
        escudoVillano = 0;
        cargasEspeciales = 0;
        rayosDisponibles = 0;
        impactosVillano = 0;
        tiempoPartida = 0;
        tickPowerUp = 0;
        projectiles.clear();
        powerUps.clear();
        minions.clear();
        obstacles.clear();
        acidZones.clear();

        world = crearMundo();
        subScene.setRoot(world);

        hero = crearEsfera(32, materialHeroe, -150, -180);
        villain = crearEsfera(34, materialVillano, 150, 180);
        world.getChildren().addAll(hero, villain);
        hero.setVisible(false);
        villainModel = crearModeloVillano();
        world.getChildren().add(villainModel);

        yaw = 0;
        pitch = 0;
        mira.setVisible(true);
        arma.setVisible(true);

        crearObstaculosNivel();
        if (nivel == 2) crearZonasAcido();

        pantalla.setVisible(false);
        hudHeroe.setVisible(true);
        hudVillano.setVisible(true);
        hudTiempo.setVisible(true);
        actualizarHud();
    }

    private Sphere crearEsfera(double radio, PhongMaterial material, double x, double z) {
        Sphere esfera = new Sphere(radio);
        esfera.setTranslateX(x);
        esfera.setTranslateY(-(radio));
        esfera.setTranslateZ(z);
        esfera.setMaterial(material);
        return esfera;
    }

    private void crearObstaculosNivel() {
        double[][] datos = nivel == 1
                ? new double[][] {{-300,-100,180,30,100},{300,-100,180,30,100},{-260,150,30,30,180},{260,150,30,30,180},{0,240,220,30,70}}
                : new double[][] {{-300,-150,140,30,140},{300,-150,140,30,140},{-300,150,140,30,140},{300,150,140,30,140},{0,0,120,30,120}};

        for (double[] dato : datos) {
            Box muro = new Box(dato[2], dato[3], dato[4]);
            muro.setTranslateX(dato[0]);
            muro.setTranslateY(-dato[3] / 2);
            muro.setTranslateZ(dato[1]);
            muro.setMaterial(new PhongMaterial(nivel == 1 ? Color.DARKSLATEGRAY : Color.MEDIUMPURPLE));
            obstacles.add(muro);
            world.getChildren().add(muro);
        }
    }

    private void crearZonasAcido() {
        double[][] centros = {{-400,0},{400,0},{0,-240},{0,240}};
        for (double[] centro : centros) {
            Cylinder acido = new Cylinder(75, 3);
            acido.setTranslateX(centro[0]);
            acido.setTranslateY(-2);
            acido.setTranslateZ(centro[1]);
            acido.setMaterial(new PhongMaterial(Color.LIMEGREEN));
            acidZones.add(acido);
            world.getChildren().add(acido);
        }
    }

    private void actualizar() {
        if (estado != Estado.JUGANDO) return;

        tiempoPartida++;
        if (recargaHeroe > 0) recargaHeroe--;
        if (recargaVillano > 0) recargaVillano--;
        if (escudoHeroe > 0) escudoHeroe--;
        if (escudoVillano > 0) escudoVillano--;
        tickPowerUp++;

        moverHeroe();
        manejarAccionesHeroe();

        if (contraBot) moverVillanoBot();
        else moverVillanoDosJugadores();

        actualizarProyectiles();
        actualizarPowerUps();
        actualizarMinions();
        comprobarAcido();
        actualizarHud();

        if (vidaHeroe <= 0) terminar(false);
        if (vidaVillano <= 0) terminar(true);
    }

    private void moverHeroe() {
        double sin = Math.sin(Math.toRadians(yaw));
        double cos = Math.cos(Math.toRadians(yaw));
        double forwardX = sin;
        double forwardZ = -cos;
        double rightX = cos;
        double rightZ = sin;
        double dx = 0, dz = 0;

        if (teclas.contains("W") || teclas.contains("UP")) {
            dx += forwardX * 4.5;
            dz += forwardZ * 4.5;
        }
        if (teclas.contains("S") || teclas.contains("DOWN")) {
            dx -= forwardX * 4.5;
            dz -= forwardZ * 4.5;
        }
        if (teclas.contains("A") || teclas.contains("LEFT")) {
            dx -= rightX * 4.5;
            dz -= rightZ * 4.5;
        }
        if (teclas.contains("D") || teclas.contains("RIGHT")) {
            dx += rightX * 4.5;
            dz += rightZ * 4.5;
        }
        moverConColision(hero, dx, dz);
    }

    private void moverVillanoDosJugadores() {
        double dx = 0, dz = 0;
        if (teclas.contains("J")) dx -= 4;
        if (teclas.contains("L")) dx += 4;
        if (teclas.contains("I")) dz -= 4;
        if (teclas.contains("K")) dz += 4;
        moverConColision(villain, dx, dz);

        if (teclas.contains("F") && recargaVillano == 0) disparar(villain, true, false);
        if (teclas.contains("G") && escudoVillano == 0) escudoVillano = 300;
        if (teclas.contains("H") && rayosDisponibles > 0) { dispararRayo(villain, hero); rayosDisponibles--; }
        if (teclas.contains("R") && tiempoPartida > 3600) lanzarMinion();
    }

    private void moverVillanoBot() {
        double dx = 0, dz = 0;
        if (hero.getTranslateX() > villain.getTranslateX()) dx = 2.5;
        else dx = -2.5;
        if (hero.getTranslateZ() > villain.getTranslateZ()) dz = 2;
        else dz = -2;

        if (vidaVillano < 50 && escudoVillano == 0) escudoVillano = 300;
        if (Math.abs(villain.getTranslateX() - hero.getTranslateX()) < 480
                && Math.abs(villain.getTranslateZ() - hero.getTranslateZ()) < 480
                && recargaVillano == 0) {
            disparar(villain, true, false);
        }
        moverConColision(villain, dx, dz);
    }

    private void moverConColision(Sphere personaje, double dx, double dz) {
        double nuevoX = personaje.getTranslateX() + dx;
        double nuevoZ = personaje.getTranslateZ() + dz;
        if (nuevoX < -470 || nuevoX > 470 || nuevoZ < -320 || nuevoZ > 320) return;

        personaje.setTranslateX(nuevoX);
        if (colisionaConObstaculo(personaje)) personaje.setTranslateX(nuevoX - dx);

        personaje.setTranslateZ(nuevoZ);
        if (colisionaConObstaculo(personaje)) personaje.setTranslateZ(nuevoZ - dz);
    }

    private boolean colisionaConObstaculo(Sphere personaje) {
        javafx.geometry.Bounds b = personaje.getBoundsInParent();
        for (Node obstaculo : obstacles) {
            if (b.intersects(obstaculo.getBoundsInParent())) return true;
        }
        return false;
    }

    private void manejarAccionesHeroe() {
        if (teclas.contains("M") && recargaHeroe == 0) {
            disparar(hero, false, false);
        }
        if (teclas.contains("B") && cargasEspeciales > 0 && recargaHeroe == 0) {
            disparar(hero, false, true);
            cargasEspeciales--;
        }
        if (teclas.contains("N") && escudoHeroe == 0) {
            escudoHeroe = 300;
        }
    }

    private void disparar(Sphere origen, boolean desdeVillano, boolean especial) {
        Sphere blanco = desdeVillano ? hero : villain;
        double vx;
        double vz;
        if (!desdeVillano) {
            vx = Math.sin(Math.toRadians(yaw));
            vz = -Math.cos(Math.toRadians(yaw));
        } else {
            vx = blanco.getTranslateX() - origen.getTranslateX();
            vz = blanco.getTranslateZ() - origen.getTranslateZ();
        }
        double longitud = Math.sqrt(vx * vx + vz * vz);
        if (longitud == 0) longitud = 1;

        Sphere bola = new Sphere(especial ? 16 : 8);
        bola.setTranslateX(origen.getTranslateX());
        bola.setTranslateY(-70);
        bola.setTranslateZ(origen.getTranslateZ());
        bola.setMaterial(new PhongMaterial(desdeVillano ? Color.ORANGERED : (especial ? Color.YELLOW : Color.CYAN)));
        world.getChildren().add(bola);

        projectiles.add(new Projectile(bola, vx / longitud * (especial ? 7 : 9), vz / longitud * (especial ? 7 : 9), desdeVillano, especial));
        if (desdeVillano) recargaVillano = 30;
        else recargaHeroe = especial ? 45 : 15;
        reproducir(desdeVillano ? "disparovillano.wav" : "disparos.wav", desdeVillano ? -22 : -20);
    }

    private void dispararRayo(Sphere origen, Sphere blanco) {
        Box rayo = new Box(12, 12, Math.abs(blanco.getTranslateZ() - origen.getTranslateZ()) + 300);
        rayo.setTranslateX((origen.getTranslateX() + blanco.getTranslateX()) / 2);
        rayo.setTranslateY(-65);
        rayo.setTranslateZ((origen.getTranslateZ() + blanco.getTranslateZ()) / 2);
        rayo.setMaterial(new PhongMaterial(Color.YELLOW));
        world.getChildren().add(rayo);
        projectiles.add(new Projectile(rayo, 0, 0, true, true, 150));
        reproducir("rayo.wav", -15);
    }

    private void lanzarMinion() {
        Sphere bola = crearEsfera(18, new PhongMaterial(Color.PURPLE), villain.getTranslateX(), villain.getTranslateZ());
        world.getChildren().add(bola);
        minions.add(new Minion3D(bola));
        reproducir("minion.wav", -20);
        tiempoPartida = 3601;
    }

    private void actualizarProyectiles() {
        Iterator<Projectile> it = projectiles.iterator();
        while (it.hasNext()) {
            Projectile p = it.next();
            p.node.setTranslateX(p.node.getTranslateX() + p.vx);
            p.node.setTranslateZ(p.node.getTranslateZ() + p.vz);
            p.vida--;

            if (p.desdeVillano && p.node.getBoundsInParent().intersects(hero.getBoundsInParent())) {
                if (escudoHeroe == 0) vidaHeroe -= p.especial ? 10 : 5;
                world.getChildren().remove(p.node);
                it.remove();
            } else if (!p.desdeVillano && p.node.getBoundsInParent().intersects(villain.getBoundsInParent())) {
                if (escudoVillano == 0) {
                    vidaVillano -= p.especial ? 20 : 8;
                    impactosVillano++;
                    if (impactosVillano >= 3) {
                        rayosDisponibles++;
                        impactosVillano = 0;
                    }
                }
                world.getChildren().remove(p.node);
                it.remove();
            } else if (p.vida <= 0 || Math.abs(p.node.getTranslateX()) > 700 || Math.abs(p.node.getTranslateZ()) > 500) {
                world.getChildren().remove(p.node);
                it.remove();
            }
        }
    }

    private void actualizarPowerUps() {
        if (tickPowerUp > 900 && powerUps.size() < 4) {
            tickPowerUp = 0;
            double x = random.nextInt(800) - 400;
            double z = random.nextInt(560) - 280;
            Cylinder item = new Cylinder(18, 20);
            item.setTranslateX(x);
            item.setTranslateY(-20);
            item.setTranslateZ(z);
            item.setMaterial(new PhongMaterial(random.nextBoolean() ? Color.YELLOW : Color.CYAN));
            world.getChildren().add(item);
            powerUps.add(new PowerUp3D(item));
        }

        Iterator<PowerUp3D> it = powerUps.iterator();
        while (it.hasNext()) {
            PowerUp3D p = it.next();
            p.vida--;
            if (p.node.getBoundsInParent().intersects(hero.getBoundsInParent())) {
                cargasEspeciales++;
                vidaHeroe = Math.min(100, vidaHeroe + 10);
                reproducir("poder.wav", -22);
                world.getChildren().remove(p.node);
                it.remove();
            } else if (p.vida <= 0) {
                world.getChildren().remove(p.node);
                it.remove();
            }
        }
    }

    private void actualizarMinions() {
        Iterator<Minion3D> it = minions.iterator();
        while (it.hasNext()) {
            Minion3D minion = it.next();
            double dx = hero.getTranslateX() - minion.node.getTranslateX();
            double dz = hero.getTranslateZ() - minion.node.getTranslateZ();
            double longitud = Math.max(1, Math.sqrt(dx * dx + dz * dz));
            minion.node.setTranslateX(minion.node.getTranslateX() + dx / longitud * 2);
            minion.node.setTranslateZ(minion.node.getTranslateZ() + dz / longitud * 2);
            if (minion.node.getBoundsInParent().intersects(hero.getBoundsInParent())) {
                if (escudoHeroe == 0) vidaHeroe -= 2;
                world.getChildren().remove(minion.node);
                it.remove();
            }
        }
    }

    private void comprobarAcido() {
        if (nivel != 2) return;
        for (Node zona : acidZones) {
            if (zona.getBoundsInParent().intersects(hero.getBoundsInParent())) {
                if (escudoHeroe == 0) vidaHeroe -= 1;
            }
            if (zona.getBoundsInParent().intersects(villain.getBoundsInParent())) {
                if (escudoVillano == 0) vidaVillano -= 1;
            }
        }
    }

    private void actualizarCamara() {
        if (hero == null) return;

        camera.setTranslateX(hero.getTranslateX());
        camera.setTranslateZ(hero.getTranslateZ());
        camera.setTranslateY(-145);

        if (camera.getTransforms().size() >= 2) {
            ((Rotate) camera.getTransforms().get(0)).setAngle(yaw);
            ((Rotate) camera.getTransforms().get(1)).setAngle(pitch);
        }

        if (villainModel != null) {
            villainModel.setTranslateX(villain.getTranslateX());
            villainModel.setTranslateZ(villain.getTranslateZ());
        }
    }

    private double normalizeYaw(double valor) {
        while (valor > 180) valor -= 360;
        while (valor < -180) valor += 360;
        return valor;
    }

    private void actualizarHud() {
        hudHeroe.setText("Héroe: " + Math.max(0, vidaHeroe) + "  Especial: " + cargasEspeciales);
        hudVillano.setText("Villano: " + Math.max(0, vidaVillano) + "  Rayos: " + rayosDisponibles);
        int segundos = tiempoPartida / 60;
        hudTiempo.setText(String.format("%02d:%02d", segundos / 60, segundos % 60));
    }

    private void terminar(boolean victoria) {
        estado = Estado.RESULTADO;
        mira.setVisible(false);
        arma.setVisible(false);
        if (victoria) {
            monedas += 50;
            guardarMonedas();
        }

        VBox panel = new VBox(16);
        panel.setAlignment(Pos.CENTER);
        panel.setMaxSize(420, 280);
        panel.setPadding(new Insets(30));
        panel.setStyle("-fx-background-color: rgba(5, 10, 25, 0.94); -fx-border-color: " + (victoria ? "cyan" : "crimson") + "; -fx-border-width: 2;");

        Label titulo = new Label(victoria ? "¡VICTORIA!" : "DERROTA");
        titulo.setTextFill(victoria ? Color.CYAN : Color.ORANGERED);
        titulo.setFont(Font.font("Consolas", 30));
        Label recompensa = new Label(victoria ? "Recompensa: +50 monedas" : "Inténtalo de nuevo");
        recompensa.setTextFill(Color.WHITE);
        Button volver = boton("Volver al menú");
        volver.setOnAction(e -> mostrarPrincipal());
        panel.getChildren().addAll(titulo, recompensa, volver);
        reemplazarPantalla(panel);
        pantalla.setVisible(true);
    }

    private void reproducir(String nombre, double decibelios) {
        new Thread(() -> {
            try {
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(resolverWav(nombre));
                AudioFormat formato = audioIn.getFormat();
                if (formato.getEncoding() != AudioFormat.Encoding.PCM_SIGNED || formato.getSampleSizeInBits() != 16) {
                    AudioFormat convertido = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED,
                            formato.getSampleRate(), 16, formato.getChannels(),
                            formato.getChannels() * 2, formato.getSampleRate(), false);
                    audioIn = AudioSystem.getAudioInputStream(convertido, audioIn);
                }
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);
                try {
                    FloatControl control = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                    control.setValue((float) decibelios);
                } catch (Exception ignored) {}
                clip.start();
            } catch (Exception ex) {
                System.out.println("No se pudo reproducir " + nombre + ": " + ex.getMessage());
            }
        }, "audio-" + nombre).start();
    }

    private File resolverWav(String nombre) {
        Path actual = Paths.get(System.getProperty("user.dir", ".")).toAbsolutePath().normalize();
        List<Path> candidatos = List.of(
                actual.resolve(nombre),
                actual.resolve("../JavaApplication1").resolve(nombre),
                actual.resolve("JavaApplication1").resolve(nombre));
        for (Path candidato : candidatos) {
            if (Files.isRegularFile(candidato)) return candidato.toFile();
        }
        return actual.resolve(nombre).toFile();
    }

    private int cargarMonedas() {
        try {
            Path archivo = Paths.get("partida_guardada.txt");
            if (!Files.isRegularFile(archivo)) archivo = Paths.get("../JavaApplication1/partida_guardada.txt");
            if (Files.isRegularFile(archivo)) return Integer.parseInt(Files.readString(archivo).trim());
        } catch (Exception ignored) {}
        return 0;
    }

    private void guardarMonedas() {
        try {
            Files.writeString(Paths.get("partida_guardada.txt"), Integer.toString(monedas));
        } catch (Exception ex) {
            System.out.println("No se pudo guardar la moneda: " + ex.getMessage());
        }
    }

    private void crearInterfazFPS() {
        mira = new Pane();
        mira.setMouseTransparent(true);
        mira.setPickOnBounds(false);

        Circle centro = new Circle(500, 380, 3);
        centro.setFill(Color.rgb(120, 255, 255));
        Line arriba = new Line(500, 355, 500, 370);
        Line abajo = new Line(500, 390, 500, 405);
        Line izquierda = new Line(475, 380, 490, 380);
        Line derecha = new Line(510, 380, 525, 380);
        for (Node linea : new Node[]{arriba, abajo, izquierda, derecha}) {
            ((Line) linea).setStroke(Color.rgb(120, 255, 255, 0.95));
            ((Line) linea).setStrokeWidth(2);
        }
        mira.getChildren().addAll(centro, arriba, abajo, izquierda, derecha);

        arma = new Pane();
        arma.setMouseTransparent(true);
        arma.setPickOnBounds(false);
        Rectangle cañon = new Rectangle(810, 610, 130, 38);
        cañon.setFill(Color.rgb(28, 35, 45));
        cañon.setStroke(Color.rgb(100, 220, 255));
        cañon.setStrokeWidth(2);
        Rectangle cuerpo = new Rectangle(700, 630, 190, 95);
        cuerpo.setArcWidth(35);
        cuerpo.setArcHeight(35);
        cuerpo.setFill(Color.rgb(18, 24, 32));
        cuerpo.setStroke(Color.rgb(70, 180, 220));
        cuerpo.setStrokeWidth(2);
        Rectangle empuñadura = new Rectangle(735, 710, 55, 70);
        empuñadura.setRotate(-8);
        empuñadura.setFill(Color.rgb(12, 15, 20));
        empuñadura.setStroke(Color.rgb(70, 180, 220));
        arma.getChildren().addAll(cuerpo, cañon, empuñadura);

        mira.setVisible(false);
        arma.setVisible(false);
    }

    private Group crearModeloVillano() {
        Group modelo = new Group();

        Box cuerpo = new Box(55, 90, 35);
        cuerpo.setTranslateY(-105);
        cuerpo.setMaterial(new PhongMaterial(Color.rgb(120, 15, 25)));

        Sphere cabeza = new Sphere(28);
        cabeza.setTranslateY(-175);
        cabeza.setMaterial(new PhongMaterial(Color.rgb(195, 120, 90)));

        Cylinder ojos = new Cylinder(6, 8);
        ojos.setTranslateY(-175);
        ojos.setTranslateZ(-27);
        ojos.setRotationAxis(javafx.geometry.Point3D.ZERO.add(0, 0, 1));
        ojos.setRotate(90);
        ojos.setMaterial(new PhongMaterial(Color.CYAN));

        Box pierna1 = new Box(18, 65, 18);
        pierna1.setTranslateX(-16);
        pierna1.setTranslateY(-32);
        pierna1.setMaterial(new PhongMaterial(Color.rgb(45, 45, 55)));

        Box pierna2 = new Box(18, 65, 18);
        pierna2.setTranslateX(16);
        pierna2.setTranslateY(-32);
        pierna2.setMaterial(new PhongMaterial(Color.rgb(45, 45, 55)));

        modelo.getChildren().addAll(cuerpo, cabeza, ojos, pierna1, pierna2);
        modelo.setTranslateX(villain.getTranslateX());
        modelo.setTranslateZ(villain.getTranslateZ());
        return modelo;
    }

    private static class Projectile {
        final Node node;
        final double vx;
        final double vz;
        final boolean desdeVillano;
        final boolean especial;
        int vida;

        Projectile(Node node, double vx, double vz, boolean desdeVillano, boolean especial) {
            this(node, vx, vz, desdeVillano, especial, 180);
        }

        Projectile(Node node, double vx, double vz, boolean desdeVillano, boolean especial, int vida) {
            this.node = node;
            this.vx = vx;
            this.vz = vz;
            this.desdeVillano = desdeVillano;
            this.especial = especial;
            this.vida = vida;
        }
    }

    private static class PowerUp3D {
        final Node node;
        int vida = 900;
        PowerUp3D(Node node) { this.node = node; }
    }

    private static class Minion3D {
        final Node node;
        Minion3D(Node node) { this.node = node; }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
