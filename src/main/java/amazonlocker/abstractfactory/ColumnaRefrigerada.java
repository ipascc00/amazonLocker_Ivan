package amazonlocker.abstractfactory;

import amazonlocker.composite.Columna;
import amazonlocker.composite.ElementoLocker;

/**
 * Rol CONCRETE PRODUCT del patrón Abstract Factory (familia refrigerada).
 *
 * Columna con circuito de frío: solo admite casilleros refrigerados, así
 * no se pueden mezclar productos de familias distintas.
 */
public class ColumnaRefrigerada extends Columna {

    public ColumnaRefrigerada(String id) {
        super(id);
    }

    @Override
    protected boolean admite(ElementoLocker elemento) {
        return elemento instanceof CasilleroRefrigerado;
    }
}
