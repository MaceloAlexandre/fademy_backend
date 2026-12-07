package br.com.fademy.application.service;

import br.com.fademy.application.gateway.ArmazenamentoGateway;
import br.com.fademy.application.gateway.BloqueioGateway;
import br.com.fademy.application.gateway.ConversaGateway;
import br.com.fademy.application.gateway.MensagemGateway;
import br.com.fademy.application.gateway.NotificacaoGateway;
import br.com.fademy.application.gateway.TempoRealGateway;
import br.com.fademy.application.usecase.ArquivoEnviado;
import br.com.fademy.domain.conversa.Conversa;
import br.com.fademy.domain.conversa.Mensagem;
import br.com.fademy.domain.excecao.AcessoNegadoException;
import br.com.fademy.domain.excecao.DadosInvalidosException;
import br.com.fademy.domain.excecao.RecursoNaoEncontradoException;
import br.com.fademy.domain.notificacao.Notificacao;
import br.com.fademy.domain.notificacao.TipoNotificacao;
import br.com.fademy.domain.usuario.Papel;
import br.com.fademy.domain.usuario.Visualizador;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class MensagensServiceTest {

    private final ConversaGateway conversas = mock();
    private final MensagemGateway mensagens = mock();
    private final BloqueioGateway bloqueios = mock();
    private final ArmazenamentoGateway armazenamento = mock();
    private final NotificacaoGateway notificacoes = mock();
    private final TempoRealGateway tempoReal = mock();
    private final MensagensService service = new MensagensService(
            conversas, mensagens, bloqueios, armazenamento, Publicadores.queNotifica(notificacoes), tempoReal);

    private final Visualizador ana = new Visualizador("ana", Papel.ALUNO, "inst");
    private final ArquivoEnviado foto = new ArquivoEnviado(new byte[]{1}, "image/jpeg");

    @BeforeEach
    void cenario() {
        when(conversas.buscarPorId("c")).thenReturn(Optional.of(
                new Conversa("c", List.of("ana", "bia"), "ana", Instant.now(), Instant.now())));
        when(mensagens.criar(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void notificaOOutroMembroDepoisDeGravarEAntesDoTempoReal() {
        Mensagem mensagem = service.enviar(ana, "c", "oi", List.of());

        InOrder ordem = inOrder(mensagens, conversas, notificacoes, tempoReal);
        ordem.verify(mensagens).criar(any());
        ordem.verify(conversas).registrarAtividade("c", mensagem.criadaEm());
        ordem.verify(notificacoes).criar(new Notificacao(
                null, "bia", "ana", TipoNotificacao.MESSAGE_RECEIVED, "c", false, mensagem.criadaEm()));
        ordem.verify(tempoReal).novaMensagem("bia", mensagem);
        verifyNoMoreInteractions(notificacoes, tempoReal);
    }

    @Test
    void conversaInexistente() {
        recusa(ana, "nenhuma", "oi", List.of(), RecursoNaoEncontradoException.class, "Conversation not found");
    }

    @Test
    void quemNaoEhMembro() {
        recusa(new Visualizador("carla", Papel.ALUNO, "inst"), "c", "oi", List.of(),
                AcessoNegadoException.class, "Forbidden");
    }

    @Test
    void bloqueioEntreOsMembros() {
        when(bloqueios.existeEntre("ana", "bia")).thenReturn(true);

        recusa(ana, "c", "oi", List.of(), AcessoNegadoException.class, "Forbidden");
    }

    @Test
    void semTextoNemImagem() {
        recusa(ana, "c", "  ", List.of(), DadosInvalidosException.class, "text or media is required");
    }

    @Test
    void tipoDeArquivoInvalido() {
        recusa(ana, "c", "oi", List.of(new ArquivoEnviado(new byte[]{1}, "text/plain")),
                DadosInvalidosException.class, "Invalid file type");
    }

    @Test
    void imagensDemais() {
        recusa(ana, "c", "oi", Collections.nCopies(5, foto), DadosInvalidosException.class, "File upload error");
    }

    @Test
    void falhaAoGuardarAImagemNaoNotifica() {
        doThrow(new IllegalStateException("armazenamento")).when(armazenamento).enviar(any(), any());

        assertThatThrownBy(() -> service.enviar(ana, "c", "oi", List.of(foto))).hasMessage("armazenamento");
        verifyNoInteractions(notificacoes, tempoReal);
    }

    @Test
    void falhaAoGravarAMensagemNaoNotifica() {
        doThrow(new IllegalStateException("banco")).when(mensagens).criar(any());

        assertThatThrownBy(() -> service.enviar(ana, "c", "oi", List.of())).hasMessage("banco");
        verifyNoInteractions(notificacoes, tempoReal);
    }

    private void recusa(Visualizador quem, String conversaId, String texto, List<ArquivoEnviado> imagens,
                        Class<? extends Exception> tipo, String mensagem) {
        assertThatThrownBy(() -> service.enviar(quem, conversaId, texto, imagens))
                .isInstanceOf(tipo)
                .hasMessage(mensagem);
        verifyNoInteractions(mensagens, armazenamento, notificacoes, tempoReal);
    }
}
