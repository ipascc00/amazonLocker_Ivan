package amazonlocker.command;

/**
 * Rol COMMAND del patrón Command.
 *
 * Declara la interfaz común para ejecutar una operación. El invocador
 * ({@link ConsolaOperador}) solo conoce esta interfaz, así que no sabe qué
 * hace cada comando ni quién lo lleva a cabo (el receptor).
 */
public interface Comando {

    /** Ejecuta la operación sobre el receptor. */
    void ejecutar();

    /** Texto que describe la operación (para el historial de la consola). */
    String getDescripcion();
}
