package br.com.fademy.application.evento;

import java.util.ArrayList;
import java.util.List;

public class PublicadorDeEventos {

    private final List<ObservadorDeEventos> observadores = new ArrayList<>();

    public void inscrever(ObservadorDeEventos observador) {
        observadores.add(observador);
    }

    public void publicar(EventoDeNotificacao evento) {
        for (ObservadorDeEventos observador : observadores) {
            observador.aoOcorrer(evento);
        }
    }
}
