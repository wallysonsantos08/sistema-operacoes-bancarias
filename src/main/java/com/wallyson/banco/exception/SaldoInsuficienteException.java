package com.wallyson.banco.exception;

/**
 * Lançada quando a operação é maior que o saldo disponível.
 *
 * A mensagem já vem montada com os dois valores: é o que o usuário precisa ver.
 */
public class SaldoInsuficienteException extends BancoException {

    public SaldoInsuficienteException(double saldoAtual, double valorSolicitado) {
        super(String.format(
                "Saldo insuficiente: disponível R$ %.2f, solicitado R$ %.2f",
                saldoAtual, valorSolicitado));
    }
}
