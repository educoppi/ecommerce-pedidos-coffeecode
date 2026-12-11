package com.senai.ecommerce.exception;

public class EstoqueInsuficienteException extends ECommerceException {
    private final String codigoProduto;
    private final int quantidadeSolicitada;
    private final int quantidadeDisponivel;

    public EstoqueInsuficienteException(
            String codigoProduto,
            int quantidadeSolicitada,
            int quantidadeDisponivel,
            String acaoSugerida
    ) {
        super(String.format(
                "Estoque insuficiente para o produto '%s': solicitado %d, disponível %d. O que fazer: %s",
                codigoProduto,
                quantidadeSolicitada,
                quantidadeDisponivel,
                acaoSugerida
        ));
        this.codigoProduto = codigoProduto;
        this.quantidadeSolicitada = quantidadeSolicitada;
        this.quantidadeDisponivel = quantidadeDisponivel;
    }

    public String getCodigoProduto() {
        return codigoProduto;
    }

    public int getQuantidadeSolicitada() {
        return quantidadeSolicitada;
    }

    public int getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }
}