package amazonlocker.decorator;

import amazonlocker.composite.Tamano;

/**
 * Rol CONCRETE COMPONENT.
 *
 * Envío estándar a un locker: el precio depende del tamaño del casillero y
 * el paquete se guarda 3 días.
 */
public class EnvioBasico implements Envio {

    public static final int DIAS_CUSTODIA = 3;

    private final String codigo;
    private final Tamano tamano;

    public EnvioBasico(String codigo, Tamano tamano) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Código de paquete no válido");
        }
        if (tamano == null) {
            throw new IllegalArgumentException("El tamaño no puede ser nulo");
        }
        this.codigo = codigo;
        this.tamano = tamano;
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    @Override
    public Tamano getTamano() {
        return tamano;
    }

    @Override
    public String getDescripcion() {
        return "Envío " + codigo + " (" + tamano + ")";
    }

    @Override
    public double getCoste() {
        switch (tamano) {
            case PEQUENO: return 1.50;
            case MEDIANO: return 2.50;
            default:      return 3.50;
        }
    }

    @Override
    public int getDiasCustodia() {
        return DIAS_CUSTODIA;
    }
}
