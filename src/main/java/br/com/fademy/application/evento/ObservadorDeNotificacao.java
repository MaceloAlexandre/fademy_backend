package br.com.fademy.application.evento;

import br.com.fademy.application.gateway.NotificacaoGateway;
import br.com.fademy.domain.notificacao.Notificacao;

public class ObservadorDeNotificacao implements ObservadorDeEventos {

    private final NotificacaoGateway notificacoes;

    public ObservadorDeNotificacao(NotificacaoGateway notificacoes) {
        this.notificacoes = notificacoes;
    }

    @Override
    public void aoOcorrer(EventoDeNotificacao evento) {
        notificacoes.criar(Notificacao.nova(evento.tipo(), evento.destinatarioId(), evento.atorId(), evento.refId(),
                evento.ocorridoEm()));
    }
}
