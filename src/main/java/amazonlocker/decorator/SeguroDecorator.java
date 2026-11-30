package amazonlocker.decorator;

/**
 * Rol CONCRETE DECORATOR.
 *
 * Añade un seguro: cuesta el 2 % del valor declarado (mínimo 1 €).
 * El valor declarado es el estado añadido (addedState) del decorador.
 */
public class SeguroDecorator extends EnvioDecorator {

    private static final double PORCENTAJE = 0.02;
    private static final double MINIMO = 1.00;

    private final double valorDeclarado;

    public SeguroDecorator(Envio envio, double valorDeclarado) {
        super(envio);
        if (valorDeclarado <= 0) {
            throw new IllegalArgumentException("El valor declarado debe ser positivo");
        }
        this.valorDeclarado = valorDeclarado;
    }

    public double getValorDeclarado() {
        return valorDeclarado;
    }

    private double getPrecioSeguro() {
        return Math.max(MINIMO, valorDeclarado * PORCENTAJE);
    }

    @Override
    public String getDescripcion() {
        return envio.getDescripcion() + String.format(" + seguro (%.2f €)", valorDeclarado);
    }

    @Override
    public double getCoste() {
        return envio.getCoste() + getPrecioSeguro();
    }
}
