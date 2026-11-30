package amazonlocker.strategy;

import amazonlocker.composite.Casillero;
import amazonlocker.composite.ElementoLocker;
import amazonlocker.composite.Tamano;

/**
 * Rol CONCRETE STRATEGY.
 *
 * Busca un casillero del tamaño exacto y, si no queda ninguno, prueba con el
 * siguiente tamaño mayor (un paquete pequeño cabe en un casillero mediano).
 * Así se rechazan menos paquetes cuando la taquilla está casi llena.
 */
public class AsignacionTamanoSuperior implements EstrategiaAsignacion {

    @Override
    public Casillero elegirCasillero(ElementoLocker zona, Tamano tamano) {
        Tamano[] tamanos = Tamano.values();   // ordenados de menor a mayor
        for (int i = tamano.ordinal(); i < tamanos.length; i++) {
            Casillero casillero = zona.buscarCasilleroLibre(tamanos[i]);
            if (casillero != null) {
                return casillero;
            }
        }
        return null;
    }

    @Override
    public String getNombre() {
        return "Tamaño superior";
    }
}
