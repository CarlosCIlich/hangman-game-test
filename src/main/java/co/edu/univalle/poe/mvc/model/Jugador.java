package co.edu.univalle.poe.mvc.model;

/**
 * Clase encargada de representar a un jugador del ahorcado.
 * Valida y almacena su nombre asegurando que no esté vacío ni contenga comas.
 */
public class Jugador {

    private String nombreJugador;

    /**
     * Constructor para crear un jugador tras validar su nombre.
     * @param nombreJugador Nombre ingresado por el jugador.
     * @throws IllegalArgumentException Si el nombre es nulo, está vacío o contiene comas.
     */
    public Jugador(String nombreJugador){
        if(
                nombreJugador == null ||
                nombreJugador.trim().isEmpty() ||
                nombreJugador.contains(","))
        {
            throw new IllegalArgumentException("El nombre debe tener contenido y no incluir comas.");
        }
        this.nombreJugador = nombreJugador.trim();
    }

    /**
     * Metodo para obtener el nombre del jugador.
     * @return Devuelve el nombre del jugador de tipo String.
     */
    public String getNombreJugador() {
        return nombreJugador;
    }
}
