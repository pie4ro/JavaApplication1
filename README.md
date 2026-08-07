# ¡El Villano de Valle Oculto!

Un videojuego de acción y disparos en 2D desarrollado en Java utilizando Swing, estructurado mediante programación orientada a objetos, control de hilos independientes para audio, inteligencia artificial y persistencia de datos local.

---

## Características Principales

* **Modos de Juego:**
  * **1 Jugador (Contra Bot):** Enfréntate a una inteligencia artificial avanzada que persigue al héroe, esquiva obstáculos, calcula líneas de visión y activa escudos defensivos automáticamente.
  * **2 Jugadores (1v1 local):** Modo competitivo donde un jugador controla al Héroe y el otro al Villano simultáneamente.
* **Sistema de Niveles:**
  * **Nivel 1:** Combate táctico con muros y obstáculos de cobertura.
  * **Nivel 2:** Entorno desafiante con zonas de ácido tóxico que infligen daño continuo por ticks.
* **Poderes e Ítems Recolectables:**
  * **Power-Ups (Bolas Amarillas):** Otorga cargas de disparos especiales (proyectiles 3 veces más grandes que hacen más daño).
  * **Botiquines:** Curan 25 puntos de vida con reproducción de audio optimizada mediante caché en RAM.
  * **Botas de Velocidad:** Incrementan temporalmente la velocidad de movimiento del héroe con sonido instantáneo.
  * **Metralletas:** Activan un modo de disparo rápido por ráfagas durante un tiempo limitado.
* **Mecánicas Avanzadas del Villano:**
  * **Escudo Defensivo:** Una burbuja protectora que lo vuelve invulnerable temporalmente (se activa automáticamente bajo 50 de vida contra el bot, o presionando la tecla **G** en modo 1v1).
  * **Rayo Láser Independiente:** Cada 3 impactos exitosos de proyectiles normales al héroe, el villano acumula cargas de rayos láser independientes que puede disparar con la letra **H** (hacen 10 de daño).
  * **Modo Furia:** Al bajar del 25% de vida, el villano incrementa su velocidad de movimiento (un 15% en Nivel 1 y un 30% en Nivel 2) y reduce sus tiempos de recarga a la mitad.
  * **Invocación de Minions (Esbirros):** Tras transcurrir 1 minuto de partida, el villano puede invocar esbirros con la tecla **R** (tienen 20 de vida, persiguen al héroe y quitan 2 de vida por contacto, con tiempos de reaparición que aumentan progresivamente un 2% cada vez).
* **Tienda, Economía y Personalización (Inventario):**
  * Al derrotar al villano, se otorgan **50 monedas** de recompensa que se guardan automáticamente en un archivo de texto local (`partida_guardada.txt`) gracias al sistema de persistencia.
  * Una **Tienda de Accesorios** interactiva donde puedes comprar y equipar/desequipar objetos visuales para tu personaje:
    * **Peluca** (50 monedas)
    * **Ojos Láser** (30 monedas)
    * **Traje Dorado** (100 monedas)
  * Vista previa interactiva del héroe en tiempo real dentro del menú de la tienda reflejando los accesorios equipados.
* **Sistema de Audio Independiente:** Todos los efectos de sonido (`disparos.wav`, `poder.wav`, `fast.wav`, `curacion.wav`, `ametralladora.wav`, `disparovillano.wav`, `rayo.wav`) corren en hilos separados y con control de volumen (`Master Gain`) para evitar bloqueos y retardos en el bucle principal del juego.

---

## Controles del Juego

### Controles del Héroe:
* **Movimiento:** Teclas de Flechas (`Arriba`, `Abajo`, `Izquierda`, `Derecha`)
* **Disparo Normal:** Tecla `M`
* **Disparo Especial:** Tecla `B`
* **Activar Escudo:** Tecla `N`

### Controles del Villano (Modo 2 Jugadores 1v1):
* **Movimiento:** Teclas `W`, `A`, `S`, `D`
* **Disparo Normal:** Tecla `F`
* **Activar Escudo:** Tecla `G`
* **Disparar Rayo Láser:** Tecla `H`
* **Lanzar Minion:** Tecla `R` (disponible tras el primer minuto de juego)

---

## Estructura del Proyecto (Clases)

El código fuente está organizado dentro del paquete `javaapplication1` mediante las siguientes clases:
1. **`VentanaJuego.java`**: Panel principal, bucle del juego (`ActionListener`), manejo de estados de pantallas (menús, niveles, tienda), renderizado gráfico (`paintComponent`) y gestor de eventos de teclado y mouse.
2. **`Heroe.java`**: Gestiona la lógica del personaje principal, movimiento, colisiones, estados de poder, metralleta, escudo y renderizado con accesorios.
3. **`Villano.java`**: Gestiona la inteligencia artificial del bot, la IA de persecución, disparos, modo furia, salud y esbirros.
4. **`Tienda.java`**: Gestiona la economía de monedas, el estado de compra/equipo de los accesorios y la persistencia de guardado en archivo local.
5. **`Minion.java`**: Controla el comportamiento de persecución a distancia prudente y la salud de los esbirros.
6. **`RayoLaser.java`**: Define la física y renderizado de los rayos láser independientes.
7. **`Proyectil.java` / `ProyectilEspecial.java` / `ProyectilVillano.java`**: Clases para los diferentes tipos de proyectiles del juego.
8. **`Botiquin.java` / `BotasVelocidad.java` / `Metralleta.java` / `PowerUp.java`**: Objetos interactivos y mejoras que aparecen aleatoriamente en el mapa.
9. **`Obstaculo.java` / `ZonaAcido.java`**: Elementos estáticos y ambientales de los niveles 1 y 2.

---

## Cómo Ejecutar el Proyecto en Visual Studio Code

1. Asegúrate de tener instalado **Java JDK** y el **Extension Pack for Java** en Visual Studio Code.
2. Clona o descarga este repositorio en tu computadora.
3. Abre la carpeta del proyecto en VS Code.
4. Asegúrate de tener los archivos de audio en formato `.wav` en la carpeta raíz del proyecto (junto a la estructura de paquetes).
5. Abre el archivo `VentanaJuego.java` y haz clic en el botón **Run** (o presiona `F5`) que aparece sobre el método `main`.
---
## `Más modos mas adelante...`