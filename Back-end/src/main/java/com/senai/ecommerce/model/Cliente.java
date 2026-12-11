package com.senai.ecommerce.model;

import com.senai.ecommerce.model.abstractClasses.Pessoa;

public class Cliente extends Pessoa {
    private String email;
    private String telefone;
    private String endereco;

    public Cliente() {
        super();
    }

    public Cliente(String nome, String documento, String email, String telefone, String endereco) {
        super(nome, documento);
        setEmail(email);
        setTelefone(telefone);
        setEndereco(endereco);
    }

    @Override
    public String getIdentificacao() {
        return getNome() + " (Doc.: " + getDocumento() + ")";
    }

    public String getCpf() {
        return getDocumento();
    }

    public void setCpf(String cpf) {
        setDocumento(cpf);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("E-mail inválido.");
        }
        this.email = email.trim();
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        if (telefone == null || telefone.isBlank()) {
            throw new IllegalArgumentException("O telefone não pode ser nulo ou vazio.");
        }
        this.telefone = telefone.trim();
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        if (endereco == null || endereco.isBlank()) {
            throw new IllegalArgumentException("O endereço não pode ser nulo ou vazio.");
        }
        this.endereco = endereco.trim();
    }
}