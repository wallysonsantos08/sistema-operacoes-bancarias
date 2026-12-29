package com.wallyson.banco.model;

import com.wallyson.banco.exception.ValorInvalidoException;

/**
 * Conta corrente.
 *
 * Duas diferenças em relação à conta comum:
 *  1. tem um limite de cheque especial, que aumenta o quanto pode ser sacado;
 *  2. cobra uma tarifa mensal, descontada mesmo que o saldo fique negativo.
 */
public class ContaCorrente extends Conta {

    /** Valor padrão da tarifa mensal, usado quando não se informa outro. */
    public static final double TARIFA_PADRAO = 15.0;

    private final double limiteChequeEspecial;
    private final double tarifaMensal;

    public ContaCorrente(Cliente titular, String numero) {
        this(titular, numero, 500.0, TARIFA_PADRAO);
    }

    public ContaCorrente(Cliente titular, String numero,
                         double limiteChequeEspecial, double tarifaMensal) {
        super(titular, numero);
        if (limiteChequeEspecial < 0) {
            throw new ValorInvalidoException("o limite do cheque especial não pode ser negativo");
        }
        if (tarifaMensal < 0) {
            throw new ValorInvalidoException("a tarifa mensal não pode ser negativa");
        }
        this.limiteChequeEspecial = limiteChequeEspecial;
        this.tarifaMensal = tarifaMensal;
    }

    @Override
    public String tipoDeConta() {
        return "Conta Corrente";
    }

    /**
     * Sobrescreve a regra da mãe: aqui o disponível inclui o cheque especial.
     *
     * É polimorfismo em ação. Quem chama sacar() não precisa saber que tipo de
     * conta está usando — o próprio objeto responde o quanto pode sair.
     */
    @Override
    public double getSaldoDisponivel() {
        return getSaldo() + limiteChequeEspecial;
    }

    @Override
    public void aplicarRegraMensal() {
        lancarSemValidarSaldo(-tarifaMensal, Transacao.Tipo.TARIFA,
                "tarifa mensal da conta corrente");
    }

    public double getLimiteChequeEspecial() {
        return limiteChequeEspecial;
    }

    public double getTarifaMensal() {
        return tarifaMensal;
    }
}
