package amazonlocker.strategy;

import amazonlocker.composite.Casillero;
import amazonlocker.composite.ElementoLocker;
import amazonlocker.composite.Tamano;

/**
 * Rol CONCRETE STRATEGY.
 *
 * El primer casillero libre del tamaño exacto, recorriendo el árbol en orden.
 * Es la estrategia por defecto del centro de reparto y la más rápida.
 */
public class AsignacionPrimerLibre implements EstrategiaAsignacion {

    @Override
    public Casillero elegirCasillero(ElementoLocker zona, Tamano tamano) {
        return zona.buscarCasilleroLibre(tamano);
    }

    @Override
    public String getNombre() {
        return "Primer libre";
    }
}
