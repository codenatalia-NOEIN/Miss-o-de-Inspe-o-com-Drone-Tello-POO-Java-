package br.edu.robotica.tello.relatorio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Registra o historico de execucao da missao (horario, acao, parametro e resultado)
 * e grava os registros em arquivo .txt ou .csv.
 */
public class RelatorioMissao {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    public static class Registro {
        private final String horario;
        private final String acao;
        private final String parametro;
        private final String resultado;

        public Registro(String horario, String acao, String parametro, String resultado) {
            this.horario = horario;
            this.acao = acao;
            this.parametro = parametro;
            this.resultado = resultado;
        }

        public String getHorario() {
            return horario;
        }

        public String getAcao() {
            return acao;
        }

        public String getParametro() {
            return parametro;
        }

        public String getResultado() {
            return resultado;
        }
    }

    private final List<Registro> registros = new ArrayList<>();

    public void registrar(String acao, String parametro, String resultado) {
        String horario = LocalDateTime.now().format(FORMATTER);
        registros.add(new Registro(horario, acao, parametro, resultado));
    }

    public List<Registro> getRegistros() {
        return Collections.unmodifiableList(registros);
    }

    public void salvarTxt(Path caminho) throws IOException {
        garantirDiretorio(caminho);
        StringBuilder sb = new StringBuilder();
        sb.append("=== RELATORIO DE MISSAO - DRONE TELLO ===").append(System.lineSeparator());
        sb.append(String.format("%-24s | %-22s | %-15s | %s%n", "HORARIO", "ACAO", "PARAMETRO", "RESULTADO"));
        sb.append("-".repeat(95)).append(System.lineSeparator());
        for (Registro r : registros) {
            sb.append(String.format("%-24s | %-22s | %-15s | %s%n",
                    r.getHorario(), r.getAcao(), r.getParametro(), r.getResultado()));
        }
        Files.writeString(caminho, sb.toString(), StandardCharsets.UTF_8);
    }

    public void salvarCsv(Path caminho) throws IOException {
        garantirDiretorio(caminho);
        StringBuilder sb = new StringBuilder();
        sb.append("horario,acao,parametro,resultado").append(System.lineSeparator());
        for (Registro r : registros) {
            sb.append(escaparCsv(r.getHorario())).append(',')
              .append(escaparCsv(r.getAcao())).append(',')
              .append(escaparCsv(r.getParametro())).append(',')
              .append(escaparCsv(r.getResultado())).append(System.lineSeparator());
        }
        Files.writeString(caminho, sb.toString(), StandardCharsets.UTF_8);
    }

    public void imprimirNoConsole() {
        System.out.println("\n--- Relatorio da Missao ---");
        for (Registro r : registros) {
            System.out.printf("[%s] %-20s (%-10s) -> %s%n",
                    r.getHorario(), r.getAcao(), r.getParametro(), r.getResultado());
        }
    }

    private void garantirDiretorio(Path caminho) throws IOException {
        Path pai = caminho.getParent();
        if (pai != null && !Files.exists(pai)) {
            Files.createDirectories(pai);
        }
    }

    private String escaparCsv(String valor) {
        if (valor == null) {
            return "\"\"";
        }
        String limpo = valor.replace("\"", "\"\"");
        return "\"" + limpo + "\"";
    }
}
