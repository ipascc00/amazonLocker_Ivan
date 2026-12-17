package amazonlocker.factorymethod;

import amazonlocker.composite.CentroReparto;
import amazonlocker.composite.Tamano;
import amazonlocker.decorator.AvisoSmsDecorator;
import amazonlocker.decorator.Envio;
import amazonlocker.decorator.EnvioBasico;
import amazonlocker.decorator.SeguroDecorator;

/**
 * Rol CONCRETE CREATOR del patrón Factory Method.
 *
 * Servicio premium: todos los envíos llevan seguro y aviso por SMS al
 * cliente. El método factoría monta el envío ya decorado (patrón
 * Decorator), así el Creator no sabe nada de decoradores.
 */
public class ServicioEnvioPremium extends ServicioEnvio {

    /** Valor que se asegura en todos los envíos premium, en euros. */
    public static final double VALOR_ASEGURADO = 100;

    private final String telefono;

    public ServicioEnvioPremium(CentroReparto centro, String telefono) {
        super(centro);
        if (telefono == null || !telefono.matches("[0-9]{9}")) {
            throw new IllegalArgumentException("Teléfono no válido: " + telefono);
        }
        this.telefono = telefono;
    }

    @Override
    protected Envio crearEnvio(String codigo, Tamano tamano) {
        Envio envio = new EnvioBasico(codigo, tamano);
        envio = new SeguroDecorator(envio, VALOR_ASEGURADO);
        return new AvisoSmsDecorator(envio, telefono);
    }

    @Override
    public String getNombre() {
        return "premium";
    }
}
