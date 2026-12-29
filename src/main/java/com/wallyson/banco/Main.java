package com.wallyson.banco;

import com.wallyson.banco.exception.BancoException;
import com.wallyson.banco.model.Cliente;
import com.wallyson.banco.model.Conta;
import com.wallyson.banco.model.ContaCorrente;
import com.wallyson.banco.model.ContaPoupanca;
import com.wallyson.banco.service.Banco;

/**
 * Demonstração do sistema.
 *
 * A ordem abaixo segue a leitura sugerida no README:
 * cria clientes, abre contas, movimenta e mostra o extrato.
 * Cada bloco tem um comentário dizendo o conceito que está sendo usado.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== Demonstração do sistema bancário ===\n");

        // 1) Clientes
        Cliente ana = new Cliente("Ana Souza", "12345678901");
        Cliente bruno = new Cliente("Bruno Lima", "98765432100");

        // 2) Contas: aqui as filhas entram onde se espera a mãe (Conta).
        //    Isso só funciona por causa da herança.
        Conta correnteAna = new ContaCorrente(ana, "1001-1");
        Conta poupancaBruno = new ContaPoupanca(bruno, "2002-2");

        Banco banco = new Banco("Banco de Estudo");
        banco.abrirConta(correnteAna);
        banco.abrirConta(poupancaBruno);

        System.out.println("Contas abertas:");
        banco.getContas().forEach(c -> System.out.println("  " + c));
        System.out.println();

        // 3) Depósitos
        correnteAna.depositar(1000.00);
        poupancaBruno.depositar(500.00);

        // 4) Transferência entre contas de tipos diferentes.
        //    O banco não pergunta o tipo: cada objeto sabe o que fazer.
        banco.transferir("1001-1", "2002-2", 250.00);
        System.out.println("Transferência de R$ 250,00 da corrente para a poupança.");

        // 5) Saque usando o cheque especial da conta corrente.
        correnteAna.sacar(1200.00);
        System.out.println("Saque de R$ 1.200,00 na conta corrente (usa o cheque especial).\n");

        // 6) Fechamento do mês: tarifa na corrente, rendimento na poupança.
        //    Uma chamada só; cada conta aplica a sua própria regra.
        banco.fecharMes();
        System.out.println("Mês fechado: tarifa aplicada na corrente e rendimento na poupança.\n");

        // 7) Extratos
        banco.getContas().forEach(c -> {
            System.out.println(c.gerarExtrato());
        });

        System.out.printf("Saldo total sob custódia: R$ %.2f%n%n", banco.getSaldoTotal());

        // 8) Erros: cada operação inválida lança uma exceção do sistema.
        //    Repare que todas podem ser capturadas como BancoException.
        System.out.println("=== Testando as exceções ===");
        tentar("Depositar valor negativo", () -> correnteAna.depositar(-50));
        tentar("Sacar mais que o disponível", () -> poupancaBruno.sacar(999999));
        tentar("Transferir para a mesma conta", () -> banco.transferir("1001-1", "1001-1", 10));
        tentar("Buscar conta que não existe", () -> banco.buscar("9999-9"));

        System.out.println("\nFim da demonstração.");
    }

    /**
     * Executa uma operação e mostra o que aconteceu.
     *
     * Existe para não repetir try/catch quatro vezes no código acima.
     * O @FunctionalInterface Operacao permite passar um lambda.
     */
    private static void tentar(String descricao, Operacao operacao) {
        try {
            operacao.executar();
            System.out.println("  [ok] " + descricao);
        } catch (BancoException e) {
            System.out.println("  [erro] " + descricao + " -> " + e.getMessage());
        }
    }

    /** Uma operação qualquer que pode falhar. */
    @FunctionalInterface
    private interface Operacao {
        void executar();
    }
}
