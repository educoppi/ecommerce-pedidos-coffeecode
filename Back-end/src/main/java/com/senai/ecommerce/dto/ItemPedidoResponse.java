package com.senai.ecommerce.dto;

import com.senai.ecommerce.model.ItemPedido;
import java.math.BigDecimal;

public record ItemPedidoResponse(
        Long id,
        Long produtoId,
        String produtoCodigo,
        String produtoNome,
        int quantidade,
        BigDecimal precoPraticado,
        BigDecimal subtotal
) {
    public static ItemPedidoResponse de(ItemPedido item) {
        return new ItemPedidoResponse(
                item.getId(),
                item.getProduto().getId(),
                item.getProduto().getCodigo(),
                item.getProduto().getNome(),
                item.getQuantidade(),
                item.getPrecoPraticado(),
                item.calcularSubtotal()
        );
    }
}
