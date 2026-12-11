package com.senai.ecommerce.model.abstractClasses;

public abstract class Pessoa {
    private Long id;
    private String nome;
    private String documento;

    protected Pessoa() {
    }

    protected Pessoa(String nome, String documento) {
        setNome(nome);
        setDocumento(documento);
    }

    public abstract String getIdentificacao();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome não pode ser nulo ou vazio.");
        }
        this.nome = nome.trim();
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        if (documento == null || documento.isBlank()) {
            throw new IllegalArgumentException("O documento não pode ser nulo ou vazio.");
        }
        this.documento = documento.trim();
    }
}