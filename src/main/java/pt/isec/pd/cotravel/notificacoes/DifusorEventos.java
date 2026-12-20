package pt.isec.pd.cotravel.notificacoes;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * O ponto central: os controladores avisam aqui uma vez e isto manda para todos os canais.
 *
 * O envio corre numa thread à parte, e não na thread do pedido REST.
 * Assim o pedido não fica à espera de um observador lento (um callback RMI pode demorar).
 */
@Component
public class DifusorEventos {
    private static final Logger log = LoggerFactory.getLogger(DifusorEventos.class);

    private final List<CanalEventos> canais;

    // Uma só thread: os eventos saem pela ordem em que chegaram (slides PD-4)
    private final ExecutorService envio = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "difusor-eventos");
        t.setDaemon(true);
        return t;
    });

    // O Spring injeta aqui todos os @Component que implementam CanalEventos
    public DifusorEventos(List<CanalEventos> canais) {
        this.canais = canais;
        log.info("Canais de notificação ativos: {}", canais.stream().map(c -> c.getClass().getSimpleName()).toList());
    }

    public void publicar(Evento evento) {
        envio.execute(() -> {
            // percorre os canais todos e manda o evento a cada um
            for (CanalEventos canal : canais) {
                try {
                    canal.enviar(evento);
                } catch (Exception e) {
                    // um canal partido não pode impedir os outros de receber
                    log.warn("O canal {} falhou: {}", canal.getClass().getSimpleName(), e.getMessage());
                }
            }
        });
    }

    /**
     * Para os eventos do CoTravel (viagem criada, etc.): o utilizador é quem fez o pedido.
     * O email está no utilizador autenticado deste pedido.
     */
    public void publicarSucesso(TipoEvento tipo, String detalhe) {
        // tem de ser lido AQUI, e não dentro do execute: na thread do envio o SecurityContext está vazio
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth == null ? null : auth.getName();
        publicar(Evento.sucesso(tipo, email, detalhe));
    }

    @PreDestroy
    void parar() {
        envio.shutdown();
    }
}
