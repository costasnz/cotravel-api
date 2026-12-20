package pt.isec.pd.cotravel.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import pt.isec.pd.cotravel.notificacoes.CanalEventosWebSocket;

// Liga o endereço /ws/events ao CanalEventosWebSocket (slide 52 do PD-11).
// Fica em ws://localhost:8081/ws/events, no mesmo porto da API REST.
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    // é o mesmo objeto que o DifusorEventos usa, por isso as sessões guardadas são as mesmas
    private final CanalEventosWebSocket canal;

    public WebSocketConfig(CanalEventosWebSocket canal) {
        this.canal = canal;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(canal, "/ws/events").setAllowedOrigins("*");
    }
}
