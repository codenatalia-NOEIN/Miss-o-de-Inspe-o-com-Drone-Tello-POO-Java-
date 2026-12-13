package br.edu.robotica.tello.acao;

import br.edu.robotica.tello.drone.Drone;
import br.edu.robotica.tello.excecao.ComunicacaoDroneException;

public class Pousar extends AcaoDeVoo {

    @Override
    public void executar(Drone drone) throws ComunicacaoDroneException {
        drone.pousar();
    }

    @Override
    public String getNome() {
        return "Pousar";
    }

    @Override
    public String getParametro() {
        return "-";
    }
}
