package com.wallyson.banco.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Uma movimentação da conta: o que aconteceu, quanto e quando.
 *
 * É a peça que forma o extrato. Cada depósito, saque, transferência ou
 * tarifa vira uma Transacao guardada na conta.
 */
public class Transacao {

    /** Cada tipo de movimentação que o sistema registra. */
    public enum Tipo {
        DEPOSITO("Depósito"),
        SAQUE("Saque"),
        TRANSFERENCIA_ENVIADA("Transferência enviada"),
        TRANSFERENCIA_RECEBIDA("Transferência recebida"),
        TARIFA("Tarifa"),
        RENDIMENTO("Rendimento");

        private final String descricao;

        Tipo(String descricao) {
            this.descricao = descricao;
        }

        public String getDescricao() {
            return descricao;
        }
    }

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Tipo tipo;
    private final double valor;
    private final LocalDateTime data;
    private final String observacao;

    public Transacao(Tipo tipo, double valor, String observacao) {
        this.tipo = tipo;
        this.valor = valor;
        this.data = LocalDateTime.now();
        this.observacao = observacao;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public double getValor() {
        return valor;
    }

    public LocalDateTime getData() {
        return data;
    }

    public String getObservacao() {
        return observacao;
    }

    /**
     * Linha do extrato já formatada.
     *
     * Deixar a formatação aqui, e não no main, evita que cada tela
     * invente um jeito diferente de mostrar a mesma movimentação.
     */
    @Override
    public String toString() {
        String linha = String.format("%s | %-22s | R$ %10.2f",
                data.format(FORMATO), tipo.getDescricao(), valor);
        return observacao == null || observacao.isBlank() ? linha : linha + " | " + observacao;
    }
}
