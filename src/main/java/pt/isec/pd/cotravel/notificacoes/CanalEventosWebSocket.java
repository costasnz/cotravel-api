package pt.isec.pd.cotravel.notificacoes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.json.JsonMapper;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Canal WebSocket com JSON-RPC 2.0 (slides 51-57 do PD-11).
 *
 * Faz duas coisas ao mesmo tempo:
 *  - como TextWebSocketHandler, é ele que atende quem se liga a ws://.../ws/events (ver WebSocketConfig);
 *  - como CanalEventos, o DifusorEventos chama-lhe enviar() a cada evento.
 *
 * Cada observador ligado é uma WebSocketSession, que fica no conjunto "sessoes" enquanto a ligação estiver aberta.
 */
@Component
public class CanalEventosWebSocket extends TextWebSocketHandler implements CanalEventos {
    private static final Logger log = LoggerFactory.getLogger(CanalEventosWebSocket.class);

    // thread-safe: as ligações entram e saem nas threads do Tomcat, e o enviar() corre na thread do difusor
    private final Set<WebSocketSession> sessoes = new CopyOnWriteArraySet<>();

    private final JsonMapper mapper = JsonMapper.builder().build();

    // --- lado do servidor WebSocket: entra e sai gente da lista ---

    @Override
    public void afterConnectionEstablished(WebSocketSession sessao) {
        sessoes.add(sessao);
        log.info("Observador WebSocket ligado ({} no total)", sessoes.size());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession sessao, CloseStatus estado) {
        sessoes.remove(sessao);
        log.info("Observador WebSocket desligado ({} no total)", sessoes.size());
    }

    @Override
    public void handleTransportError(WebSocketSession sessao, Throwable erro) {
        // a ligação caiu de forma feia (ex.: matou-se o observador com Ctrl+C)
        sessoes.remove(sessao);
    }

    // os observadores só ouvem: se mandarem alguma coisa, ignora-se
    @Override
    protected void handleTextMessage(WebSocketSession sessao, TextMessage mensagem) {
    }

    // --- lado do canal: chega um evento e manda-se a todos ---

    @Override
    public void enviar(Evento evento) {
        if (sessoes.isEmpty())
            return;

        TextMessage mensagem = new TextMessage(paraJsonRpc(evento));

        for (WebSocketSession sessao : sessoes) {
            // já fechada: sai da lista sem tentar enviar
            if (!sessao.isOpen()) {
                sessoes.remove(sessao);
                continue;
            }
            try {
                // o sendMessage não aguenta duas threads na mesma sessão ao mesmo tempo
                synchronized (sessao) {
                    sessao.sendMessage(mensagem);
                }
            } catch (Exception e) {
                // não deu para enviar: este observador já não está lá, sai da lista.
                // Exception e não só IOException: se a sessão fechar entre o isOpen() e o sendMessage(),
                // o Spring lança IllegalStateException, e sem isto os observadores seguintes perdiam o evento
                sessoes.remove(sessao);
                log.info("Observador WebSocket removido: {}", e.getMessage());
            }
        }
    }

    /**
     * Notificação JSON-RPC 2.0: método onEvent e os dados em params (slides 30-33 do PD-11).
     * Tem de ficar assim: {"jsonrpc":"2.0","method":"onEvent","params":{"tipo":"LOGIN",...}}
     */
    private String paraJsonRpc(Evento evento) {
        Map<String, Object> params = new LinkedHashMap<>();   // Linked para os campos saírem por esta ordem
        params.put("tipo", evento.tipo().name());
        params.put("utilizador", evento.utilizador());
        params.put("instante", evento.instante().toString());
        params.put("resultado", evento.resultado().name());
        params.put("detalhe", evento.detalhe());

        // sem "id" porque é uma notificação: não se espera resposta (slide 33 do PD-11)
        Map<String, Object> notificacao = new LinkedHashMap<>();
        notificacao.put("jsonrpc", "2.0");
        notificacao.put("method", "onEvent");
        notificacao.put("params", params);

        return mapper.writeValueAsString(notificacao);
    }
}
