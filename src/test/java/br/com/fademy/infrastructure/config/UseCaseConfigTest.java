package br.com.fademy.infrastructure.config;

import br.com.fademy.application.evento.EventoDeNotificacao;
import br.com.fademy.application.gateway.NotificacaoGateway;
import br.com.fademy.domain.notificacao.Notificacao;
import br.com.fademy.domain.notificacao.TipoNotificacao;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

class UseCaseConfigTest {

    @Test
    void publicadorDoBeanGravaNoGateway() {
        NotificacaoGateway notificacoes = mock();
        Instant agora = Instant.now();

        new UseCaseConfig().publicadorDeEventos(notificacoes).publicar(new EventoDeNotificacao(
                TipoNotificacao.POST_COMMENT, "ana", "bia", "p", agora));

        verify(notificacoes).criar(new Notificacao(null, "ana", "bia", TipoNotificacao.POST_COMMENT, "p", false, agora));
        verifyNoMoreInteractions(notificacoes);
    }
}
