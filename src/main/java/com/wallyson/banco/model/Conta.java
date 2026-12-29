package com.wallyson.banco.model;

import com.wallyson.banco.exception.SaldoInsuficienteException;
import com.wallyson.banco.exception.ValorInvalidoException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Conta bancária — a classe mãe do sistema.
 *
 * Por que ela é ABSTRATA?
 * Porque "conta" é um conceito, não um produto. No banco não existe uma conta
 * genérica: existe conta corrente ou poupança. Se alguém tentar
 * "new Conta(...)", o compilador impede.
 *
 * O que cada filha é OBRIGADA a responder:
 *  - tipoDeConta(): corrente ou poupança;
 *  - aplicarRegraMensal(): o que acontece todo mês com aquela conta.
 */
public abstract class Conta {

    private final String numero;
    private final Cliente titular;

    /**
     * O saldo é PRIVATE e não tem setter.
     *
     * Este é o encapsulamento: ninguém de fora escreve direto no saldo.
     * Ele só muda por depositar, sacar ou transferir, que validam antes.
     * Sem isso, nada impediria "conta.saldo = -9999".
     */
    private double saldo;

    private final List<Transacao> extrato = new ArrayList<>();

    protected Conta(Cliente titular, String numero) {
        if (titular == null) {
            throw new IllegalArgumentException("A conta precisa de um titular");
        }
        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException("A conta precisa de um número");
        }
        this.titular = titular;
        this.numero = numero;
    }

    // ---------------------------------------------------------------
    // Métodos abstratos: o contrato que cada filha implementa
    // ---------------------------------------------------------------

    /** Devolve o nome do tipo de conta. */
    public abstract String tipoDeConta();

    /** Aplica o que acontece todo mês: tarifa, rendimento, etc. */
    public abstract void aplicarRegraMensal();

    /** Quanto a conta pode sacar, contando o limite quando houver. */
    public double getSaldoDisponivel() {
        return saldo;
    }

    // ---------------------------------------------------------------
    // Operações
    // ---------------------------------------------------------------

    /** Coloca dinheiro na conta. */
    public void depositar(double valor) {
        validarValorPositivo(valor);
        alterarSaldo(valor);
        registrar(new Transacao(Transacao.Tipo.DEPOSITO, valor, null));
    }

    /** Retira dinheiro da conta, respeitando o limite disponível. */
    public void sacar(double valor) {
        validarValorPositivo(valor);
        if (valor > getSaldoDisponivel()) {
            throw new SaldoInsuficienteException(getSaldoDisponivel(), valor);
        }
        alterarSaldo(-valor);
        registrar(new Transacao(Transacao.Tipo.SAQUE, valor, null));
    }

    /**
     * Retira o valor sem consultar o limite disponível.
     *
     * É PROTECTED: só as filhas usam, para cobrar tarifa ou lançar rendimento.
     * O cliente do banco não pode chamar este método.
     */
    protected void lancarSemValidarSaldo(double valor, Transacao.Tipo tipo, String observacao) {
        alterarSaldo(valor);
        registrar(new Transacao(tipo, Math.abs(valor), observacao));
    }

    /** Muda o saldo. Também é protected: alteração só por dentro do pacote. */
    protected void alterarSaldo(double valor) {
        this.saldo += valor;
    }

    /** Guarda a movimentação no extrato. */
    protected void registrar(Transacao transacao) {
        extrato.add(transacao);
    }

    private void validarValorPositivo(double valor) {
        if (valor <= 0) {
            throw new ValorInvalidoException("o valor deve ser maior que zero");
        }
    }

    // ---------------------------------------------------------------
    // Leitura
    // ---------------------------------------------------------------

    public String getNumero() {
        return numero;
    }

    public Cliente getTitular() {
        return titular;
    }

    public double getSaldo() {
        return saldo;
    }

    /**
     * Devolve o extrato como lista imutável.
     *
     * Se devolvesse a lista de verdade, quem estivesse de fora poderia
     * apagar movimentações: "conta.getExtrato().clear()".
     */
    public List<Transacao> getExtrato() {
        return Collections.unmodifiableList(extrato);
    }

    /** Devolve uma cópia do extrato: serve para imprimir sem alterar o original. */
    public ExtratoImpresso gerarExtrato() {
        return new ExtratoImpresso(this);
    }

    @Override
    public String toString() {
        return String.format("Conta: %s | Titular: %s | Tipo: %s | Saldo: R$ %.2f",
                numero, titular.getNome(), tipoDeConta(), saldo);
    }

    /**
     * Classe interna que junta a conta e o extrato na hora de imprimir.
     *
     * Existe para o main não precisar repetir o mesmo laço de impressão
     * a cada conta do sistema.
     */
    public static class ExtratoImpresso {

        private final Conta conta;

        private ExtratoImpresso(Conta conta) {
            this.conta = conta;
        }

        public String texto() {
            StringBuilder sb = new StringBuilder();
            sb.append("=== Extrato ===\n");
            sb.append(conta).append("\n");
            sb.append("------------------------------\n");
            if (conta.extrato.isEmpty()) {
                sb.append("(nenhuma movimentação)\n");
            } else {
                for (Transacao t : conta.extrato) {
                    sb.append(t).append("\n");
                }
            }
            sb.append("------------------------------\n");
            sb.append(String.format("Saldo final: R$ %.2f%n", conta.saldo));
            return sb.toString();
        }

        @Override
        public String toString() {
            return texto();
        }
    }
}
