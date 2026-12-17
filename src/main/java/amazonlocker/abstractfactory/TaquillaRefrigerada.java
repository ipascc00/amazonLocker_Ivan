package amazonlocker.abstractfactory;

import amazonlocker.composite.ElementoLocker;
import amazonlocker.composite.Taquilla;

/**
 * Rol CONCRETE PRODUCT del patrón Abstract Factory (familia refrigerada).
 *
 * Taquilla para productos frescos: solo admite columnas refrigeradas.
 */
public class TaquillaRefrigerada extends Taquilla {

    public TaquillaRefrigerada(String id, String ubicacion) {
        super(id, ubicacion);
    }

    @Override
    protected boolean admite(ElementoLocker elemento) {
        return elemento instanceof ColumnaRefrigerada;
    }
}
