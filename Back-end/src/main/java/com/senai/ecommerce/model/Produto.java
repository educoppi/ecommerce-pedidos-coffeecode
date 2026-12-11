package com.senai.ecommerce.model;

import com.senai.ecommerce.exception.EstoqueInsuficienteException;

public class Produto {
    private Long id;
    private String codigo;
    private String nome;
    private String descricao;
    private double preco;
    private int quantidadeEmEstoque;
    private boolean ativo;

    public Produto() {
    }

    public Produto(String codigo, String nome, String descricao, double preco, int quantidadeEmEstoque, boolean ativo) {
        setCodigoInterno(codigo);
        setNome(nome);
        setDescricao(descricao);
        setPreco(preco);
        setQuantidadeEmEstoque(quantidadeEmEstoque);
        setAtivo(ativo);
    }

    private void setCodigoInterno(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("O código do produto não pode ser nulo ou vazio.");
        }
        this.codigo = codigo.trim();
    }

    public boolean temEstoqueDisponivel(int quantidade) {
        return this.ativo && quantidade > 0 && this.quantidadeEmEstoque >= quantidade;
    }

    public void baixarEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade para baixa de estoque deve ser positiva.");
        }
        if (!this.ativo) {
            throw new IllegalArgumentException("Não é possível baixar estoque de um produto inativo.");
        }
        if (quantidade > this.quantidadeEmEstoque) {
            throw new EstoqueInsuficienteException(
                    this.codigo,
                    quantidade,
                    this.quantidadeEmEstoque,
                    "reduza a quantidade ou reponha o estoque."
            );
        }
        this.quantidadeEmEstoque -= quantidade;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do produto não pode ser nulo ou vazio.");
        }
        this.nome = nome.trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("A descrição do produto não pode ser nula ou vazia.");
        }
        this.descricao = descricao.trim();
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        if (preco <= 0) {
            throw new IllegalArgumentException("O preço do produto deve ser maior que zero.");
        }
        this.preco = preco;
    }

    public int getQuantidadeEmEstoque() {
        return quantidadeEmEstoque;
    }

    public void setQuantidadeEmEstoque(int quantidadeEmEstoque) {
        if (quantidadeEmEstoque < 0) {
            throw new IllegalArgumentException("A quantidade em estoque não pode ser negativa.");
        }
        this.quantidadeEmEstoque = quantidadeEmEstoque;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}