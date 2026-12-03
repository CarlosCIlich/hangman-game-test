package co.edu.univalle.poe.mvc.model;

public class InfoJugador {

    private Jugador jugador;
    private String palabraSecreta;
    private String resultado;
    private int errores;

    public InfoJugador(String nombreJugador, String palabraSecreta, String resultado, int errores){
        this.jugador = new Jugador(nombreJugador);
        this.palabraSecreta = palabraSecreta;
        this.resultado = resultado;
        this.errores = errores;
    }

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

    @Override
    public String toString(){
        return jugador.getNombreJugador() + "," + palabraSecreta + "," + resultado + "," + errores;
    }

    public int getErrores() {
        return errores;
    }

    public String getPalabraSecreta(){
        return palabraSecreta;
    }

    public String getResultado() {
        return resultado;
    }

    public String getNombre(){
        return jugador.getNombreJugador();
    }
}
