package br.com.fademy.infrastructure.socket.comando;

import br.com.fademy.infrastructure.socket.ClienteHandler;

public interface ComandoDoTerminal {

    String nome();

    String descricao();

    void executar(ClienteHandler cliente, String argumentos);
}
