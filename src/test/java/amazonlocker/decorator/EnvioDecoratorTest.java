package amazonlocker.decorator;

import amazonlocker.composite.Casillero;
import amazonlocker.composite.CentroReparto;
import amazonlocker.composite.Columna;
import amazonlocker.composite.Tamano;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnvioDecoratorTest {

    private static final double DELTA = 1e-9;

    // ---------------- ConcreteComponent ----------------

    @Test
    void envioBasicoCuestaSegunElTamano() {
        assertEquals(1.50, new EnvioBasico("P1", Tamano.PEQUENO).getCoste(), DELTA);
        assertEquals(2.50, new EnvioBasico("P2", Tamano.MEDIANO).getCoste(), DELTA);
        assertEquals(3.50, new EnvioBasico("P3", Tamano.GRANDE).getCoste(), DELTA);
    }

    @Test
    void envioBasico() {
        Envio envio = new EnvioBasico("PKG-1", Tamano.MEDIANO);
        assertEquals("PKG-1", envio.getCodigo());
        assertEquals(Tamano.MEDIANO, envio.getTamano());
        assertEquals("Envío PKG-1 (MEDIANO)", envio.getDescripcion());
        assertEquals(3, envio.getDiasCustodia());
    }

    @Test
    void envioBasicoValidaSusDatos() {
        assertThrows(IllegalArgumentException.class, () -> new EnvioBasico(" ", Tamano.GRANDE));
        assertThrows(IllegalArgumentException.class, () -> new EnvioBasico("P1", null));
    }

    // ---------------- ConcreteDecorators ----------------

    @Test
    void seguroSumaElDosPorCientoConMinimo() {
        Envio base = new EnvioBasico("P1", Tamano.PEQUENO);
        assertEquals(1.50 + 4.00, new SeguroDecorator(base, 200).getCoste(), DELTA);
        assertEquals(1.50 + 1.00, new SeguroDecorator(base, 10).getCoste(), DELTA);   // mínimo
        assertThrows(IllegalArgumentException.class, () -> new SeguroDecorator(base, 0));
    }

    @Test
    void custodiaAmpliadaSumaDiasYCoste() {
        Envio envio = new CustodiaAmpliadaDecorator(new EnvioBasico("P1", Tamano.GRANDE), 4);
        assertEquals(7, envio.getDiasCustodia());
        assertEquals(3.50 + 2.00, envio.getCoste(), DELTA);
        assertEquals("Envío P1 (GRANDE) + 4 días más de custodia", envio.getDescripcion());
        assertThrows(IllegalArgumentException.class,
                () -> new CustodiaAmpliadaDecorator(new EnvioBasico("P1", Tamano.GRANDE), 0));
    }

    @Test
    void avisoSmsAnadeComportamiento() {
        AvisoSmsDecorator sms = new AvisoSmsDecorator(new EnvioBasico("P1", Tamano.MEDIANO), "600123456");
        assertEquals(2.75, sms.getCoste(), DELTA);
        assertEquals("SMS a 600123456: tu paquete P1 está en T1-B1. Tienes 3 días para recogerlo.",
                sms.generarSms("T1-B1"));
        assertThrows(IllegalArgumentException.class,
                () -> new AvisoSmsDecorator(new EnvioBasico("P1", Tamano.MEDIANO), "123"));
    }

    @Test
    void noSePuedeDecorarNull() {
        assertThrows(IllegalArgumentException.class, () -> new SeguroDecorator(null, 50));
    }

    // ---------------- Composición dinámica ----------------

    @Test
    void losDecoradoresSeEncadenanYAcumulan() {
        Envio envio = new EnvioBasico("P1", Tamano.MEDIANO);          // 2.50, 3 días
        envio = new SeguroDecorator(envio, 100);                       // +2.00
        envio = new CustodiaAmpliadaDecorator(envio, 2);               // +1.00, +2 días
        envio = new AvisoSmsDecorator(envio, "600123456");             // +0.25

        assertEquals(5.75, envio.getCoste(), DELTA);
        assertEquals(5, envio.getDiasCustodia());
        assertEquals("Envío P1 (MEDIANO)" + String.format(" + seguro (%.2f €)", 100.0)
                + " + 2 días más de custodia + aviso SMS", envio.getDescripcion());
        // el código y el tamaño llegan intactos desde el componente
        assertEquals("P1", envio.getCodigo());
        assertEquals(Tamano.MEDIANO, envio.getTamano());
    }

    @Test
    void elMismoDecoradorSePuedeAplicarDosVeces() {
        Envio envio = new CustodiaAmpliadaDecorator(
                new CustodiaAmpliadaDecorator(new EnvioBasico("P1", Tamano.PEQUENO), 1), 2);
        assertEquals(6, envio.getDiasCustodia());
    }

    @Test
    void elDecoradorNoEsElMismoObjetoQueElComponente() {
        Envio base = new EnvioBasico("P1", Tamano.PEQUENO);
        Envio decorado = new SeguroDecorator(base, 50);
        assertNotSame(base, decorado);
        assertEquals(1.50, base.getCoste(), DELTA);   // el componente no cambia
    }

    @Test
    void elCentroAsignaUnEnvioDecoradoComoCualquierEnvio() {
        Columna columna = new Columna("Col");
        columna.add(new Casillero("A1", Tamano.PEQUENO));
        columna.add(new Casillero("A2", Tamano.GRANDE));

        Envio envio = new AvisoSmsDecorator(
                new SeguroDecorator(new EnvioBasico("PKG-9", Tamano.GRANDE), 80), "600123456");
        Casillero asignado = new CentroReparto().asignarPaquete(columna, envio);
        assertEquals("A2", asignado.getId());
        assertEquals("PKG-9", asignado.getPaquete());
    }
}
