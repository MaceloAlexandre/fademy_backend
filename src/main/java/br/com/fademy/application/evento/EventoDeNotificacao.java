package br.com.fademy.application.evento;

import br.com.fademy.domain.notificacao.TipoNotificacao;

import java.time.Instant;

public record EventoDeNotificacao(TipoNotificacao tipo, String destinatarioId, String atorId, String refId,
                                  Instant ocorridoEm) {
}
