package com.senai.ecommerce.service;

import com.senai.ecommerce.exception.ECommerceException;
import com.senai.ecommerce.exception.ValidacaoNegocioException;
import com.senai.ecommerce.model.ItemPedido;
import com.senai.ecommerce.model.Pedido;
import com.senai.ecommerce.model.interfaces.ProcessadorPagamento;
import com.senai.ecommerce.repository.ItemPedidoDao;
import com.senai.ecommerce.repository.PedidoRepository;
import com.senai.ecommerce.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.stereotype.Service;

@Service
public class FinalizarPedidoService {
    private final DataSource dataSource;
    private final ProdutoRepository produtoRepository;
    private final PedidoRepository pedidoRepository;
    private final ItemPedidoDao itemPedidoDao;

    public FinalizarPedidoService(
            DataSource dataSource,
            ProdutoRepository produtoRepository,
            PedidoRepository pedidoRepository,
            ItemPedidoDao itemPedidoDao
    ) {
        this.dataSource = dataSource;
        this.produtoRepository = produtoRepository;
        this.pedidoRepository = pedidoRepository;
        this.itemPedidoDao = itemPedidoDao;
    }

    public Pedido finalizarPedido(Pedido pedido, ProcessadorPagamento pagamento) {
        if (pedido == null) {
            throw new ValidacaoNegocioException(
                    "pedido",
                    "o pedido não pode ser nulo",
                    "informe um pedido válido antes de finalizar."
            );
        }
        if (pedido.getItens().isEmpty()) {
            throw new ValidacaoNegocioException(
                    "pedido.itens",
                    "não é possível finalizar um pedido sem itens",
                    "adicione pelo menos um item ao pedido antes de finalizar."
            );
        }
        if (pagamento == null) {
            throw new ValidacaoNegocioException(
                    "pagamento",
                    "a forma de pagamento é obrigatória para finalizar o pedido",
                    "selecione PIX, Boleto, Cartão de Crédito ou Débito em Conta."
            );
        }

        Connection conn = null;
        try {
            conn = dataSource.getConnection();
            conn.setAutoCommit(false);

            BigDecimal total = pedido.calcularValorTotal();

            // Processa o pagamento e atualiza a situação em memória ("PAGO") antes de persistir
            pedido.pagar(pagamento);

            Pedido pedidoPersistido = (pedido.getId() == null)
                    ? pedidoRepository.inserir(pedido, conn)
                    : pedido;

            List<ItemPedido> itensPersistidos = new ArrayList<>();
            for (ItemPedido item : pedido.getItens()) {
                produtoRepository.baixarEstoque(item.getProduto().getId(), item.getQuantidade(), conn);
                ItemPedido itemSalvo = (item.getId() == null)
                        ? itemPedidoDao.inserirParaPedido(pedidoPersistido.getId(), item, conn)
                        : item;
                itensPersistidos.add(itemSalvo);
            }

            pedidoRepository.atualizarTotalESituacao(
                    pedidoPersistido.getId(),
                    total,
                    pedido.getSituacao(),
                    conn
            );

            conn.commit();
            return pedidoPersistido;
        } catch (ECommerceException e) {
            rollbackSeguro(conn, e);
            throw e;
        } catch (SQLException e) {
            rollbackSeguro(conn, e);
            throw new ECommerceException(
                    "Falha durante a transação no MySQL; todas as alterações foram revertidas. O que fazer: verifique a conexão e tente novamente.",
                    e
            );
        } finally {
            fecharSeguro(conn);
        }
    }

    private void rollbackSeguro(Connection conn, Exception causa) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException rbEx) {
                causa.addSuppressed(rbEx);
            }
        }
    }

    private void fecharSeguro(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.getAutoCommit()) {
                    conn.setAutoCommit(true);
                }
                conn.close();
            } catch (SQLException ignored) {
                // Evita mascarar a exceção principal caso o fechamento falhe
            }
        }
    }
}