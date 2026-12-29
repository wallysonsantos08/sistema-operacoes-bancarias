package com.wallyson.banco.exception;

/**
 * Lançada quando a conta envolvida na operação é nula ou não serve para ela.
 *
 * Exemplo: transferir para a mesma conta de origem, ou transferir para null.
 */
public class ContaInvalidaException extends BancoException {

    public ContaInvalidaException(String motivo) {
        super("Conta inválida: " + motivo);
    }
}
