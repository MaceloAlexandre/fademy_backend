package br.com.fademy.application.evento;

import br.com.fademy.domain.notificacao.TipoNotificacao;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class PublicadorDeEventosTest {

    private final PublicadorDeEventos publicador = new PublicadorDeEventos();
    private final EventoDeNotificacao evento = new EventoDeNotificacao(
            TipoNotificacao.NEW_FOLLOWER, "bia", "ana", "id-follow", Instant.now());

    @Test
    void entregaATodosNaOrdemDeInscricaoENaMesmaThread() {
        List<String> entregas = new ArrayList<>();
        List<Thread> threads = new ArrayList<>();
        for (String nome : List.of("primeiro", "segundo", "terceiro")) {
            publicador.inscrever(recebido -> {
                assertThat(recebido).isSameAs(evento);
                entregas.add(nome);
                threads.add(Thread.currentThread());
            });
        }

        publicador.publicar(evento);

        assertThat(entregas).containsExactly("primeiro", "segundo", "terceiro");
        assertThat(threads).containsOnly(Thread.currentThread()).hasSize(3);
    }

    @Test
    void semObservadorNaoFazNada() {
        assertThatCode(() -> publicador.publicar(evento)).doesNotThrowAnyException();
    }
}
