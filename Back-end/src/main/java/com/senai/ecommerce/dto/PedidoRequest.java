package com.senai.ecommerce.dto;

import java.util.List;

public record PedidoRequest(
        Long clienteId,
        List<ItemPedidoRequest> itens,
        PagamentoRequest pagamento
) {
}
