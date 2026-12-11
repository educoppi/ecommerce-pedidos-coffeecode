package com.senai.ecommerce.repository;

import com.senai.ecommerce.model.ItemPedido;
import java.sql.Connection;
import java.util.List;

public interface ItemPedidoRepository extends Repositorio<ItemPedido, Long> {
    ItemPedido inserirParaPedido(Long pedidoId, ItemPedido item, Connection conn);
    List<ItemPedido> listarPorPedidoId(Long pedidoId, Connection conn);
}