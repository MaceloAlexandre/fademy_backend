package br.com.fademy.infrastructure.socket.comando;

import br.com.fademy.application.usecase.ListarConversasUseCase;
import br.com.fademy.application.usecase.ListarConversasUseCase.ConversaDetalhada;
import br.com.fademy.application.usecase.MensagensUseCase;
import br.com.fademy.domain.excecao.AcessoNegadoException;
import br.com.fademy.domain.excecao.DadosInvalidosException;
import br.com.fademy.domain.excecao.RecursoNaoEncontradoException;
import br.com.fademy.infrastructure.socket.ClienteHandler;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(2)
public class ComandoEnviar implements ComandoDoTerminal {

    private final ListarConversasUseCase conversas;
    private final MensagensUseCase mensagens;

    public ComandoEnviar(ListarConversasUseCase conversas, MensagensUseCase mensagens) {
        this.conversas = conversas;
        this.mensagens = mensagens;
    }

    @Override
    public String nome() {
        return "ENVIAR";
    }

    @Override
    public String descricao() {
        return "ENVIAR <número> <texto>: envia uma mensagem para a conversa escolhida";
    }

    @Override
    public void executar(ClienteHandler cliente, String argumentos) {
        String[] partes = argumentos.split("\\s+", 2);

        if (partes.length < 2) {
            cliente.enviarMensagem("Use: ENVIAR <número> <texto>");
            return;
        }

        if (cliente.conversas() == null) {
            cliente.guardarConversas(conversas.conversas(cliente.visualizador()));
        }

        ConversaDetalhada conversa = escolhida(cliente.conversas(), partes[0]);

        if (conversa == null) {
            cliente.enviarMensagem("Conversa inválida.");
            return;
        }

        try {
            mensagens.enviar(cliente.visualizador(), conversa.conversa().id(), partes[1], List.of());
            cliente.enviarMensagem("Mensagem enviada.");
        } catch (AcessoNegadoException | DadosInvalidosException | RecursoNaoEncontradoException e) {
            cliente.enviarMensagem("Não foi possível enviar: " + e.getMessage());
        }
    }

    private static ConversaDetalhada escolhida(List<ConversaDetalhada> lista, String numero) {
        try {
            return lista.get(Integer.parseInt(numero) - 1);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            return null;
        }
    }
}
