package br.edu.robotica.tello.acao;

import br.edu.robotica.tello.drone.Drone;
import br.edu.robotica.tello.excecao.ComunicacaoDroneException;

public class Avancar extends AcaoDeVoo {

    private final int distanciaCm;

    public Avancar(int distanciaCm) {
        this.distanciaCm = distanciaCm;
    }

    @Override
    public void executar(Drone drone) throws ComunicacaoDroneException {
        drone.avancar(distanciaCm);
    }

    @Override
    public String getNome() {
        return "Avancar";
    }

    @Override
    public String getParametro() {
        return distanciaCm + " cm";
    }

    public int getDistanciaCm() {
        return distanciaCm;
    }
}
