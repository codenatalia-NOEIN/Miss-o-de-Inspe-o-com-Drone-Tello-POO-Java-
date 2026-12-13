package br.edu.robotica.tello.app;

import br.edu.robotica.tello.drone.Drone;
import br.edu.robotica.tello.drone.DroneSimulado;
import br.edu.robotica.tello.drone.DroneTello;
import br.edu.robotica.tello.excecao.ValidacaoMissaoException;
import br.edu.robotica.tello.missao.Missao;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

/**
 * Ponto de entrada interativo da aplicacao.
 * Todas as entradas de teclado ocorrem antes da decolagem.
 */
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Missao de Inspecao com Drone Tello ===");
        System.out.println("Escolha o modo de operacao:");
        System.out.println("1 - Modo Simulado");
        System.out.println("2 - Modo Tello Real (Wi-Fi 192.168.10.1:8889)");
        System.out.print("Opcao: ");
        int modo = lerInteiro(scanner);

        Drone drone;
        if (modo == 2) {
            drone = new DroneTello();
            System.out.println("Modo selecionado: Tello Real.");
        } else {
            System.out.print("Informe a bateria inicial simulada (0 a 100%): ");
            int bateriaInicial = lerInteiro(scanner);
            drone = new DroneSimulado(bateriaInicial);
            System.out.println("Modo selecionado: Simulado (bateria inicial = " + bateriaInicial + "%).");
        }

        Missao missao = null;
        while (missao == null) {
            System.out.print("Informe o comprimento do retangulo em cm (20 a 500): ");
            int comprimento = lerInteiro(scanner);
            System.out.print("Informe a largura do retangulo em cm (20 a 500): ");
            int largura = lerInteiro(scanner);

            try {
                missao = new Missao(comprimento, largura);
            } catch (ValidacaoMissaoException e) {
                System.out.println("Dimensoes invalidas: " + e.getMessage());
                System.out.println("Corrija as medidas antes de prosseguir.\n");
            }
        }

        missao.exibirSequenciaPlanejada();

        System.out.print("\nConfirmar inicio da missao? (S/N): ");
        String confirmacao = scanner.nextLine().trim();
        if (!confirmacao.equalsIgnoreCase("S")) {
            System.out.println("Missao cancelada pelo operador antes da decolagem.");
            return;
        }

        boolean sucesso = missao.executar(drone);
        missao.getRelatorio().imprimirNoConsole();

        if (drone instanceof DroneSimulado) {
            System.out.println("Estado final do simulador: " + ((DroneSimulado) drone).getResumoEstado());
        }

        String carimbo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        Path caminhoTxt = Path.of("relatorios", "relatorio_missao_" + carimbo + ".txt");
        Path caminhoCsv = Path.of("relatorios", "relatorio_missao_" + carimbo + ".csv");

        try {
            missao.getRelatorio().salvarTxt(caminhoTxt);
            missao.getRelatorio().salvarCsv(caminhoCsv);
            System.out.println("\nRelatorios salvos em:");
            System.out.println("- " + caminhoTxt);
            System.out.println("- " + caminhoCsv);
        } catch (IOException e) {
            System.err.println("Erro ao salvar relatorio: " + e.getMessage());
        }

        System.out.println("\nResultado final: " + (sucesso ? "MISSAO CONCLUIDA" : "MISSAO NAO CONCLUIDA / INTERROMPIDA"));
    }

    private static int lerInteiro(Scanner scanner) {
        while (true) {
            String linha = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linha);
            } catch (NumberFormatException e) {
                System.out.print("Valor invalido. Digite um numero inteiro: ");
            }
        }
    }
}
