package amazonlocker.command;

import amazonlocker.composite.ElementoLocker;

import java.io.PrintStream;

/**
 * Rol CONCRETE COMMAND del patrón Command: mostrar el estado de una zona
 * del locker.
 *
 * Es el "comando tonto": se limita a delegar en el receptor
 * ({@link ElementoLocker#mostrar()}), no guarda estado y no se puede
 * deshacer, porque no modifica nada.
 */
public class ComandoMostrarEstado implements Comando {

    private final ElementoLocker zona;
    private final PrintStream salida;

    public ComandoMostrarEstado(ElementoLocker zona) {
        this(zona, System.out);
    }

    public ComandoMostrarEstado(ElementoLocker zona, PrintStream salida) {
        this.zona = zona;
        this.salida = salida;
    }

    @Override
    public void ejecutar() {
        salida.print(zona.mostrar());
    }

    @Override
    public String getDescripcion() {
        return "Mostrar estado de " + zona.getId();
    }
}
