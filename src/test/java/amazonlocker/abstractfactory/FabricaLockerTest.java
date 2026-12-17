package amazonlocker.abstractfactory;

import amazonlocker.builder.ArbolLockerBuilder;
import amazonlocker.builder.DirectorLocker;
import amazonlocker.composite.Casillero;
import amazonlocker.composite.CentroReparto;
import amazonlocker.composite.Columna;
import amazonlocker.composite.ElementoLocker;
import amazonlocker.composite.RedLockers;
import amazonlocker.composite.Tamano;
import amazonlocker.composite.Taquilla;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FabricaLockerTest {

    // ---------------- ConcreteFactory: familia estándar ----------------

    @Test
    void laFabricaEstandarCreaPiezasNormales() {
        FabricaLocker fabrica = FabricaLockerEstandar.getInstance();
        assertEquals(Taquilla.class, fabrica.crearTaquilla("T1", "Campus").getClass());
        assertEquals(Columna.class, fabrica.crearColumna("T1-A").getClass());
        Casillero casillero = fabrica.crearCasillero("T1-A1", Tamano.MEDIANO);
        assertEquals(Casillero.class, casillero.getClass());
        assertEquals(Tamano.MEDIANO, casillero.getTamano());
    }

    // ---------------- ConcreteFactory: familia refrigerada ----------------

    @Test
    void laFabricaRefrigeradaCreaPiezasRefrigeradas() {
        FabricaLocker fabrica = FabricaLockerRefrigerada.getInstance();
        Taquilla taquilla = fabrica.crearTaquilla("F1", "Mercado");
        assertInstanceOf(TaquillaRefrigerada.class, taquilla);
        assertEquals("Mercado", taquilla.getUbicacion());
        assertInstanceOf(ColumnaRefrigerada.class, fabrica.crearColumna("F1-A"));
        Casillero casillero = fabrica.crearCasillero("F1-A1", Tamano.GRANDE);
        assertInstanceOf(CasilleroRefrigerado.class, casillero);
        assertEquals(4, ((CasilleroRefrigerado) casillero).getTemperatura());
    }

    @Test
    void lasPiezasDeUnaFamiliaEncajanEntreSi() {
        FabricaLocker fabrica = FabricaLockerRefrigerada.getInstance();
        Taquilla taquilla = fabrica.crearTaquilla("F1", "Mercado");
        Columna columna = fabrica.crearColumna("F1-A");
        taquilla.add(columna);
        columna.add(fabrica.crearCasillero("F1-A1", Tamano.PEQUENO));
        assertEquals(1, taquilla.getTotalCasilleros());
    }

    @Test
    void noSeMezclanPiezasDeFamiliasDistintas() {
        FabricaLocker estandar = FabricaLockerEstandar.getInstance();
        FabricaLocker refrigerada = FabricaLockerRefrigerada.getInstance();

        Columna columnaFria = refrigerada.crearColumna("F1-A");
        assertThrows(IllegalArgumentException.class,
                () -> columnaFria.add(estandar.crearCasillero("T1-A1", Tamano.PEQUENO)));

        Taquilla taquillaFria = refrigerada.crearTaquilla("F1", "Mercado");
        assertThrows(IllegalArgumentException.class,
                () -> taquillaFria.add(estandar.crearColumna("T1-A")));
    }

    @Test
    void unCasilleroRefrigeradoSigueSiendoUnCasillero() {
        Casillero casillero = FabricaLockerRefrigerada.getInstance().crearCasillero("F1-A1", Tamano.MEDIANO);
        casillero.depositar("FRESH-1");
        assertFalse(casillero.estaLibre());
        assertEquals("[F1-A1 MEDIANO 4ºC ocupado: FRESH-1]\n", casillero.mostrar(""));
        assertEquals("FRESH-1", casillero.retirar());
    }

    // ---------------- Client: el Builder usa la fábrica ----------------

    @Test
    void elBuilderPorDefectoUsaLaFamiliaEstandar() {
        ArbolLockerBuilder builder = new ArbolLockerBuilder();
        assertSame(FabricaLockerEstandar.getInstance(), builder.getFabrica());
    }

    @Test
    void elMismoDirectorMontaUnaTaquillaRefrigerada() {
        ArbolLockerBuilder builder = new ArbolLockerBuilder(FabricaLocker.getInstance(FabricaLocker.REFRIGERADA));
        new DirectorLocker(builder).construirTaquillaEstandar("F1", "Mercado");

        ElementoLocker taquilla = builder.getResultado();
        assertInstanceOf(TaquillaRefrigerada.class, taquilla);
        assertEquals(9, taquilla.getTotalCasilleros());
        for (int i = 0; i < taquilla.getNumeroHijos(); i++) {
            ElementoLocker columna = taquilla.getHijo(i);
            assertInstanceOf(ColumnaRefrigerada.class, columna);
            for (int j = 0; j < columna.getNumeroHijos(); j++) {
                assertInstanceOf(CasilleroRefrigerado.class, columna.getHijo(j));
            }
        }
    }

    @Test
    void unaRedPuedeMezclarTaquillasDeDistintasFamilias() {
        ArbolLockerBuilder normal = new ArbolLockerBuilder();
        new DirectorLocker(normal).construirTaquillaEstandar("T1", "Campus");
        ArbolLockerBuilder fria = new ArbolLockerBuilder(FabricaLockerRefrigerada.getInstance());
        new DirectorLocker(fria).construirTaquillaEstandar("F1", "Mercado");

        RedLockers red = new RedLockers("Red León");
        red.add(normal.getResultado());
        red.add(fria.getResultado());
        assertEquals(18, red.getTotalCasilleros());

        Casillero asignado = new CentroReparto().asignarPaquete(fria.getResultado(), "FRESH-1", Tamano.GRANDE);
        assertInstanceOf(CasilleroRefrigerado.class, asignado);
    }

    @Test
    void elBuilderNoAdmiteFabricaNula() {
        assertThrows(IllegalArgumentException.class, () -> new ArbolLockerBuilder(null));
    }

    // ---------------- Singleton ----------------

    @Test
    void cadaFabricaConcretaTieneUnaUnicaInstancia() {
        assertSame(FabricaLockerEstandar.getInstance(), FabricaLockerEstandar.getInstance());
        assertSame(FabricaLockerRefrigerada.getInstance(), FabricaLockerRefrigerada.getInstance());
        assertNotSame(FabricaLockerEstandar.getInstance(), FabricaLockerRefrigerada.getInstance());
    }

    @Test
    void getInstanceConTipoDevuelveLaInstanciaUnicaDeCadaFamilia() {
        assertSame(FabricaLockerEstandar.getInstance(), FabricaLocker.getInstance("ESTANDAR"));
        assertSame(FabricaLockerEstandar.getInstance(), FabricaLocker.getInstance(null));
        assertSame(FabricaLockerRefrigerada.getInstance(), FabricaLocker.getInstance("refrigerada"));
        assertThrows(IllegalArgumentException.class, () -> FabricaLocker.getInstance("CONGELADA"));
    }

    @Test
    void losConstructoresDeLasFabricasSonPrivados() throws NoSuchMethodException {
        assertTrue(java.lang.reflect.Modifier.isPrivate(
                FabricaLockerEstandar.class.getDeclaredConstructor().getModifiers()));
        assertTrue(java.lang.reflect.Modifier.isPrivate(
                FabricaLockerRefrigerada.class.getDeclaredConstructor().getModifiers()));
    }
}
