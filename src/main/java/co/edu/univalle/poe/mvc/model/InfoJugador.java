package co.edu.univalle.poe.mvc.model;

/**
 * Clase encargada de representar el registro de una partida finalizada.
 * Almacena el jugador, la palabra secreta, el resultado y la cantidad de errores,
 * además de facilitar su conversión a texto para el archivo de historial.
 */
public class InfoJugador {

    private Jugador jugador;
    private String palabraSecreta;
    private String resultado;
    private int errores;

    /**
     * Constructor para crear un nuevo registro de partida.
     * @param nombreJugador Nombre del jugador.
     * @param palabraSecreta Palabra secreta asignada en la partida.
     * @param resultado Resultado final de la partida ("Victoria" o "Derrota").
     * @param errores Cantidad de errores cometidos durante la partida.
     */
    public InfoJugador(String nombreJugador, String palabraSecreta, String resultado, int errores){
        this.jugador = new Jugador(nombreJugador);
        this.palabraSecreta = palabraSecreta;
        this.resultado = resultado;
        this.errores = errores;
    }

    /**
     * Metodo para crear un objeto InfoJugador a partir de una línea del archivo historial.txt.
     * @param linea Línea de texto con los cuatro datos separados por comas.
     * @return Devuelve una instancia de InfoJugador con los datos cargados.
     * @throws IllegalArgumentException Si la línea no tiene el formato esperado.
     */
    public static InfoJugador desdeArchivo(String linea){

        String[] parametros = linea.split(",");
        if (parametros.length != 4){
            throw new IllegalArgumentException("Formato Invalido en el Historial: " + linea);
        }

        return new InfoJugador(
                parametros[0].trim(),
                parametros[1].trim(),
                parametros[2].trim(),
                Integer.parseInt(parametros[3].trim())
        );
    }

    /**
     * Metodo para convertir el registro en una línea de texto separada por comas.
     * @return Devuelve un String con el formato "nombre,palabraSecreta,resultado,errores".
     */
    @Override
    public String toString(){
        return jugador.getNombreJugador() + "," + palabraSecreta + "," + resultado + "," + errores;
    }

    /**
     * Metodo para obtener la cantidad de errores cometidos en la partida.
     * @return Devuelve un entero con el número de errores.
     */
    public int getErrores() {
        return errores;
    }

    /**
     * Metodo para obtener la palabra secreta de la partida.
     * @return Devuelve la palabra secreta de tipo String.
     */
    public String getPalabraSecreta(){
        return palabraSecreta;
    }

    /**
     * Metodo para obtener el resultado de la partida.
     * @return Devuelve el resultado de tipo String.
     */
    public String getResultado() {
        return resultado;
    }

    /**
     * Metodo para obtener el nombre del jugador asociado al registro.
     * @return Devuelve el nombre del jugador de tipo String.
     */
    public String getNombre(){
        return jugador.getNombreJugador();
    }
}
