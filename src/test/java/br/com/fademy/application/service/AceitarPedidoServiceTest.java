package br.com.fademy.application.service;

import br.com.fademy.application.gateway.NotificacaoGateway;
import br.com.fademy.application.gateway.SeguirGateway;
import br.com.fademy.domain.excecao.AcessoNegadoException;
import br.com.fademy.domain.excecao.DadosInvalidosException;
import br.com.fademy.domain.excecao.RecursoNaoEncontradoException;
import br.com.fademy.domain.notificacao.Notificacao;
import br.com.fademy.domain.notificacao.TipoNotificacao;
import br.com.fademy.domain.social.Seguir;
import br.com.fademy.domain.social.StatusSeguir;
import br.com.fademy.domain.usuario.Papel;
import br.com.fademy.domain.usuario.Visualizador;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class AceitarPedidoServiceTest {

    private final SeguirGateway seguires = mock();
    private final NotificacaoGateway notificacoes = mock();
    private final AceitarPedidoService service =
            new AceitarPedidoService(seguires, Publicadores.queNotifica(notificacoes));

    private final Visualizador bia = new Visualizador("bia", Papel.ALUNO, "inst");

    @Test
    void gravaOStatusEDepoisNotificaQuemPediu() {
        Seguir pedido = pedido(StatusSeguir.PENDING);
        Instant antes = Instant.now();

        service.executar(bia, "id-follow");

        assertThat(pedido.status()).isEqualTo(StatusSeguir.ACCEPTED);
        InOrder ordem = inOrder(seguires, notificacoes);
        ordem.verify(seguires).atualizarStatus(pedido);
        ArgumentCaptor<Notificacao> captor = ArgumentCaptor.captor();
        ordem.verify(notificacoes).criar(captor.capture());
        verifyNoMoreInteractions(notificacoes);

        Notificacao n = captor.getValue();
        assertThat(n).isEqualTo(new Notificacao(
                null, "ana", "bia", TipoNotificacao.FOLLOW_ACCEPTED, "id-follow", false, n.criadaEm()));
        assertThat(n.criadaEm()).isBetween(antes, Instant.now());
    }

    @Test
    void pedidoInexistenteNaoNotifica() {
        recusa(bia, RecursoNaoEncontradoException.class, "Follow request not found");
    }

    @Test
    void soOSeguidoAceita() {
        pedido(StatusSeguir.PENDING);

        recusa(new Visualizador("ana", Papel.ALUNO, "inst"), AcessoNegadoException.class, "Forbidden");
    }

    @Test
    void pedidoJaAceitoNaoNotificaDeNovo() {
        pedido(StatusSeguir.ACCEPTED);

        recusa(bia, DadosInvalidosException.class, "No pending request");
    }

    @Test
    void falhaAoGravarNaoNotifica() {
        Seguir pedido = pedido(StatusSeguir.PENDING);
        doThrow(new IllegalStateException("banco")).when(seguires).atualizarStatus(pedido);

        assertThatThrownBy(() -> service.executar(bia, "id-follow")).hasMessage("banco");
        verifyNoInteractions(notificacoes);
    }

    private Seguir pedido(StatusSeguir status) {
        Seguir seguir = new Seguir("id-follow", "ana", "bia", status, Instant.now());
        when(seguires.buscarPorId("id-follow")).thenReturn(Optional.of(seguir));
        return seguir;
    }

    private void recusa(Visualizador quem, Class<? extends Exception> tipo, String mensagem) {
        assertThatThrownBy(() -> service.executar(quem, "id-follow"))
                .isInstanceOf(tipo)
                .hasMessage(mensagem);
        verify(seguires, never()).atualizarStatus(any());
        verifyNoInteractions(notificacoes);
    }
}
