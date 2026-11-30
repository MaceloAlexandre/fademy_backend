package br.com.fademy.infrastructure.socket.comando;

import br.com.fademy.infrastructure.socket.ClienteHandler;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(3)
public class ComandoSair implements ComandoDoTerminal {

    @Override
    public String nome() {
        return "SAIR";
    }

    @Override
    public String descricao() {
        return "SAIR: encerra a conexão";
    }

    @Override
    public void executar(ClienteHandler cliente, String argumentos) {
        cliente.enviarMensagem("Até logo!");
        cliente.encerrar();
    }
}
