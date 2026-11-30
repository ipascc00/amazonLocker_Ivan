package amazonlocker.decorator;

/**
 * Rol CONCRETE DECORATOR.
 *
 * Envía un SMS al cliente con el código de recogida. Además de cambiar la
 * descripción y el coste, añade un comportamiento nuevo (addedBehavior):
 * {@link #generarSms(String)}.
 */
public class AvisoSmsDecorator extends EnvioDecorator {

    public static final double PRECIO = 0.25;

    private final String telefono;

    public AvisoSmsDecorator(Envio envio, String telefono) {
        super(envio);
        if (telefono == null || !telefono.matches("[0-9]{9}")) {
            throw new IllegalArgumentException("Teléfono no válido: " + telefono);
        }
        this.telefono = telefono;
    }

    public String getTelefono() {
        return telefono;
    }

    @Override
    public String getDescripcion() {
        return envio.getDescripcion() + " + aviso SMS";
    }

    @Override
    public double getCoste() {
        return envio.getCoste() + PRECIO;
    }

    /** Texto del SMS que recibe el cliente cuando su paquete llega al casillero. */
    public String generarSms(String rutaCasillero) {
        return "SMS a " + telefono + ": tu paquete " + getCodigo() + " está en " + rutaCasillero
                + ". Tienes " + getDiasCustodia() + " días para recogerlo.";
    }
}
