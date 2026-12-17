package amazonlocker.abstractfactory;

import amazonlocker.composite.Casillero;
import amazonlocker.composite.Tamano;

/**
 * Rol CONCRETE PRODUCT del patrón Abstract Factory (familia refrigerada).
 *
 * Casillero con frío para productos frescos. Lo crea
 * {@link FabricaLockerRefrigerada} y solo se puede colocar en una
 * {@link ColumnaRefrigerada}.
 */
public class CasilleroRefrigerado extends Casillero {

    /** Temperatura a la que se mantiene el casillero, en grados centígrados. */
    public static final int TEMPERATURA = 4;

    public CasilleroRefrigerado(String id, Tamano tamano) {
        super(id, tamano);
    }

    public int getTemperatura() {
        return TEMPERATURA;
    }

    @Override
    public String mostrar(String sangria) {
        return sangria + "[" + getId() + " " + getTamano() + " " + TEMPERATURA + "ºC "
                + (estaLibre() ? "libre" : "ocupado: " + getPaquete()) + "]\n";
    }
}
