import javazoom.jl.player.Player;
import java.io.*;
import javax.swing.*;

public class ReproductorAudio {

    private static Player reproductor;
    private static Thread hiloReproduccion;
    private static boolean pausado = false;
    private static final Object lockPausa = new Object();

    //Detener la reproducción
    public static void detener() {
        pausado = false;
        if (reproductor != null) {
            reproductor.close();
            reproductor = null;
        }
        if (hiloReproduccion != null) {
            hiloReproduccion.interrupt();
            hiloReproduccion = null;
        }
        // Despertar el hilo si estaba pausado para que pueda terminar
        synchronized (lockPausa) {
            lockPausa.notifyAll();
        }
    }

    /**
     * Alterna entre pausar y reanudar la reproducción.
     * @return true si quedó pausado, false si se reanudó
     */
    public static boolean togglePausa() {
        if (reproductor == null) {
            return false;
        }
        pausado = !pausado;
        if (!pausado) {
            // Reanudar: despertar el hilo de reproducción
            synchronized (lockPausa) {
                lockPausa.notifyAll();
            }
        }
        return pausado;
    }

    /**
     * Indica si la reproducción está pausada.
     */
    public static boolean isPausado() {
        return pausado;
    }

    //Reproducir el archivo MP3
    public static void reproducir(String nombreArchivo) {
        detener();
        pausado = false;
        try {
            FileInputStream fis = new FileInputStream(nombreArchivo);
            BufferedInputStream bis = new BufferedInputStream(fis);
            reproductor = new Player(bis);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(new JFrame(), e);
            return;
        }

        // Ejecutar en un nuevo hilo la reproducción de la canción
        hiloReproduccion = new Thread() {
            public void run() {
                try {
                    while (!reproductor.isComplete()) {
                        // Si está pausado, esperar hasta que se reanude
                        if (pausado) {
                            synchronized (lockPausa) {
                                while (pausado) {
                                    lockPausa.wait();
                                }
                            }
                        }
                        // Reproducir un frame a la vez
                        if (!reproductor.isComplete()) {
                            reproductor.play(1);
                        }
                    }
                } catch (InterruptedException e) {
                    // El hilo fue interrumpido al detener, salir silenciosamente
                } catch (Exception e) {
                    if (reproductor != null) {
                        JOptionPane.showMessageDialog(new JFrame(), e);
                    }
                }
            }
        };
        hiloReproduccion.start();
    }//reproducir
}
