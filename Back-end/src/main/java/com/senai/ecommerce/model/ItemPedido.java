package com.senai.ecommerce.model;

import com.senai.ecommerce.exception.ValidacaoNegocioException;
import java.math.BigDecimal;

public class ItemPedido {
    private Long id;
    private Produto produto;
    private int quantidade;
    private BigDecimal precoPraticado;

    public ItemPedido(Produto produto, int quantidade, BigDecimal precoPraticado) {
        setProduto(produto);
        setQuantidade(quantidade);
        setPrecoPraticadoInterno(precoPraticado);
    }

    public ItemPedido(Long id, Produto produto, int quantidade, BigDecimal precoPraticado) {
        this(produto, quantidade, precoPraticado);
        this.id = id;
    }

    public ItemPedido(Produto produto, int quantidade) {
        setProduto(produto);
        setQuantidade(quantidade);
        setPrecoPraticadoInterno(produto != null ? BigDecimal.valueOf(produto.getPreco()) : null);
    }

    private void setPrecoPraticadoInterno(BigDecimal precoPraticado) {
        if (precoPraticado == null || precoPraticado.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidacaoNegocioException(
                    "precoPraticado",
                    "o preço praticado deve ser maior que zero",
                    "informe um preço unitário positivo para o item."
            );
        }
        this.precoPraticado = precoPraticado;
    }

    public BigDecimal calcularSubtotal() {
        return this.precoPraticado.multiply(BigDecimal.valueOf(this.quantidade));
    }

    public Long getId() {
        return id;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        if (produto == null) {
            throw new ValidacaoNegocioException(
                    "produto",
                    "o produto do item é obrigatório",
                    "selecione um produto válido antes de criar o item."
            );
        }
        this.produto = produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        if (quantidade <= 0) {
            throw new ValidacaoNegocioException(
                    "quantidade",
                    "a quantidade do item deve ser maior que zero",
                    "informe uma quantidade a partir de 1 unidade."
            );
        }
        this.quantidade = quantidade;
    }

    public BigDecimal getPrecoPraticado() {
        return precoPraticado;
    }
}