package br.edu.robotica.tello.missao;

import br.edu.robotica.tello.acao.AcaoDeVoo;
import br.edu.robotica.tello.acao.Avancar;
import br.edu.robotica.tello.acao.Decolar;
import br.edu.robotica.tello.acao.GirarDireita;
import br.edu.robotica.tello.acao.Pousar;
import br.edu.robotica.tello.drone.Drone;
import br.edu.robotica.tello.excecao.ComunicacaoDroneException;
import br.edu.robotica.tello.excecao.ValidacaoMissaoException;
import br.edu.robotica.tello.relatorio.RelatorioMissao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Coordena o planejamento, validacao pre-voo e execucao polimorfica da missao de inspecao.
 */
public class Missao {

    public static final int DISTANCIA_MINIMA_CM = 20;
    public static final int DISTANCIA_MAXIMA_CM = 500;
    public static final int BATERIA_MINIMA_PERCENTUAL = 30;

    private final int comprimentoCm;
    private final int larguraCm;
    private final List<AcaoDeVoo> acoes;
    private final RelatorioMissao relatorio;

    public Missao(int comprimentoCm, int larguraCm) throws ValidacaoMissaoException {
        validarDimensoes(comprimentoCm, larguraCm);
        this.comprimentoCm = comprimentoCm;
        this.larguraCm = larguraCm;
        this.acoes = montarPercursoRetangular(comprimentoCm, larguraCm);
        this.relatorio = new RelatorioMissao();
    }

    public static void validarDimensoes(int comprimentoCm, int larguraCm) throws ValidacaoMissaoException {
        StringBuilder erros = new StringBuilder();
        if (comprimentoCm < DISTANCIA_MINIMA_CM || comprimentoCm > DISTANCIA_MAXIMA_CM) {
            erros.append(String.format(
                    "Comprimento (%d cm) fora do limite permitido (%d a %d cm). ",
                    comprimentoCm, DISTANCIA_MINIMA_CM, DISTANCIA_MAXIMA_CM
            ));
        }
        if (larguraCm < DISTANCIA_MINIMA_CM || larguraCm > DISTANCIA_MAXIMA_CM) {
            erros.append(String.format(
                    "Largura (%d cm) fora do limite permitido (%d a %d cm). ",
                    larguraCm, DISTANCIA_MINIMA_CM, DISTANCIA_MAXIMA_CM
            ));
        }
        if (erros.length() > 0) {
            throw new ValidacaoMissaoException(erros.toString().trim());
        }
    }

    private List<AcaoDeVoo> montarPercursoRetangular(int comprimento, int largura) {
        List<AcaoDeVoo> lista = new ArrayList<>();
        lista.add(new Decolar());

        // Primeira metade do retangulo
        lista.add(new Avancar(comprimento));
        lista.add(new GirarDireita(90));
        lista.add(new Avancar(largura));
        lista.add(new GirarDireita(90));

        // Segunda metade do retangulo (retorno a origem com orientacao inicial)
        lista.add(new Avancar(comprimento));
        lista.add(new GirarDireita(90));
        lista.add(new Avancar(largura));
        lista.add(new GirarDireita(90));

        lista.add(new Pousar());
        return lista;
    }

    public void exibirSequenciaPlanejada() {
        System.out.println("\n=== Sequencia Planejada da Missao (" + comprimentoCm + " x " + larguraCm + " cm) ===");
        System.out.println("1. Preparacao: Conectar, consultar bateria (minimo " + BATERIA_MINIMA_PERCENTUAL + "%) e validar");
        int passo = 2;
        for (AcaoDeVoo acao : acoes) {
            System.out.printf("%d. %s%n", passo++, acao);
        }
        System.out.println("Distancia total planejada: " + (2 * (comprimentoCm + larguraCm)) + " cm");
    }

    /**
     * Executa a preparacao (conexao e checagem de bateria) e, se aprovada, percorre a lista de acoes.
     *
     * @return true se a missao foi concluida sem falhas; false se foi recusada ou interrompida.
     */
    public boolean executar(Drone drone) {
        try {
            drone.conectar();
            relatorio.registrar("Conectar", "-", "OK");
        } catch (ComunicacaoDroneException e) {
            relatorio.registrar("Conectar", "-", "FALHA: " + e.getMessage());
            return false;
        }

        int bateria;
        try {
            bateria = drone.consultarBateria();
            relatorio.registrar("ConsultarBateria", "-", bateria + "%");
        } catch (ComunicacaoDroneException e) {
            relatorio.registrar("ConsultarBateria", "-", "FALHA: " + e.getMessage());
            return false;
        }

        if (bateria < BATERIA_MINIMA_PERCENTUAL) {
            String motivo = String.format(
                    "RECUSADA: bateria em %d%% (minimo exigido: %d%%).",
                    bateria, BATERIA_MINIMA_PERCENTUAL
            );
            relatorio.registrar("ValidacaoBateria", bateria + "%", motivo);
            System.out.println(motivo);
            return false;
        }

        relatorio.registrar("ValidacaoBateria", bateria + "%", "APROVADA");

        for (AcaoDeVoo acao : acoes) {
            try {
                acao.executar(drone);
                relatorio.registrar(acao.getNome(), acao.getParametro(), "CONFIRMADA");
            } catch (ComunicacaoDroneException e) {
                relatorio.registrar(
                        acao.getNome(),
                        acao.getParametro(),
                        "NAO CONFIRMADA (sem resposta; comando pode ter sido perdido ou executado sem retorno): " + e.getMessage()
                );
                System.err.println("Interrompendo percurso apos falha em " + acao + ": " + e.getMessage());
                tentarPousoDeEmergencia(drone);
                return false;
            }
        }

        return true;
    }

    private void tentarPousoDeEmergencia(Drone drone) {
        try {
            drone.pousar();
            relatorio.registrar("PousoEmergencia", "-", "CONFIRMADO");
        } catch (ComunicacaoDroneException e) {
            relatorio.registrar("PousoEmergencia", "-", "NAO CONFIRMADO: " + e.getMessage());
        }
    }

    public List<AcaoDeVoo> getAcoes() {
        return Collections.unmodifiableList(acoes);
    }

    public RelatorioMissao getRelatorio() {
        return relatorio;
    }

    public int getComprimentoCm() {
        return comprimentoCm;
    }

    public int getLarguraCm() {
        return larguraCm;
    }
}
