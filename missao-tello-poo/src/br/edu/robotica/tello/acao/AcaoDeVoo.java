package br.edu.robotica.tello.acao;

import br.edu.robotica.tello.drone.Drone;
import br.edu.robotica.tello.excecao.ComunicacaoDroneException;

/**
 * Abstracao polimorfica para qualquer comando executado durante uma missao.
 */
public abstract class AcaoDeVoo {

    public abstract void executar(Drone drone) throws ComunicacaoDroneException;

    public abstract String getNome();

    public abstract String getParametro();

    @Override
    public String toString() {
        String param = getParametro();
        return (param == null || param.isEmpty()) ? getNome() : getNome() + " (" + param + ")";
    }
}
