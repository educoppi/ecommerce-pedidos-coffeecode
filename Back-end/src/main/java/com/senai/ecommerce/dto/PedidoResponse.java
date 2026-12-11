package com.senai.ecommerce.dto;

import com.senai.ecommerce.model.ItemPedido;
import com.senai.ecommerce.model.Pedido;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PedidoResponse(
        Long id,
        String numero,
        Long clienteId,
        String clienteNome,
        LocalDate data,
        String situacao,
        BigDecimal valorTotal,
        List<ItemPedidoResponse> itens,
        String formaPagamento,
        String comprovante
) {
    public static PedidoResponse de(Pedido pedido, List<ItemPedido> itens) {
        List<ItemPedidoResponse> itensResposta = itens.stream().map(ItemPedidoResponse::de).toList();
        BigDecimal total = itensResposta.stream()
                .map(ItemPedidoResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PedidoResponse(
                pedido.getId(),
                pedido.getNumero(),
                pedido.getCliente().getId(),
                pedido.getCliente().getNome(),
                pedido.getData(),
                pedido.getSituacao(),
                total,
                itensResposta,
                null,
                null
        );
    }

    /** Os dados do pagamento não são gravados no banco; só aparecem na resposta da criação. */
    public PedidoResponse comPagamento(String formaPagamento, String comprovante) {
        return new PedidoResponse(id, numero, clienteId, clienteNome, data, situacao,
                valorTotal, itens, formaPagamento, comprovante);
    }
}
