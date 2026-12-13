package br.edu.robotica.tello.acao;

import br.edu.robotica.tello.drone.Drone;
import br.edu.robotica.tello.excecao.ComunicacaoDroneException;

public class Decolar extends AcaoDeVoo {

    @Override
    public void executar(Drone drone) throws ComunicacaoDroneException {
        drone.decolar();
    }

    @Override
    public String getNome() {
        return "Decolar";
    }

    @Override
    public String getParametro() {
        return "-";
    }
}
