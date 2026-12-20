package pt.isec.pd.cotravel.notificacoes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

// Escreve cada evento no log da API. Serve para ver se os eventos saem antes de haver canais a sério.
@Component
public class CanalLog implements CanalEventos {
    private static final Logger log = LoggerFactory.getLogger(CanalLog.class);

    @Override
    public void enviar(Evento evento) {
        log.info("[evento] {}", evento);
    }
}
