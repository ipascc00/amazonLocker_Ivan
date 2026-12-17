package amazonlocker.factorymethod;

import amazonlocker.composite.CentroReparto;
import amazonlocker.composite.Tamano;
import amazonlocker.decorator.Envio;
import amazonlocker.decorator.EnvioBasico;

/**
 * Rol CONCRETE CREATOR del patrón Factory Method.
 *
 * Servicio normal: el método factoría crea un {@link EnvioBasico}, sin
 * servicios extra.
 */
public class ServicioEnvioEstandar extends ServicioEnvio {

    public ServicioEnvioEstandar(CentroReparto centro) {
        super(centro);
    }

    @Override
    protected Envio crearEnvio(String codigo, Tamano tamano) {
        return new EnvioBasico(codigo, tamano);
    }

    @Override
    public String getNombre() {
        return "estándar";
    }
}
