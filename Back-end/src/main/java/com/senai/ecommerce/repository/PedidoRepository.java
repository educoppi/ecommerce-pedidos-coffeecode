package com.senai.ecommerce.repository;

import com.senai.ecommerce.model.Pedido;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;

public interface PedidoRepository extends Repositorio<Pedido, Long> {
    List<Pedido> listarPorClienteId(Long clienteId, Connection conn);
    void atualizarTotalESituacao(Long pedidoId, BigDecimal valorTotal, String situacao, Connection conn);
}