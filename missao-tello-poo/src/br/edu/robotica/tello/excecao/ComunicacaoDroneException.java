package br.edu.robotica.tello.excecao;

/**
 * Excecao lancada quando ocorre falha ou ausencia de resposta na comunicacao com o drone.
 */
public class ComunicacaoDroneException extends Exception {

    private final String comando;

    public ComunicacaoDroneException(String mensagem, String comando) {
        super(mensagem);
        this.comando = comando;
    }

    public ComunicacaoDroneException(String mensagem, String comando, Throwable causa) {
        super(mensagem, causa);
        this.comando = comando;
    }

    public String getComando() {
        return comando;
    }
}
