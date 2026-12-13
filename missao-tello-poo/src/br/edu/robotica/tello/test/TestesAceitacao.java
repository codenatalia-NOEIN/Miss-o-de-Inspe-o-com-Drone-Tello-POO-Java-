package br.edu.robotica.tello.test;

import br.edu.robotica.tello.drone.DroneSimulado;
import br.edu.robotica.tello.excecao.ValidacaoMissaoException;
import br.edu.robotica.tello.missao.Missao;
import br.edu.robotica.tello.relatorio.RelatorioMissao;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Executa os 4 cenarios de aceitacao exigidos no enunciado e salva os respectivos relatorios.
 */
public class TestesAceitacao {

    public static void main(String[] args) throws IOException {
        System.out.println("=== EXECUTANDO TESTES DE ACEITACAO ===");
        cenario1MissaoValida();
        cenario2DistanciaInvalida();
        cenario3LimiteBateria();
        cenario4FalhaDuranteOVoo();
        System.out.println("\nTodos os cenarios de aceitacao foram executados.");
    }

    private static void cenario1MissaoValida() throws IOException {
        System.out.println("\n[Cenario 1] Missao valida (bateria 80%, 100 x 60 cm)");
        try {
            DroneSimulado drone = new DroneSimulado(80);
            Missao missao = new Missao(100, 60);
            boolean ok = missao.executar(drone);

            assertTrue(ok, "Cenario 1 deveria concluir com sucesso.");
            assertTrue(drone.getDistanciaTotalPercorrida() == 320, "Distancia total esperada: 320 cm.");
            assertTrue(drone.getX() == 0 && drone.getY() == 0, "Drone deveria retornar a origem (0, 0).");
            assertTrue(drone.getOrientacaoGraus() == 0, "Orientacao final deveria ser 0 grau.");
            assertTrue(!drone.isVoando(), "Drone deveria terminar no solo.");

            missao.getRelatorio().imprimirNoConsole();
            missao.getRelatorio().salvarTxt(Path.of("relatorios", "cenario1_missao_valida.txt"));
            System.out.println("PASSOU -> " + drone.getResumoEstado());
        } catch (ValidacaoMissaoException e) {
            throw new AssertionError("Nao deveria falhar validacao no Cenario 1: " + e.getMessage());
        }
    }

    private static void cenario2DistanciaInvalida() throws IOException {
        System.out.println("\n[Cenario 2] Distancia invalida (lado de 10 cm)");
        RelatorioMissao relatorio = new RelatorioMissao();
        try {
            new Missao(10, 60);
            throw new AssertionError("Cenario 2 deveria lancar ValidacaoMissaoException.");
        } catch (ValidacaoMissaoException e) {
            relatorio.registrar("ValidacaoDimensoes", "10 x 60 cm", "BLOQUEADA: " + e.getMessage());
            relatorio.imprimirNoConsole();
            relatorio.salvarTxt(Path.of("relatorios", "cenario2_distancia_invalida.txt"));
            assertTrue(e.getMessage().contains("Comprimento"), "Mensagem deveria identificar o comprimento invalido.");
            System.out.println("PASSOU -> Decolagem impedida: " + e.getMessage());
        }
    }

    private static void cenario3LimiteBateria() throws IOException {
        System.out.println("\n[Cenario 3] Limite de bateria (29% recusada vs 30% permitida)");
        try {
            DroneSimulado drone29 = new DroneSimulado(29);
            Missao missao29 = new Missao(100, 60);
            boolean ok29 = missao29.executar(drone29);
            assertTrue(!ok29, "Com 29% de bateria a missao deve ser recusada.");
            missao29.getRelatorio().salvarTxt(Path.of("relatorios", "cenario3_bateria_29_recusada.txt"));

            DroneSimulado drone30 = new DroneSimulado(30);
            Missao missao30 = new Missao(100, 60);
            boolean ok30 = missao30.executar(drone30);
            assertTrue(ok30, "Com 30% de bateria a missao valida deve ser executada.");
            missao30.getRelatorio().salvarTxt(Path.of("relatorios", "cenario3_bateria_30_aprovada.txt"));

            System.out.println("PASSOU -> 29% recusada (motivo registrado no relatorio) e 30% concluida.");
        } catch (ValidacaoMissaoException e) {
            throw new AssertionError("Dimensoes validas nao deveriam falhar: " + e.getMessage());
        }
    }

    private static void cenario4FalhaDuranteOVoo() throws IOException {
        System.out.println("\n[Cenario 4] Falha durante o voo (segundo avanco sem resposta)");
        try {
            DroneSimulado drone = new DroneSimulado(80);
            drone.configurarFalhaNoAvanco(2); // Segundo avancar() fica sem resposta

            Missao missao = new Missao(100, 60);
            boolean ok = missao.executar(drone);

            assertTrue(!ok, "Missao deveria ser interrompida pela falha de comunicacao.");
            assertTrue(!drone.isVoando(), "Drone deveria estar no solo apos tentativa de pouso.");

            missao.getRelatorio().imprimirNoConsole();
            missao.getRelatorio().salvarTxt(Path.of("relatorios", "cenario4_falha_em_voo.txt"));
            missao.getRelatorio().salvarCsv(Path.of("relatorios", "cenario4_falha_em_voo.csv"));
            System.out.println("PASSOU -> Acao registrada como NAO CONFIRMADA, percurso interrompido e pouso registrado.");
        } catch (ValidacaoMissaoException e) {
            throw new AssertionError("Dimensoes validas nao deveriam falhar: " + e.getMessage());
        }
    }

    private static void assertTrue(boolean condicao, String mensagemErro) {
        if (!condicao) {
            throw new AssertionError(mensagemErro);
        }
    }
}
