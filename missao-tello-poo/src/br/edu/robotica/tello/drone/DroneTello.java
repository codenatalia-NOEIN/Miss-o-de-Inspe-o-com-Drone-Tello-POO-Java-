package br.edu.robotica.tello.drone;

import br.edu.robotica.tello.excecao.ComunicacaoDroneException;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

/**
 * Implementacao real do drone DJI Tello utilizando SDK 1.3 via UDP (192.168.10.1:8889).
 */
public class DroneTello implements Drone {

    private static final String TELLO_IP = "192.168.10.1";
    private static final int TELLO_PORT = 8889;
    private static final int TIMEOUT_CONSULTA_MS = 5000;
    private static final int TIMEOUT_MOVIMENTO_MS = 12000;

    private DatagramSocket socket;
    private InetAddress enderecoTello;

    @Override
    public void conectar() throws ComunicacaoDroneException {
        try {
            if (socket == null || socket.isClosed()) {
                socket = new DatagramSocket();
            }
            enderecoTello = InetAddress.getByName(TELLO_IP);
            String resposta = enviarComando("command", TIMEOUT_CONSULTA_MS);
            validarRespostaOk("command", resposta);
        } catch (IOException e) {
            throw new ComunicacaoDroneException("Falha ao inicializar comunicacao UDP com o Tello.", "command", e);
        }
    }

    @Override
    public int consultarBateria() throws ComunicacaoDroneException {
        String resposta = enviarComando("battery?", TIMEOUT_CONSULTA_MS);
        try {
            return Integer.parseInt(resposta.trim());
        } catch (NumberFormatException e) {
            throw new ComunicacaoDroneException(
                    "Resposta invalida ao consultar bateria: '" + resposta + "'",
                    "battery?",
                    e
            );
        }
    }

    @Override
    public void decolar() throws ComunicacaoDroneException {
        String resposta = enviarComando("takeoff", TIMEOUT_MOVIMENTO_MS);
        validarRespostaOk("takeoff", resposta);
    }

    @Override
    public void avancar(int cm) throws ComunicacaoDroneException {
        String comando = "forward " + cm;
        String resposta = enviarComando(comando, TIMEOUT_MOVIMENTO_MS);
        validarRespostaOk(comando, resposta);
    }

    @Override
    public void girarDireita(int graus) throws ComunicacaoDroneException {
        String comando = "cw " + graus;
        String resposta = enviarComando(comando, TIMEOUT_MOVIMENTO_MS);
        validarRespostaOk(comando, resposta);
    }

    @Override
    public void pousar() throws ComunicacaoDroneException {
        try {
            String resposta = enviarComando("land", TIMEOUT_MOVIMENTO_MS);
            validarRespostaOk("land", resposta);
        } finally {
            fecharSocket();
        }
    }

    private String enviarComando(String comando, int timeoutMs) throws ComunicacaoDroneException {
        if (socket == null || socket.isClosed() || enderecoTello == null) {
            throw new ComunicacaoDroneException("Drone Tello nao conectado. Execute conectar() primeiro.", comando);
        }

        try {
            byte[] dadosEnvio = comando.getBytes(StandardCharsets.UTF_8);
            DatagramPacket pacoteEnvio = new DatagramPacket(dadosEnvio, dadosEnvio.length, enderecoTello, TELLO_PORT);
            socket.setSoTimeout(timeoutMs);
            socket.send(pacoteEnvio);

            byte[] buffer = new byte[1024];
            DatagramPacket pacoteResposta = new DatagramPacket(buffer, buffer.length);
            socket.receive(pacoteResposta);

            return new String(pacoteResposta.getData(), 0, pacoteResposta.getLength(), StandardCharsets.UTF_8).trim();
        } catch (SocketTimeoutException e) {
            throw new ComunicacaoDroneException(
                    "Sem resposta do Tello para o comando '" + comando + "' (timeout de " + timeoutMs + " ms).",
                    comando,
                    e
            );
        } catch (IOException e) {
            throw new ComunicacaoDroneException(
                    "Erro de rede ao enviar comando '" + comando + "' para o Tello.",
                    comando,
                    e
            );
        }
    }

    private void validarRespostaOk(String comando, String resposta) throws ComunicacaoDroneException {
        if (!"ok".equalsIgnoreCase(resposta)) {
            throw new ComunicacaoDroneException(
                    "Resposta inesperada para '" + comando + "': '" + resposta + "'",
                    comando
            );
        }
    }

    public void fecharSocket() {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }
}
