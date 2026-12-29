package com.wallyson.banco.exception;

/**
 * Mãe de todas as exceções do sistema bancário.
 *
 * Herdar dela permite capturar qualquer erro do banco com um único catch,
 * sem precisar listar cada tipo. E como ela estende RuntimeException,
 * não obriga a assinatura "throws" em todo método.
 */
public class BancoException extends RuntimeException {

    public BancoException(String mensagem) {
        super(mensagem);
    }
}
