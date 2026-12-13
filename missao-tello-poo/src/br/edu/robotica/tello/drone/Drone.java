package br.edu.robotica.tello.drone;

import br.edu.robotica.tello.excecao.ComunicacaoDroneException;

/**
 * Contrato comum para operacoes de voo, independente de o drone ser real (Tello) ou simulado.
 */
public interface Drone {

    void conectar() throws ComunicacaoDroneException;

    int consultarBateria() throws ComunicacaoDroneException;

    void decolar() throws ComunicacaoDroneException;

    void avancar(int cm) throws ComunicacaoDroneException;

    void girarDireita(int graus) throws ComunicacaoDroneException;

    void pousar() throws ComunicacaoDroneException;
}
