package br.com.fademy.infrastructure.socket;

import br.com.fademy.application.gateway.TokenGateway;
import br.com.fademy.application.usecase.AutenticarUseCase;
import br.com.fademy.application.usecase.ListarConversasUseCase;
import br.com.fademy.application.usecase.VerPerfilUseCase;
import br.com.fademy.domain.conversa.Mensagem;
import br.com.fademy.domain.excecao.DadosInvalidosException;
import br.com.fademy.domain.excecao.NaoAutenticadoException;
import br.com.fademy.domain.usuario.Usuario;
import br.com.fademy.domain.usuario.Visualizador;
import br.com.fademy.infrastructure.socket.comando.ComandoDoTerminal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ServidorTcp implements SmartLifecycle {

    private final int portaConfigurada;
    private final ClientesConectados clientes;
    private final AutenticarUseCase autenticar;
    private final TokenGateway tokens;
    private final VerPerfilUseCase perfil;
    private final ListarConversasUseCase conversas;
    private final Map<String, ComandoDoTerminal> comandos;
    private ServerSocket serverSocket;

    public ServidorTcp(@Value("${fademy.tcp.porta}") int portaConfigurada, ClientesConectados clientes,
                       AutenticarUseCase autenticar, TokenGateway tokens, VerPerfilUseCase perfil,
                       ListarConversasUseCase conversas, List<ComandoDoTerminal> comandos) {
        this.portaConfigurada = portaConfigurada;
        this.clientes = clientes;
        this.autenticar = autenticar;
        this.tokens = tokens;
        this.perfil = perfil;
        this.conversas = conversas;
        this.comandos = comandos.stream()
                .collect(Collectors.toMap(ComandoDoTerminal::nome, Function.identity()));
    }

    @Override
    public void start() {
        try {
            serverSocket = new ServerSocket(portaConfigurada);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível abrir a porta TCP " + portaConfigurada, e);
        }
        System.out.println("Servidor TCP iniciado na porta " + porta() + ".");

        Thread aceitador = new Thread(this::aceitarConexoes, "servidor-tcp");
        aceitador.setDaemon(true);
        aceitador.start();
    }

    private void aceitarConexoes() {
        try {
            while (true) {
                Socket socket = serverSocket.accept();

                ClienteHandler handler = new ClienteHandler(socket, this);

                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.out.println("Servidor TCP encerrado.");
        }
    }

    public boolean autenticar(ClienteHandler cliente, String email, String senha) {
        try {
            Visualizador visualizador = tokens.validar(autenticar.executar(email, senha));
            String nome = perfil.executar(visualizador, visualizador.id()).usuario().nome();
            cliente.entrou(visualizador, nome);
            return true;
        } catch (NaoAutenticadoException | DadosInvalidosException e) {
            return false;
        }
    }

    public void adicionarCliente(ClienteHandler cliente) {
        clientes.adicionar(cliente);
        System.out.println("Conectado pelo terminal: " + cliente.nome());
    }

    public void removerCliente(ClienteHandler cliente) {
        if (clientes.remover(cliente)) {
            System.out.println("Desconectado do terminal: " + cliente.nome());
        }
    }

    public void processarMensagem(ClienteHandler cliente, String mensagem) {
        String[] partes = mensagem.trim().split("\\s+", 2);
        ComandoDoTerminal comando = comandos.get(partes[0].toUpperCase());

        if (comando == null) {
            cliente.enviarMensagem("Comando inválido.");
            return;
        }

        comando.executar(cliente, partes.length > 1 ? partes[1] : "");
    }

    public void entregarNovaMensagem(ClienteHandler cliente, Mensagem mensagem) {
        String remetente = conversas.conversas(cliente.visualizador()).stream()
                .filter(conversa -> conversa.conversa().id().equals(mensagem.conversaId()))
                .flatMap(conversa -> conversa.membros().stream())
                .filter(membro -> membro.id().equals(mensagem.remetenteId()))
                .map(Usuario::nome)
                .findFirst()
                .orElse("(sem nome)");

        cliente.enviarMensagem("[" + remetente + "] " + (mensagem.texto() != null ? mensagem.texto() : "(imagem)"));
    }

    @Override
    public void stop() {
        try {
            serverSocket.close();
        } catch (IOException ignorada) {
        }
    }

    @Override
    public boolean isRunning() {
        return serverSocket != null && !serverSocket.isClosed();
    }

    public int porta() {
        return serverSocket.getLocalPort();
    }
}
