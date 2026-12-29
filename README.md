# sistema-operacoes-bancarias

Exercício de **Programação Orientada a Objetos** em Java puro, para treinar os quatro pilares na
prática: **encapsulamento**, **herança**, **polimorfismo** e **abstração** — além de **exceções
customizadas**.

Não há framework aqui, nem Spring, nem banco de dados. A ideia é você ler uma classe por vez e ver
cada conceito em código pequeno e direto.

---

## 1. O que o sistema faz

- Cadastra contas (**corrente** e **poupança**) e clientes.
- Deposita, saca e transfere entre contas.
- Calcula tarifas e rendimento, cada tipo de conta do seu jeito.
- Emite extrato com o histórico de movimentações.
- Recusa operações inválidas com mensagens claras.

## 2. Como rodar

Pré-requisitos: **Java 17** ou superior. Sem Maven, sem dependências.

```bash
git clone https://github.com/wallysonsantos08/sistema-operacoes-bancarias.git
cd sistema-operacoes-bancarias

# compilar
javac -d out $(find src/main/java -name "*.java")

# rodar a demonstração
java -cp out com.wallyson.banco.Main
```

## 3. Como rodar os testes

```bash
java -ea -cp out com.wallyson.banco.TesteBanco
```

Os testes usam o `assert` do próprio Java, por isso a flag `-ea` é obrigatória.
Sem ela, nada é verificado e tudo passa "de mentira".

## 4. Os conceitos, um por um

### Encapsulamento

O saldo de uma conta **não** tem setter. Ele só muda através de `depositar`, `sacar` e
`transferir`, que validam antes de mexer em qualquer coisa.

```java
// Conta.java
public double getSaldo() {
    return saldo;          // leitura liberada
}

protected void alterarSaldo(double valor) {
    this.saldo += valor;   // alteração só por dentro do pacote
}
```

Se o saldo fosse um campo público, qualquer parte do programa poderia deixá-lo negativo. Aqui,
sacar mais do que existe lança `SaldoInsuficienteException`.

O extrato vai além: `getExtrato()` devolve uma lista **imutável**, então ninguém de fora consegue
apagar movimentações.

### Herança

`ContaCorrente` e `ContaPoupanca` **são** contas: herdam número, titular, saldo e histórico, e
cada uma muda o que precisa.

```
Conta (abstrata)
├── ContaCorrente   → cobra tarifa mensal, permite cheque especial
└── ContaPoupanca   → rende juros sobre o saldo, sem tarifa
```

### Polimorfismo

`Conta` declara `tipoDeConta()` e `aplicarRegraMensal()`, mas não diz como. Cada filha responde
do seu jeito, e o sistema trata as duas pela mesma referência:

```java
Conta conta = new ContaCorrente(titular, "1001-1");
listaDeContas.add(conta);

for (Conta c : listaDeContas) {
    c.aplicarRegraMensal();   // chama a versão certa em tempo de execução
}
```

O melhor exemplo é `getSaldoDisponivel()`: na conta comum é o próprio saldo; na corrente,
inclui o cheque especial. Quem chama `sacar()` não precisa saber de nada disso.

### Abstração

`Conta` é uma classe abstrata: representa o conceito de "conta", mas não existe conta genérica no
sistema. Ninguém instancia `new Conta(...)` — o compilador não deixa.

### Exceções customizadas

| Exceção | Quando acontece |
|---|---|
| `SaldoInsuficienteException` | saque ou transferência maior que o saldo disponível |
| `ValorInvalidoException` | depósito, saque ou transferência com valor zero ou negativo |
| `ContaInvalidaException` | operação com conta nula, duplicada ou igual à de origem |
| `ContaInexistenteException` | busca por número de conta que não existe |

Todas herdam de `BancoException`, que estende `RuntimeException`. Assim você pode capturar
qualquer erro do sistema de uma vez:

```java
try {
    conta.sacar(-50);
} catch (BancoException e) {          // pega qualquer erro do banco
    System.out.println("Não deu: " + e.getMessage());
}
```

Repare que cada exceção monta a mensagem com os valores envolvidos: "disponível R$ 100,00,
solicitado R$ 250,00". O usuário entende o problema sem precisar de explicação extra.

## 5. Estrutura

```
src/main/java/com/wallyson/banco/
├── Main.java                    # demonstração, com exemplos comentados
├── TesteBanco.java              # testes com asserts do Java (rode com -ea)
├── model/
│   ├── Conta.java               # classe abstrata
│   ├── ContaCorrente.java
│   ├── ContaPoupanca.java
│   ├── Cliente.java
│   └── Transacao.java           # o "extrato": uma movimentação com data e tipo
├── service/
│   └── Banco.java               # guarda as contas, faz transferências e busca
└── exception/
    ├── BancoException.java
    ├── SaldoInsuficienteException.java
    ├── ValorInvalidoException.java
    ├── ContaInvalidaException.java
    └── ContaInexistenteException.java
```

## 6. Ordem de leitura sugerida

1. `Cliente` — a classe mais simples do projeto.
2. `Transacao` — como se representa uma movimentação.
3. `Conta` — o coração: campos privados, métodos abstratos e operações validadas.
4. `ContaCorrente` e `ContaPoupanca` — o que cada filha muda.
5. `Banco` — a transferência entre duas contas.
6. `Main` — tudo funcionando junto.

## 7. Ideias para treinar mais

- Criar `ContaSalario`, que não permite saque.
- Fazer `Transacao` virar um record (Java 17) e comparar com a classe atual.
- Acrescentar `ContaInvestimento`, com rendimento variável.
- Trocar `double` por `BigDecimal` e explicar por que isso é melhor para dinheiro.
- Guardar o histórico de transferências no `Banco`, e não só em cada conta.

## 8. Tecnologias

Java 17 · sem dependências externas

---

Projeto de estudo de Wallyson José de Santana Santos.
