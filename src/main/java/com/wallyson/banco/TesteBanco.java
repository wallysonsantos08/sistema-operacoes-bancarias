package com.wallyson.banco;

import com.wallyson.banco.exception.ContaInvalidaException;
import com.wallyson.banco.exception.SaldoInsuficienteException;
import com.wallyson.banco.exception.ValorInvalidoException;
import com.wallyson.banco.model.Cliente;
import com.wallyson.banco.model.Conta;
import com.wallyson.banco.model.ContaCorrente;
import com.wallyson.banco.model.ContaPoupanca;
import com.wallyson.banco.model.Transacao;
import com.wallyson.banco.service.Banco;

/**
 * Testes do sistema, sem JUnit e sem dependências.
 *
 * Usa "assert" do próprio Java, então precisa da flag -ea para valer:
 *
 *     javac -d out $(find src/main/java -name "*.java")
 *     java -ea -cp out com.wallyson.banco.TesteBanco
 *
 * Sem a flag, os asserts são ignorados e tudo passa "de mentira".
 */
public class TesteBanco {

    private static int testes = 0;

    public static void main(String[] args) {
        depositoAumentaSaldo();
        saqueDiminuiSaldo();
        naoPermiteSacarAcimaDoDisponivel();
        naoPermiteValorNegativo();
        transfereEntreContas();
        naoPermiteTransferirParaMesmaConta();
        contaCorrenteUsaChequeEspecial();
        contaCorrenteCobraTarifa();
        contaPoupancaRendeJuros();
        extratoRegistraMovimentacoes();
        extratoNaoPodeSerAlteradoDeFora();
        naoPermiteContaDuplicada();

        System.out.println("\n" + testes + " testes executados, todos passaram.");
    }

    // ------------------------------------------------------------------

    private static void depositoAumentaSaldo() {
        Conta conta = novaCorrente("1001-1");
        conta.depositar(100.0);
        verificar("depósito soma ao saldo", 100.0, conta.getSaldo());
    }

    private static void saqueDiminuiSaldo() {
        Conta conta = novaCorrente("1001-1");
        conta.depositar(100.0);
        conta.sacar(40.0);
        verificar("saque subtrai do saldo", 60.0, conta.getSaldo());
    }

    private static void naoPermiteSacarAcimaDoDisponivel() {
        Conta conta = new ContaCorrente(new Cliente("Teste", "111"), "1001-1", 0, 0);
        conta.depositar(50.0);
        boolean lancou = false;
        try {
            conta.sacar(51.0);
        } catch (SaldoInsuficienteException e) {
            lancou = true;
        }
        verificar("saque acima do disponível é barrado", true, lancou);
    }

    private static void naoPermiteValorNegativo() {
        Conta conta = novaCorrente("1001-1");
        boolean lancou = false;
        try {
            conta.depositar(-10.0);
        } catch (ValorInvalidoException e) {
            lancou = true;
        }
        verificar("valor negativo é barrado", true, lancou);
    }

    private static void transfereEntreContas() {
        Banco banco = new Banco("Teste");
        Conta origem = novaCorrente("1001-1");
        Conta destino = novaCorrente("2002-2");
        banco.abrirConta(origem);
        banco.abrirConta(destino);

        origem.depositar(300.0);
        banco.transferir("1001-1", "2002-2", 100.0);

        verificar("origem perde o valor", 200.0, origem.getSaldo());
        verificar("destino recebe o valor", 100.0, destino.getSaldo());
    }

    private static void naoPermiteTransferirParaMesmaConta() {
        Banco banco = new Banco("Teste");
        Conta conta = novaCorrente("1001-1");
        banco.abrirConta(conta);
        conta.depositar(100.0);

        boolean lancou = false;
        try {
            banco.transferir("1001-1", "1001-1", 10.0);
        } catch (ContaInvalidaException e) {
            lancou = true;
        }
        verificar("transferência para a mesma conta é barrada", true, lancou);
    }

    private static void contaCorrenteUsaChequeEspecial() {
        Conta corrente = new ContaCorrente(new Cliente("Teste", "111"), "1001-1", 200.0, 0);
        corrente.depositar(100.0);

        verificar("disponível inclui o limite", 300.0, corrente.getSaldoDisponivel());

        corrente.sacar(250.0);
        verificar("saque pode deixar o saldo negativo", -150.0, corrente.getSaldo());
    }

    private static void contaCorrenteCobraTarifa() {
        Conta corrente = new ContaCorrente(new Cliente("Teste", "111"), "1001-1", 0, 15.0);
        corrente.depositar(100.0);
        corrente.aplicarRegraMensal();
        verificar("tarifa é descontada no fechamento", 85.0, corrente.getSaldo());
    }

    private static void contaPoupancaRendeJuros() {
        Conta poupanca = new ContaPoupanca(new Cliente("Teste", "111"), "2002-2", 0.01);
        poupanca.depositar(1000.0);
        poupanca.aplicarRegraMensal();
        verificar("rendimento de 1% ao mês", 1010.0, poupanca.getSaldo());
    }

    private static void extratoRegistraMovimentacoes() {
        Conta conta = novaCorrente("1001-1");
        conta.depositar(100.0);
        conta.sacar(30.0);
        verificar("duas movimentações no extrato", 2, conta.getExtrato().size());
        verificar("a primeira é um depósito", Transacao.Tipo.DEPOSITO, conta.getExtrato().get(0).getTipo());
    }

    private static void extratoNaoPodeSerAlteradoDeFora() {
        Conta conta = novaCorrente("1001-1");
        conta.depositar(100.0);

        boolean lancou = false;
        try {
            conta.getExtrato().clear();
        } catch (UnsupportedOperationException e) {
            lancou = true;
        }
        verificar("extrato é somente leitura por fora", true, lancou);
    }

    private static void naoPermiteContaDuplicada() {
        Banco banco = new Banco("Teste");
        banco.abrirConta(novaCorrente("1001-1"));

        boolean lancou = false;
        try {
            banco.abrirConta(novaCorrente("1001-1"));
        } catch (ContaInvalidaException e) {
            lancou = true;
        }
        verificar("número de conta duplicado é barrado", true, lancou);
    }

    // ------------------------------------------------------------------

    private static Conta novaCorrente(String numero) {
        return new ContaCorrente(new Cliente("Teste", "111.222.333-44"), numero);
    }

    private static void verificar(String descricao, Object esperado, Object obtido) {
        testes++;
        boolean iguais = esperado.equals(obtido);
        System.out.printf("%s %s (esperado: %s | obtido: %s)%n",
                iguais ? "[ok]  " : "[FALHOU]", descricao, esperado, obtido);
        assert iguais : descricao + " (esperado: " + esperado + " | obtido: " + obtido + ")";
    }
}
