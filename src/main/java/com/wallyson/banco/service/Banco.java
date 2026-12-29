package com.wallyson.banco.service;

import com.wallyson.banco.exception.ContaInexistenteException;
import com.wallyson.banco.exception.ContaInvalidaException;
import com.wallyson.banco.model.Conta;
import com.wallyson.banco.model.Transacao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * O banco: guarda as contas e coordena as transferências.
 *
 * A transferência fica aqui, e não na Conta, porque envolve DUAS contas.
 * Deixar isso em Conta obrigaria uma conta a conhecer a outra, o que
 * aumentaria o acoplamento sem necessidade.
 */
public class Banco {

    private final String nome;
    private final List<Conta> contas = new ArrayList<>();

    public Banco(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    /** Abre uma conta no banco. */
    public void abrirConta(Conta conta) {
        if (conta == null) {
            throw new ContaInvalidaException("não é possível abrir uma conta nula");
        }
        if (existe(conta.getNumero())) {
            throw new ContaInvalidaException("já existe conta com o número " + conta.getNumero());
        }
        contas.add(conta);
    }

    /** Procura uma conta pelo número. */
    public Optional<Conta> procurar(String numero) {
        return contas.stream()
                .filter(c -> c.getNumero().equals(numero))
                .findFirst();
    }

    /** Procura uma conta pelo número, lançando exceção se não existir. */
    public Conta buscar(String numero) {
        return procurar(numero)
                .orElseThrow(() -> new ContaInexistenteException(numero));
    }

    /**
     * Transfere de uma conta para outra.
     *
     * O saque acontece primeiro: se a origem não tiver saldo, a exceção sobe
     * e o depósito nunca é feito. É isso que impede o dinheiro de "sumir"
     * no meio do caminho.
     */
    public void transferir(String numeroOrigem, String numeroDestino, double valor) {
        Conta origem = buscar(numeroOrigem);
        Conta destino = buscar(numeroDestino);

        if (origem.getNumero().equals(destino.getNumero())) {
            throw new ContaInvalidaException("origem e destino são a mesma conta");
        }

        origem.sacar(valor);
        destino.depositar(valor);

        origem.registrar(new Transacao(Transacao.Tipo.TRANSFERENCIA_ENVIADA, valor,
                "para a conta " + destino.getNumero()));
        destino.registrar(new Transacao(Transacao.Tipo.TRANSFERENCIA_RECEBIDA, valor,
                "da conta " + origem.getNumero()));
    }

    /** Aplica a regra mensal em todas as contas. */
    public void fecharMes() {
        contas.forEach(Conta::aplicarRegraMensal);
    }

    /** Tudo que o banco tem guardado, sem permitir alteração de fora. */
    public List<Conta> getContas() {
        return Collections.unmodifiableList(contas);
    }

    /** Soma de todos os saldos: o patrimônio sob custódia do banco. */
    public double getSaldoTotal() {
        return contas.stream()
                .mapToDouble(Conta::getSaldo)
                .sum();
    }

    private boolean existe(String numero) {
        return contas.stream().anyMatch(c -> c.getNumero().equals(numero));
    }
}
