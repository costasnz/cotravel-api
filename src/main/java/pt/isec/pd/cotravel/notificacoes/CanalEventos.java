package pt.isec.pd.cotravel.notificacoes;

/**
 * Um canal de notificação (TCP, RMI, gRPC, WebSocket). Cada canal é um @Component que implementa isto,
 * e o DifusorEventos encontra-o sozinho: não é preciso registá-lo em lado nenhum.
 *
 * Quem implementa tem de:
 *  - guardar os observadores numa coleção thread-safe (ligam-se e desligam-se a qualquer momento);
 *  - enviar o evento a todos e tirar da lista os que já não respondem;
 *  - não deixar escapar exceções por causa de um observador morto.
 */
public interface CanalEventos {
    void enviar(Evento evento);
}
