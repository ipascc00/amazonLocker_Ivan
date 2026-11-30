package amazonlocker.decorator;

/**
 * Rol CONCRETE DECORATOR.
 *
 * Amplía los días que el paquete se guarda en el casillero, a 0,50 € por día.
 */
public class CustodiaAmpliadaDecorator extends EnvioDecorator {

    public static final double PRECIO_DIA = 0.50;

    private final int diasExtra;

    public CustodiaAmpliadaDecorator(Envio envio, int diasExtra) {
        super(envio);
        if (diasExtra <= 0) {
            throw new IllegalArgumentException("Los días extra deben ser positivos");
        }
        this.diasExtra = diasExtra;
    }

    @Override
    public String getDescripcion() {
        return envio.getDescripcion() + " + " + diasExtra + " días más de custodia";
    }

    @Override
    public double getCoste() {
        return envio.getCoste() + diasExtra * PRECIO_DIA;
    }

    @Override
    public int getDiasCustodia() {
        return envio.getDiasCustodia() + diasExtra;
    }
}
