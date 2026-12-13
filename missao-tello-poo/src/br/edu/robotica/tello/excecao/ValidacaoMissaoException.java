package br.edu.robotica.tello.excecao;

/**
 * Excecao lancada quando os parametros da missao (dimensoes ou bateria) violam as regras de seguranca.
 */
public class ValidacaoMissaoException extends Exception {

    public ValidacaoMissaoException(String mensagem) {
        super(mensagem);
    }
}
