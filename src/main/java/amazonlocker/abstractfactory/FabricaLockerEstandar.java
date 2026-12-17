package amazonlocker.abstractfactory;

import amazonlocker.composite.Casillero;
import amazonlocker.composite.Columna;
import amazonlocker.composite.Tamano;
import amazonlocker.composite.Taquilla;

/**
 * Rol CONCRETE FACTORY del patrón Abstract Factory y SINGLETON.
 *
 * Crea la familia estándar: taquillas, columnas y casilleros normales, a
 * temperatura ambiente.
 *
 * El constructor es privado: la única forma de obtener la fábrica es
 * {@link #getInstance()}, que la crea la primera vez que se pide
 * (inicialización perezosa) y después devuelve siempre la misma.
 */
public final class FabricaLockerEstandar extends FabricaLocker {

    private static FabricaLockerEstandar instancia;

    private FabricaLockerEstandar() {
    }

    public static FabricaLockerEstandar getInstance() {
        if (instancia == null) {
            instancia = new FabricaLockerEstandar();
        }
        return instancia;
    }

    @Override
    public Taquilla crearTaquilla(String id, String ubicacion) {
        return new Taquilla(id, ubicacion);
    }

    @Override
    public Columna crearColumna(String id) {
        return new Columna(id);
    }

    @Override
    public Casillero crearCasillero(String id, Tamano tamano) {
        return new Casillero(id, tamano);
    }

    @Override
    public String getNombre() {
        return "estándar";
    }
}
