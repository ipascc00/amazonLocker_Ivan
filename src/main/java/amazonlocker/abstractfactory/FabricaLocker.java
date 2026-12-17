package amazonlocker.abstractfactory;

import amazonlocker.composite.Casillero;
import amazonlocker.composite.Columna;
import amazonlocker.composite.Tamano;
import amazonlocker.composite.Taquilla;

/**
 * Rol ABSTRACT FACTORY del patrón Abstract Factory.
 *
 * Declara la interfaz para crear una FAMILIA de partes de un locker que
 * están hechas para usarse juntas: taquilla, columna y casillero. Cada
 * fábrica concreta crea una familia (estándar o refrigerada) y garantiza
 * que no se mezclan: una taquilla refrigerada solo lleva columnas y
 * casilleros refrigerados.
 *
 * Cada método de creación es un factory method que redefinen las fábricas
 * concretas. Las fábricas concretas son además SINGLETON: no tienen estado,
 * así que basta con una instancia de cada una.
 */
public abstract class FabricaLocker {

    public static final String ESTANDAR = "ESTANDAR";
    public static final String REFRIGERADA = "REFRIGERADA";

    protected FabricaLocker() {
    }

    /**
     * Punto de acceso global a la fábrica del tipo indicado (como el
     * {@code getInstance(String type)} del ejemplo del laberinto). Siempre
     * devuelve la única instancia de la fábrica concreta correspondiente.
     */
    public static FabricaLocker getInstance(String tipo) {
        if (REFRIGERADA.equalsIgnoreCase(tipo)) {
            return FabricaLockerRefrigerada.getInstance();
        }
        if (tipo == null || ESTANDAR.equalsIgnoreCase(tipo)) {
            return FabricaLockerEstandar.getInstance();
        }
        throw new IllegalArgumentException("Tipo de fábrica desconocido: " + tipo);
    }

    public abstract Taquilla crearTaquilla(String id, String ubicacion);

    public abstract Columna crearColumna(String id);

    public abstract Casillero crearCasillero(String id, Tamano tamano);

    /** Nombre de la familia de productos (para mostrarlo en la demo). */
    public abstract String getNombre();
}
