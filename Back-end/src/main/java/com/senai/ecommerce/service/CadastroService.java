package com.senai.ecommerce.service;

import com.senai.ecommerce.exception.ValidacaoNegocioException;
import com.senai.ecommerce.model.Cliente;
import com.senai.ecommerce.model.Produto;
import org.springframework.stereotype.Service;

@Service
public class CadastroService {

    public Cliente cadastrarCliente(String nome, String documento, String email, String telefone, String endereco) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoNegocioException(
                    "nome",
                    "o nome do cliente está em branco",
                    "informe o nome completo antes de concluir o cadastro."
            );
        }
        if (documento == null || documento.replaceAll("\\D", "").length() < 11) {
            throw new ValidacaoNegocioException(
                    "documento",
                    "o documento informado é inválido ou incompleto",
                    "digite um CPF/documento válido com ao menos 11 dígitos."
            );
        }
        if (email == null || !email.contains("@") || email.startsWith("@") || email.endsWith("@")) {
            throw new ValidacaoNegocioException(
                    "email",
                    "o e-mail não possui formato válido",
                    "informe um endereço de e-mail válido contendo '@' e domínio."
            );
        }
        if (telefone == null || telefone.replaceAll("\\D", "").length() < 8) {
            throw new ValidacaoNegocioException(
                    "telefone",
                    "o telefone é inválido ou curto demais",
                    "informe um número de telefone válido com DDD."
            );
        }
        if (endereco == null || endereco.isBlank()) {
            throw new ValidacaoNegocioException(
                    "endereco",
                    "o endereço de entrega não foi informado",
                    "preencha o logradouro e número para envio do pedido."
            );
        }
        return new Cliente(nome.trim(), documento.trim(), email.trim(), telefone.trim(), endereco.trim());
    }

    public Produto cadastrarProduto(String codigo, String nome, String descricao, double preco, int estoque, boolean ativo) {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacaoNegocioException(
                    "codigo",
                    "o código do produto está vazio",
                    "informe um código identificador único para o produto."
            );
        }
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoNegocioException(
                    "nome",
                    "o nome do produto está vazio",
                    "digite um nome descritivo para o produto."
            );
        }
        if (preco <= 0) {
            throw new ValidacaoNegocioException(
                    "preco",
                    "o preço deve ser maior que zero",
                    "informe um valor positivo para o produto."
            );
        }
        if (estoque < 0) {
            throw new ValidacaoNegocioException(
                    "quantidadeEmEstoque",
                    "o estoque inicial não pode ser negativo",
                    "informe zero ou uma quantidade positiva em estoque."
            );
        }
        return new Produto(codigo.trim(), nome.trim(), descricao, preco, estoque, ativo);
    }
}