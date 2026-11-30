package br.com.fademy.infrastructure.socket.comando;

import br.com.fademy.application.usecase.ListarConversasUseCase;
import br.com.fademy.application.usecase.ListarConversasUseCase.ConversaDetalhada;
import br.com.fademy.domain.usuario.Usuario;
import br.com.fademy.infrastructure.socket.ClienteHandler;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(1)
public class ComandoConversas implements ComandoDoTerminal {

    private final ListarConversasUseCase conversas;

    public ComandoConversas(ListarConversasUseCase conversas) {
        this.conversas = conversas;
    }

    @Override
    public String nome() {
        return "CONVERSAS";
    }

    @Override
    public String descricao() {
        return "CONVERSAS: lista suas conversas";
    }

    @Override
    public void executar(ClienteHandler cliente, String argumentos) {
        List<ConversaDetalhada> minhas = conversas.conversas(cliente.visualizador());
        cliente.guardarConversas(minhas);

        if (minhas.isEmpty()) {
            cliente.enviarMensagem("Nenhuma conversa.");
            return;
        }

        int numero = 1;

        for (ConversaDetalhada conversa : minhas) {
            cliente.enviarMensagem(numero++ + ") " + nomeDoOutroMembro(conversa, cliente.visualizador().id()));
        }
    }

    private static String nomeDoOutroMembro(ConversaDetalhada conversa, String meuId) {
        return conversa.membros().stream()
                .filter(membro -> !membro.id().equals(meuId))
                .map(Usuario::nome)
                .findFirst()
                .orElse("(sem nome)");
    }
}
