package pt.isec.pd.cotravel.notificacoes;

import java.time.Instant;

/**
 * O que a API manda aos observadores.
 * O enunciado pede pelo menos o email, o instante e o resultado.
 * O detalhe é extra e pode vir a null.
 */
public record Evento(TipoEvento tipo, String utilizador, Instant instante, Resultado resultado, String detalhe) {

    public enum Resultado { SUCESSO, FALHA }

    public static Evento sucesso(TipoEvento tipo, String utilizador, String detalhe) {
        return new Evento(tipo, utilizador, Instant.now(), Resultado.SUCESSO, detalhe);
    }

    public static Evento falha(TipoEvento tipo, String utilizador, String motivo) {
        return new Evento(tipo, utilizador, Instant.now(), Resultado.FALHA, motivo);
    }

    // Uma linha legível, para quem mandar texto simples (ex.: TCP)
    @Override
    public String toString() {
        String quem = utilizador == null ? "(sem email)" : utilizador;
        String fim = detalhe == null ? "" : " - " + detalhe;
        return instante + " " + tipo + " " + quem + " " + resultado + fim;
    }
}
