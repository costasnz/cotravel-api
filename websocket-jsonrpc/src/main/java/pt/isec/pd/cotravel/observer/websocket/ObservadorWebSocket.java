package pt.isec.pd.cotravel.observer.websocket;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CountDownLatch;

/**
 * Observador de consola dos eventos da CoTravel API, por WebSocket com JSON-RPC 2.0.
 * Usa o cliente WebSocket que vem no Java (java.net.http.WebSocket), como nos slides 54-56 do PD-11.
 *
 * Uso: java -jar cotravel-websocket-observer.jar [uri]
 * Por omissão liga-se a ws://localhost:8081/ws/events
 */
public class ObservadorWebSocket {

    private static final JsonMapper mapper = JsonMapper.builder().build();

    public static void main(String[] args) {
        String uri = args.length > 0 ? args[0] : "ws://localhost:8081/ws/events";

        // o main fica preso aqui até a ligação fechar; sem isto o programa acabava logo
        CountDownLatch fim = new CountDownLatch(1);

        WebSocket.Listener ouvinte = new WebSocket.Listener() {
            // uma mensagem grande pode chegar aos bocados: junta-se aqui até vir o último
            private final StringBuilder pedacos = new StringBuilder();

            @Override
            public void onOpen(WebSocket ws) {
                System.out.println("Ligado a " + uri + ". À espera de eventos (Ctrl+C para sair)...");
                // o onOpen por omissão faz ws.request(1): pede a primeira mensagem
                WebSocket.Listener.super.onOpen(ws);
            }

            @Override
            public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
                pedacos.append(data);
                // last == true: chegou o último bocado, a mensagem está completa
                if (last) {
                    mostrar(pedacos.toString());
                    pedacos.setLength(0);
                }
                // como no slide 55: o onText por omissão faz ws.request(1), ou seja, pede a próxima
                return WebSocket.Listener.super.onText(ws, data, last);
            }

            @Override
            public CompletionStage<?> onClose(WebSocket ws, int codigo, String motivo) {
                System.out.println("A API fechou a ligação (" + codigo + ").");
                // a ligação acabou: o main pode sair do await()
                fim.countDown();
                return null;
            }

            @Override
            public void onError(WebSocket ws, Throwable erro) {
                System.out.println("Erro na ligação: " + erro.getMessage());
                fim.countDown();
            }
        };

        try {
            // abre a ligação (slide 55)
            HttpClient.newHttpClient()
                    .newWebSocketBuilder()
                    .buildAsync(URI.create(uri), ouvinte)
                    .join();
        } catch (Exception e) {
            System.out.println("Não consegui ligar a " + uri + ". A API está a correr?");
            return;
        }

        try {
            // fica aqui parado até o onClose ou o onError fazerem countDown()
            fim.await();
        } catch (InterruptedException ignored) {
        }
    }

    // Lê a notificação JSON-RPC e escreve uma linha na consola
    private static void mostrar(String json) {
        try {
            JsonNode msg = mapper.readTree(json);
            // os dados do evento vêm no params da notificação
            JsonNode p = msg.path("params");

            String linha = "[" + msg.path("method").asString() + "] "
                    + p.path("instante").asString() +   " "
                    + p.path("tipo").asString() + " "
                    + texto(p.path("utilizador"), "(sem email)") + " "
                    + p.path("resultado").asString();

            String detalhe = texto(p.path("detalhe"), null);
            if (detalhe != null)
                linha += " - " + detalhe;

            System.out.println(linha);
        } catch (Exception e) {
            // não era JSON: mostra-se tal como veio
            System.out.println("Mensagem: " + json);
        }
    }

    // campos que podem vir a null no JSON
    private static String texto(JsonNode campo, String seVazio) {
        return campo.isMissingNode() || campo.isNull() ? seVazio : campo.asString();
    }
}
