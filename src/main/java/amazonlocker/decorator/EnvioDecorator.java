package amazonlocker.decorator;

import amazonlocker.composite.Tamano;

/**
 * Rol DECORATOR del patrón Decorator.
 *
 * Mantiene una referencia al envío que decora y tiene su misma interfaz.
 * Por defecto reenvía todas las peticiones al envío decorado
 * ({@code envio.operacion()}); cada decorador concreto sobrescribe solo lo
 * que cambia y añade su parte.
 */
public abstract class EnvioDecorator implements Envio {

    protected final Envio envio;

    protected EnvioDecorator(Envio envio) {
        if (envio == null) {
            throw new IllegalArgumentException("El envío a decorar no puede ser nulo");
        }
        this.envio = envio;
    }

    @Override
    public String getCodigo() {
        return envio.getCodigo();
    }

    @Override
    public Tamano getTamano() {
        return envio.getTamano();
    }

    @Override
    public String getDescripcion() {
        return envio.getDescripcion();
    }

    @Override
    public double getCoste() {
        return envio.getCoste();
    }

    @Override
    public int getDiasCustodia() {
        return envio.getDiasCustodia();
    }
}
