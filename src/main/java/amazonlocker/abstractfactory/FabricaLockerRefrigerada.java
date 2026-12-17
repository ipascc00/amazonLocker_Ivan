package amazonlocker.abstractfactory;

import amazonlocker.composite.Casillero;
import amazonlocker.composite.Columna;
import amazonlocker.composite.Tamano;
import amazonlocker.composite.Taquilla;

/**
 * Rol CONCRETE FACTORY del patrón Abstract Factory y SINGLETON.
 *
 * Crea la familia refrigerada (lockers para la compra de Amazon Fresh):
 * {@link TaquillaRefrigerada}, {@link ColumnaRefrigerada} y
 * {@link CasilleroRefrigerado}. Las tres piezas solo encajan entre sí.
 *
 * Igual que {@link FabricaLockerEstandar}, tiene una única instancia a la
 * que se accede con {@link #getInstance()}.
 */
public final class FabricaLockerRefrigerada extends FabricaLocker {

    private static FabricaLockerRefrigerada instancia;

    private FabricaLockerRefrigerada() {
    }

    public static FabricaLockerRefrigerada getInstance() {
        if (instancia == null) {
            instancia = new FabricaLockerRefrigerada();
        }
        return instancia;
    }

    @Override
    public Taquilla crearTaquilla(String id, String ubicacion) {
        return new TaquillaRefrigerada(id, ubicacion);
    }

    @Override
    public Columna crearColumna(String id) {
        return new ColumnaRefrigerada(id);
    }

    @Override
    public Casillero crearCasillero(String id, Tamano tamano) {
        return new CasilleroRefrigerado(id, tamano);
    }

    @Override
    public String getNombre() {
        return "refrigerada";
    }
}
