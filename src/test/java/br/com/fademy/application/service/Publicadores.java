package br.com.fademy.application.service;

import br.com.fademy.application.evento.ObservadorDeNotificacao;
import br.com.fademy.application.evento.PublicadorDeEventos;
import br.com.fademy.application.gateway.NotificacaoGateway;

class Publicadores {

    static PublicadorDeEventos queNotifica(NotificacaoGateway notificacoes) {
        PublicadorDeEventos publicador = new PublicadorDeEventos();
        publicador.inscrever(new ObservadorDeNotificacao(notificacoes));
        return publicador;
    }
}
