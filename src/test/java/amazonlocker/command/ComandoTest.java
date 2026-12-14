package amazonlocker.command;

import amazonlocker.builder.ArbolLockerBuilder;
import amazonlocker.builder.DirectorLocker;
import amazonlocker.composite.Casillero;
import amazonlocker.composite.CentroReparto;
import amazonlocker.composite.ElementoLocker;
import amazonlocker.composite.Tamano;
import amazonlocker.strategy.AsignacionEquilibrada;
import amazonlocker.strategy.AsignacionPrimerLibre;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class ComandoTest {

    /** Red con dos taquillas estándar: T1 y T2 (4 pequeños, 3 medianos, 2 grandes cada una). */
    private ElementoLocker red;
    private CentroReparto centro;
    private ConsolaOperador consola;

    @BeforeEach
    void setUp() {
        ArbolLockerBuilder builder = new ArbolLockerBuilder();
        new DirectorLocker(builder).construirRed("Red León", "Campus", "Estación");
        red = builder.getResultado();
        centro = new CentroReparto();
        consola = new ConsolaOperador();
    }

    // ---------------- ComandoDepositar ----------------

    @Test
    void depositarAsignaElPaquete() {
        ComandoDepositar cmd = new ComandoDepositar(centro, red, "P1", Tamano.GRANDE);
        consola.ejecutar(cmd);

        assertEquals("T1-C1", cmd.getCasillero().getId());
        assertEquals("P1", cmd.getCasillero().getPaquete());
        assertEquals(17, red.getCasillerosLibres());
    }

    @Test
    void deshacerDepositarLiberaElCasillero() {
        ComandoDepositar cmd = new ComandoDepositar(centro, red, "P1", Tamano.GRANDE);
        consola.ejecutar(cmd);
        consola.deshacer();

        assertTrue(cmd.getCasillero().estaLibre());
        assertEquals(18, red.getCasillerosLibres());
    }

    @Test
    void rehacerDepositarUsaElMismoCasillero() {
        ComandoDepositar cmd = new ComandoDepositar(centro, red, "P1", Tamano.PEQUENO);
        consola.ejecutar(cmd);
        Casillero original = cmd.getCasillero();
        consola.deshacer();

        // Con la estrategia equilibrada el centro elegiría otro casillero,
        // pero rehacer debe dejar el mismo estado que tras ejecutar.
        centro.setEstrategia(new AsignacionEquilibrada());
        consola.rehacer();

        assertSame(original, cmd.getCasillero());
        assertEquals("P1", original.getPaquete());
    }

    @Test
    void depositarSinHuecoFallaYNoEntraEnElHistorial() {
        for (int i = 0; i < 4; i++) {
            consola.ejecutar(new ComandoDepositar(centro, red, "G" + i, Tamano.GRANDE));
        }
        ComandoDepositar sinHueco = new ComandoDepositar(centro, red, "G4", Tamano.GRANDE);
        assertThrows(IllegalStateException.class, () -> consola.ejecutar(sinHueco));

        consola.deshacer();   // deshace G3, no el fallido
        assertEquals(15, red.getCasillerosLibres());   // 18 - 3 grandes
    }

    @Test
    void noSePuedeDeshacerSiElPaqueteYaNoEsta() {
        ComandoDepositar cmd = new ComandoDepositar(centro, red, "P1", Tamano.GRANDE);
        consola.ejecutar(cmd);
        cmd.getCasillero().retirar();   // alguien lo recoge sin pasar por la consola

        assertThrows(IllegalStateException.class, consola::deshacer);
        assertTrue(consola.puedeDeshacer());   // el comando sigue en la pila
    }

    // ---------------- ComandoRecoger ----------------

    @Test
    void recogerRetiraElPaqueteYDeshacerLoDevuelve() {
        consola.ejecutar(new ComandoDepositar(centro, red, "P1", Tamano.MEDIANO));
        ComandoRecoger recoger = new ComandoRecoger(centro, red, "P1");
        consola.ejecutar(recoger);

        assertTrue(recoger.getCasillero().estaLibre());
        assertNull(centro.localizarPaquete(red, "P1"));

        consola.deshacer();
        assertEquals("P1", recoger.getCasillero().getPaquete());

        consola.rehacer();
        assertTrue(recoger.getCasillero().estaLibre());
    }

    @Test
    void recogerUnPaqueteQueNoEstaFalla() {
        assertThrows(IllegalArgumentException.class,
                () -> consola.ejecutar(new ComandoRecoger(centro, red, "NO-EXISTE")));
        assertFalse(consola.puedeDeshacer());
    }

    // ---------------- ComandoCambiarEstrategia ----------------

    @Test
    void cambiarEstrategiaSeDeshaceYSeRehace() {
        AsignacionEquilibrada equilibrada = new AsignacionEquilibrada();
        consola.ejecutar(new ComandoCambiarEstrategia(centro, equilibrada));
        assertSame(equilibrada, centro.getEstrategia());

        consola.deshacer();
        assertInstanceOf(AsignacionPrimerLibre.class, centro.getEstrategia());

        consola.rehacer();
        assertSame(equilibrada, centro.getEstrategia());
    }

    // ---------------- ComandoMostrarEstado (comando tonto) ----------------

    @Test
    void mostrarEstadoDelegaEnElReceptorYNoSeGuarda() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        Comando mostrar = new ComandoMostrarEstado(red, new PrintStream(buffer));
        consola.ejecutar(mostrar);

        assertEquals(red.mostrar(), buffer.toString());
        assertFalse(consola.puedeDeshacer());
        assertFalse(mostrar instanceof ComandoDeshacible);
    }

    // ---------------- ConsolaOperador (Invoker) ----------------

    @Test
    void deshacerYRehacerVariosNivelesEnOrden() {
        consola.ejecutar(new ComandoDepositar(centro, red, "P1", Tamano.PEQUENO));
        consola.ejecutar(new ComandoDepositar(centro, red, "P2", Tamano.PEQUENO));
        consola.ejecutar(new ComandoDepositar(centro, red, "P3", Tamano.PEQUENO));
        assertEquals(15, red.getCasillerosLibres());

        consola.deshacer();
        consola.deshacer();
        assertNull(centro.localizarPaquete(red, "P3"));
        assertNull(centro.localizarPaquete(red, "P2"));
        assertNotNull(centro.localizarPaquete(red, "P1"));

        consola.rehacer();
        assertNotNull(centro.localizarPaquete(red, "P2"));
        assertNull(centro.localizarPaquete(red, "P3"));
    }

    @Test
    void unComandoNuevoVaciaLaPilaDeRehacer() {
        consola.ejecutar(new ComandoDepositar(centro, red, "P1", Tamano.PEQUENO));
        consola.deshacer();
        assertTrue(consola.puedeRehacer());

        consola.ejecutar(new ComandoDepositar(centro, red, "P2", Tamano.PEQUENO));
        assertFalse(consola.puedeRehacer());
    }

    @Test
    void sinComandosNoHayNadaQueDeshacerNiRehacer() {
        assertThrows(IllegalStateException.class, consola::deshacer);
        assertThrows(IllegalStateException.class, consola::rehacer);
    }

    @Test
    void elHistorialRegistraLasOperaciones() {
        consola.ejecutar(new ComandoDepositar(centro, red, "P1", Tamano.GRANDE));
        consola.deshacer();
        consola.rehacer();

        assertEquals(java.util.List.of(
                "Depositar P1 (GRANDE) en T1-C1",
                "Deshacer: Depositar P1 (GRANDE) en T1-C1",
                "Rehacer: Depositar P1 (GRANDE) en T1-C1"), consola.getHistorial());
    }
}
