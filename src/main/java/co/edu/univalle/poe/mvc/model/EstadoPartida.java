package co.edu.univalle.poe.mvc.model;

/**
 * Enumeracion que representa los posibles estados de una partida del ahorcado.
 */
public enum EstadoPartida {
    /** La partida sigue activa y el jugador puede continuar ingresando letras. */
    EN_CURSO,
    /** El jugador descubrió todas las letras de la palabra secreta. */
    GANADA,
    /** El jugador alcanzó el límite máximo de errores permitidos. */
    PERDIDA
}
