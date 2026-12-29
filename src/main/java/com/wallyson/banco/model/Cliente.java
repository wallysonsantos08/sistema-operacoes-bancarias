package com.wallyson.banco.model;

import java.util.Objects;

/**
 * Cliente do banco.
 *
 * É imutável: uma vez criado, o CPF e o nome não mudam. Isso evita que uma
 * conta aponte para um titular que mudou de identidade no meio do caminho.
 */
public class Cliente {

    private final String nome;
    private final String cpf;

    public Cliente(String nome, String cpf) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do cliente é obrigatório");
        }
        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("O CPF do cliente é obrigatório");
        }
        this.nome = nome;
        this.cpf = cpf;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    /**
     * Mostra o CPF mascarado, como nos aplicativos de banco.
     *
     * Útil para exibir em tela sem expor o dado inteiro.
     */
    public String getCpfMascarado() {
        if (cpf.length() < 11) {
            return cpf;
        }
        return "***.***." + cpf.substring(6, 9) + "-**";
    }

    /** Dois clientes são iguais se o CPF for o mesmo. */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof Cliente)) {
            return false;
        }
        return cpf.equals(((Cliente) outro).cpf);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cpf);
    }

    @Override
    public String toString() {
        return nome + " (" + getCpfMascarado() + ")";
    }
}
