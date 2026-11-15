package com.ifba.sistema.service;

import com.ifba.sistema.model.Atividade;
import com.ifba.sistema.model.Evento;
import com.ifba.sistema.model.Participante;

public class GerenciadorService {
    private Evento[] eventos;
    private int indiceEvento;

    public GerenciadorService() {
        this.eventos = new Evento[10];
        this.indiceEvento = 0;
    }

    public boolean criarEvento(Evento evento) {
        if (indiceEvento >= eventos.length) {
            return false;
        }
        eventos[indiceEvento] = evento;
        indiceEvento++;
        return true;
    }

    public boolean realizarInscricao(Evento evento, Participante participante) {
        if (!verificarParticipanteInscrito(participante, evento)
                && validarCpf(participante.getCpf()) &&
                !validarEmail(participante.getEmail())) {
            return evento.cadastrarParticipante(participante);
        }
        return false;
    }

    public boolean adicionarAtividade(Atividade atividade) {
        Evento evento = atividade.getEvento();

        if (verificarConflitosEntreAtividades(evento, atividade)) {
            return false;
        }

        if (verificarConflitoPalestrante(evento, atividade)) {
            return false;
        }

        if (!validarCpf(atividade.getMinistrante().getCpf())) {
            return false;
        }

        return evento.adicionarAtividade(atividade);
    }

    private boolean verificarConflitosEntreAtividades(Evento evento, Atividade atividade) {
    return conflitoLocalHorario(evento.getAtividades(), atividade, 0);
}

    private boolean conflitoLocalHorario(Atividade[] atividades, Atividade nova, int i) {
    if (i >= atividades.length || atividades[i] == null) {
        return false;
    }
    Atividade atv = atividades[i];
    if (atv.getLocal().equals(nova.getLocal()) && atv.getHorario().equals(nova.getHorario())) {
        return true;
    }
    return conflitoLocalHorario(atividades, nova, i + 1);
}

    private boolean verificarConflitoPalestrante(Evento evento, Atividade novaAtividade) {
    return conflitoMinistrante(evento.getAtividades(), novaAtividade, 0);
}

    private boolean conflitoMinistrante(Atividade[] atividades, Atividade nova, int i) {
    if (i >= atividades.length || atividades[i] == null) {
        return false;
    }
    Atividade atv = atividades[i];
    if (atv.getMinistrante().getCpf().equals(nova.getMinistrante().getCpf())
            && atv.getHorario().equals(nova.getHorario())) {
        return true;
    }
    return conflitoMinistrante(atividades, nova, i + 1);
}

    private boolean verificarParticipanteInscrito(Participante participante, Evento evento) {
        Participante encontrado = evento.buscarParticipanteRecursivo(participante.getCpf(), 0);
        return encontrado != null;
    }

    private boolean validarCpf(String cpf) {
        return cpf.matches("\\d{11}");
    }

    private boolean validarEmail(String email) {
        return email.contains("@");
    }

    public Evento[] getEventos() {
        return eventos;
    }
}
