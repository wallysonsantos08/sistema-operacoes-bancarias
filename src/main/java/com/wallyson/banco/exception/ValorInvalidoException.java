package com.wallyson.banco.exception;

/**
 * Lançada quando o valor não faz sentido: zero, negativo ou fora do limite.
 *
 * Sacar 0 ou depositar -100 não é erro de saldo, é erro de valor.
 * Separar os dois deixa a mensagem para o usuário mais precisa.
 */
public class ValorInvalidoException extends BancoException {

    public ValorInvalidoException(String motivo) {
        super("Valor inválido: " + motivo);
    }
}
