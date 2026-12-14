package amazonlocker.command;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Rol INVOKER del patrón Command.
 *
 * La consola del operador del centro de reparto recibe comandos y les pide
 * que se ejecuten, sin saber qué hacen. Guarda dos pilas para soportar
 * N niveles de deshacer y rehacer:
 * <ul>
 *   <li>{@code deshacer}: comandos deshacibles ya ejecutados.</li>
 *   <li>{@code rehacer}: comandos deshechos que se pueden volver a aplicar.
 *       Se vacía al ejecutar un comando nuevo, porque la "rama" de cambios
 *       deshechos deja de tener sentido.</li>
 * </ul>
 * Los comandos que no son {@link ComandoDeshacible} se ejecutan pero no
 * entran en el historial de deshacer.
 */
public class ConsolaOperador {

    private final Deque<ComandoDeshacible> pilaDeshacer = new ArrayDeque<>();
    private final Deque<ComandoDeshacible> pilaRehacer = new ArrayDeque<>();
    private final List<String> historial = new ArrayList<>();

    /**
     * Ejecuta un comando. Si lanza una excepción no se guarda en el
     * historial (la operación no se ha llegado a hacer).
     */
    public void ejecutar(Comando comando) {
        comando.ejecutar();
        historial.add(comando.getDescripcion());
        if (comando instanceof ComandoDeshacible deshacible) {
            pilaDeshacer.push(deshacible);
            pilaRehacer.clear();
        }
    }

    /** Deshace el último comando deshacible ejecutado. */
    public void deshacer() {
        if (!puedeDeshacer()) {
            throw new IllegalStateException("No hay nada que deshacer");
        }
        ComandoDeshacible comando = pilaDeshacer.peek();
        comando.deshacer();            // si falla, el comando sigue en su pila
        pilaDeshacer.pop();
        pilaRehacer.push(comando);
        historial.add("Deshacer: " + comando.getDescripcion());
    }

    /** Rehace el último comando deshecho. */
    public void rehacer() {
        if (!puedeRehacer()) {
            throw new IllegalStateException("No hay nada que rehacer");
        }
        ComandoDeshacible comando = pilaRehacer.peek();
        comando.rehacer();
        pilaRehacer.pop();
        pilaDeshacer.push(comando);
        historial.add("Rehacer: " + comando.getDescripcion());
    }

    public boolean puedeDeshacer() {
        return !pilaDeshacer.isEmpty();
    }

    public boolean puedeRehacer() {
        return !pilaRehacer.isEmpty();
    }

    /** Descripción de todo lo ejecutado, deshecho y rehecho, en orden. */
    public List<String> getHistorial() {
        return List.copyOf(historial);
    }
}
