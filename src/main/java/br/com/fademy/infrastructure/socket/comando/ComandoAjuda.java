package br.com.fademy.infrastructure.socket.comando;

import br.com.fademy.infrastructure.socket.ClienteHandler;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(4)
public class ComandoAjuda implements ComandoDoTerminal {

    private final ObjectProvider<ComandoDoTerminal> comandos;

    public ComandoAjuda(ObjectProvider<ComandoDoTerminal> comandos) {
        this.comandos = comandos;
    }

    @Override
    public String nome() {
        return "AJUDA";
    }

    @Override
    public String descricao() {
        return "AJUDA: mostra os comandos";
    }

    @Override
    public void executar(ClienteHandler cliente, String argumentos) {
        comandos.orderedStream().forEach(comando -> cliente.enviarMensagem(comando.descricao()));
        cliente.enviarMensagem(descricao());
    }
}
