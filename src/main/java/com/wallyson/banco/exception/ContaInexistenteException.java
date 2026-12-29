package com.wallyson.banco.exception;

/**
 * Lançada quando se procura uma conta que o banco não tem.
 */
public class ContaInexistenteException extends BancoException {

    public ContaInexistenteException(String numero) {
        super("Conta não encontrada: " + numero);
    }
}
