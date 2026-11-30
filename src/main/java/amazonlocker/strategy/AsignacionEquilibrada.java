package amazonlocker.strategy;

import amazonlocker.composite.Casillero;
import amazonlocker.composite.ElementoLocker;
import amazonlocker.composite.Tamano;
import amazonlocker.composite.Taquilla;
import amazonlocker.iterator.Iterator;

/**
 * Rol CONCRETE STRATEGY.
 *
 * Reparte la carga entre las taquillas de una red: de todos los casilleros
 * libres del tamaño pedido, elige el de la taquilla menos ocupada. Así no se
 * llena primero la taquilla T1 mientras las demás siguen vacías.
 *
 * Usa datos (la ocupación de cada taquilla) que el centro de reparto no
 * necesita conocer: quedan encapsulados en la estrategia.
 */
public class AsignacionEquilibrada implements EstrategiaAsignacion {

    @Override
    public Casillero elegirCasillero(ElementoLocker zona, Tamano tamano) {
        Casillero mejor = null;
        double menorOcupacion = Double.MAX_VALUE;

        Iterator<Casillero> it = zona.createCasilleroIterator();
        for (it.firstElement(); it.hasMoreElements(); it.nextElement()) {
            Casillero c = it.currentElement();
            if (c.estaLibre() && c.getTamano() == tamano) {
                double ocupacion = ocupacion(taquillaDe(c, zona));
                if (ocupacion < menorOcupacion) {   // en empate se queda el primero
                    menorOcupacion = ocupacion;
                    mejor = c;
                }
            }
        }
        return mejor;
    }

    /** Taquilla que contiene al casillero (o la propia zona si no hay ninguna por encima). */
    private ElementoLocker taquillaDe(Casillero casillero, ElementoLocker zona) {
        for (ElementoLocker e = casillero; e != null && e != zona; e = e.getPadre()) {
            if (e instanceof Taquilla) {
                return e;
            }
        }
        return zona;
    }

    private double ocupacion(ElementoLocker elemento) {
        int total = elemento.getTotalCasilleros();
        return (double) (total - elemento.getCasillerosLibres()) / total;
    }

    @Override
    public String getNombre() {
        return "Equilibrada";
    }
}
