package amazonlocker.factorymethod;

import amazonlocker.composite.Casillero;
import amazonlocker.composite.CentroReparto;
import amazonlocker.composite.ElementoLocker;
import amazonlocker.composite.Tamano;
import amazonlocker.decorator.Envio;

/**
 * Rol CREATOR del patrón Factory Method.
 *
 * Sabe CUÁNDO hay que crear un envío y qué hacer con él (pedir un casillero
 * al centro de reparto), pero no QUÉ tipo de envío crear: eso lo decide cada
 * subclase redefiniendo el método factoría {@link #crearEnvio}.
 *
 *     Envio envio = crearEnvio(codigo, tamano);
 *     centro.asignarPaquete(zona, envio);
 */
public abstract class ServicioEnvio {

    private final CentroReparto centro;

    protected ServicioEnvio(CentroReparto centro) {
        if (centro == null) {
            throw new IllegalArgumentException("El centro de reparto no puede ser nulo");
        }
        this.centro = centro;
    }

    /**
     * anOperation() del patrón: crea el envío con el método factoría y lo
     * deja en un casillero libre de {@code zona}.
     *
     * @return el envío creado y ya depositado
     * @throws IllegalStateException si no hay casillero libre de ese tamaño
     */
    public Envio enviar(ElementoLocker zona, String codigo, Tamano tamano) {
        Envio envio = crearEnvio(codigo, tamano);
        Casillero casillero = centro.asignarPaquete(zona, envio);
        if (casillero == null) {
            throw new IllegalStateException("No hay casillero " + tamano + " libre en " + zona.getId());
        }
        return envio;
    }

    /** Método factoría: cada servicio decide qué envío concreto se crea. */
    protected abstract Envio crearEnvio(String codigo, Tamano tamano);

    /** Nombre del servicio (para mostrarlo en la demo). */
    public abstract String getNombre();
}
