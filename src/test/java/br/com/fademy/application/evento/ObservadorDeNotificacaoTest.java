package br.com.fademy.application.evento;

import br.com.fademy.application.gateway.NotificacaoGateway;
import br.com.fademy.domain.notificacao.Notificacao;
import br.com.fademy.domain.notificacao.TipoNotificacao;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Instant;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

class ObservadorDeNotificacaoTest {

    private final NotificacaoGateway notificacoes = mock();

    @ParameterizedTest
    @EnumSource(TipoNotificacao.class)
    void criaANotificacaoNaoLidaComOsDadosDoEvento(TipoNotificacao tipo) {
        Instant ocorridoEm = Instant.parse("2026-01-02T03:04:05Z");

        new ObservadorDeNotificacao(notificacoes)
                .aoOcorrer(new EventoDeNotificacao(tipo, "destino", "ator", "ref", ocorridoEm));

        verify(notificacoes).criar(new Notificacao(null, "destino", "ator", tipo, "ref", false, ocorridoEm));
        verifyNoMoreInteractions(notificacoes);
    }
}
