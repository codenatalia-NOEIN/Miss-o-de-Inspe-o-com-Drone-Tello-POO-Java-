package br.edu.robotica.tello.drone;

import br.edu.robotica.tello.excecao.ComunicacaoDroneException;

/**
 * Simulador de drone Tello que mantem posicao, orientacao, bateria e estado de voo.
 * Permite configurar bateria inicial e simular falha de comunicacao em um comando especifico.
 */
public class DroneSimulado implements Drone {

    private boolean conectado;
    private boolean voando;
    private int bateria;
    private int x;
    private int y;
    private int orientacaoGraus;
    private int distanciaTotalPercorrida;

    private int contadorAvancos;
    private int avancoSemResposta = -1;
    private boolean pousoSemResposta = false;

    public DroneSimulado(int bateriaInicial) {
        if (bateriaInicial < 0 || bateriaInicial > 100) {
            throw new IllegalArgumentException("A bateria inicial deve estar entre 0 e 100%.");
        }
        this.bateria = bateriaInicial;
        this.conectado = false;
        this.voando = false;
        this.x = 0;
        this.y = 0;
        this.orientacaoGraus = 0;
        this.distanciaTotalPercorrida = 0;
        this.contadorAvancos = 0;
    }

    /**
     * Configura qual chamada de avancar(cm) deve simular ausencia de resposta (ex.: 2 para o segundo avanco).
     */
    public void configurarFalhaNoAvanco(int numeroDoAvanco) {
        this.avancoSemResposta = numeroDoAvanco;
    }

    public void configurarFalhaNoPouso(boolean falhar) {
        this.pousoSemResposta = falhar;
    }

    @Override
    public void conectar() throws ComunicacaoDroneException {
        this.conectado = true;
    }

    @Override
    public int consultarBateria() throws ComunicacaoDroneException {
        verificarConexao("battery?");
        return bateria;
    }

    @Override
    public void decolar() throws ComunicacaoDroneException {
        verificarConexao("takeoff");
        if (!voando) {
            voando = true;
            consumirBateria(2);
        }
    }

    @Override
    public void avancar(int cm) throws ComunicacaoDroneException {
        verificarConexao("forward " + cm);
        if (!voando) {
            throw new ComunicacaoDroneException("Nao e possivel avancar com o drone no solo.", "forward " + cm);
        }
        contadorAvancos++;
        if (contadorAvancos == avancoSemResposta) {
            throw new ComunicacaoDroneException(
                    "Simulacao: ausencia de resposta no avanco #" + contadorAvancos + " (forward " + cm + ").",
                    "forward " + cm
            );
        }

        double radianos = Math.toRadians(orientacaoGraus);
        x += (int) Math.round(cm * Math.sin(radianos));
        y += (int) Math.round(cm * Math.cos(radianos));
        distanciaTotalPercorrida += cm;
        consumirBateria(2);
    }

    @Override
    public void girarDireita(int graus) throws ComunicacaoDroneException {
        verificarConexao("cw " + graus);
        if (!voando) {
            throw new ComunicacaoDroneException("Nao e possivel girar com o drone no solo.", "cw " + graus);
        }
        orientacaoGraus = ((orientacaoGraus + graus) % 360 + 360) % 360;
        consumirBateria(1);
    }

    @Override
    public void pousar() throws ComunicacaoDroneException {
        verificarConexao("land");
        if (pousoSemResposta) {
            throw new ComunicacaoDroneException("Simulacao: ausencia de resposta ao tentar pousar.", "land");
        }
        voando = false;
    }

    private void verificarConexao(String comando) throws ComunicacaoDroneException {
        if (!conectado) {
            throw new ComunicacaoDroneException("Drone simulado nao conectado.", comando);
        }
    }

    private void consumirBateria(int gasto) {
        bateria = Math.max(0, bateria - gasto);
    }

    public boolean isConectado() {
        return conectado;
    }

    public boolean isVoando() {
        return voando;
    }

    public int getBateria() {
        return bateria;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getOrientacaoGraus() {
        return orientacaoGraus;
    }

    public int getDistanciaTotalPercorrida() {
        return distanciaTotalPercorrida;
    }

    public String getResumoEstado() {
        return String.format(
                "Posicao=(%d, %d) cm | Orientacao=%d° | Voando=%s | Bateria=%d%% | Distancia total=%d cm",
                x, y, orientacaoGraus, voando ? "sim" : "nao", bateria, distanciaTotalPercorrida
        );
    }
}
