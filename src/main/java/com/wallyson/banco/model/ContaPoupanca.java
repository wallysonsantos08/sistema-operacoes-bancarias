package com.wallyson.banco.model;

import com.wallyson.banco.exception.ValorInvalidoException;

/**
 * Conta poupança.
 *
 * Não tem cheque especial e não paga tarifa. Em troca, rende juros
 * sobre o saldo todo mês.
 */
public class ContaPoupanca extends Conta {

    /** Taxa mensal padrão: 0,5% ao mês. */
    public static final double TAXA_PADRAO = 0.005;

    private final double taxaJurosMensal;

    public ContaPoupanca(Cliente titular, String numero) {
        this(titular, numero, TAXA_PADRAO);
    }

    public ContaPoupanca(Cliente titular, String numero, double taxaJurosMensal) {
        super(titular, numero);
        if (taxaJurosMensal < 0) {
            throw new ValorInvalidoException("a taxa de juros não pode ser negativa");
        }
        this.taxaJurosMensal = taxaJurosMensal;
    }

    @Override
    public String tipoDeConta() {
        return "Conta Poupança";
    }

    /**
     * Só rende se houver saldo positivo.
     *
     * Note que a filha usa apenas os métodos públicos/protected da mãe:
     * ela não tem acesso direto ao campo saldo, que continua privado.
     */
    @Override
    public void aplicarRegraMensal() {
        double rendimento = getSaldo() * taxaJurosMensal;
        if (rendimento > 0) {
            lancarSemValidarSaldo(rendimento, Transacao.Tipo.RENDIMENTO,
                    String.format("rendimento de %.2f%% sobre o saldo", taxaJurosMensal * 100));
        }
    }

    public double getTaxaJurosMensal() {
        return taxaJurosMensal;
    }
}
