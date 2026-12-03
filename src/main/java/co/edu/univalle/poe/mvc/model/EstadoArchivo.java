package co.edu.univalle.poe.mvc.model;

/**
 * Enumeracion que representa el resultado de las operaciones de lectura y escritura de archivos.
 */
public enum EstadoArchivo {
    /** Los datos se guardaron correctamente en el archivo. */
    GUARDADO_OK,
    /** Ocurrió un error al intentar guardar datos en el archivo. */
    GUARDADO_ERROR,
    /** Los datos se leyeron correctamente desde el archivo. */
    CARGADO_OK,
    /** Ocurrió un error al intentar leer el archivo. */
    CARGADO_ERROR
}
