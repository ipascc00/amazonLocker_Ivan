package amazonlocker.strategy;

import amazonlocker.composite.Casillero;
import amazonlocker.composite.ElementoLocker;
import amazonlocker.composite.Tamano;

/**
 * Rol STRATEGY del patrón Strategy.
 *
 * Declara la interfaz común a la familia de algoritmos que deciden en qué
 * casillero se deja un paquete. El contexto ({@code CentroReparto}) solo
 * conoce esta interfaz, así que el algoritmo se puede cambiar sin tocarlo.
 */
public interface EstrategiaAsignacion {

    /**
     * Elige un casillero libre dentro de {@code zona} para un paquete del
     * tamaño indicado. No deposita el paquete: solo decide dónde.
     *
     * @return el casillero elegido o {@code null} si no hay hueco
     */
    Casillero elegirCasillero(ElementoLocker zona, Tamano tamano);

    /** Nombre de la estrategia (para mostrarla en la demo). */
    String getNombre();
}
