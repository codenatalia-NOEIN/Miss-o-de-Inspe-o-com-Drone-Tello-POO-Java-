package br.edu.robotica.tello.acao;

import br.edu.robotica.tello.drone.Drone;
import br.edu.robotica.tello.excecao.ComunicacaoDroneException;

public class GirarDireita extends AcaoDeVoo {

    private final int graus;

    public GirarDireita(int graus) {
        this.graus = graus;
    }

    @Override
    public void executar(Drone drone) throws ComunicacaoDroneException {
        drone.girarDireita(graus);
    }

    @Override
    public String getNome() {
        return "GirarDireita";
    }

    @Override
    public String getParametro() {
        return graus + " graus";
    }

    public int getGraus() {
        return graus;
    }
}
