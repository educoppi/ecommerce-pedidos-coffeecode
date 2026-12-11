package com.senai.ecommerce.repository;

import com.senai.ecommerce.exception.ECommerceException;
import com.senai.ecommerce.exception.ValidacaoNegocioException;
import com.senai.ecommerce.model.ItemPedido;
import com.senai.ecommerce.model.Produto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

@Repository
public class ItemPedidoDao implements ItemPedidoRepository {
    private final DataSource dataSource;
    private final ProdutoDao produtoDao;

    public ItemPedidoDao(DataSource dataSource, ProdutoDao produtoDao) {
        this.dataSource = dataSource;
        this.produtoDao = produtoDao;
    }

    public Connection abrirConexao() {
        try {
            return dataSource.getConnection();
        } catch (SQLException e) {
            throw new ECommerceException(
                    "Não foi possível obter conexão com o MySQL. O que fazer: verifique as configurações spring.datasource.* no application.properties.",
                    e
            );
        }
    }

    private void validarId(Long id, String operacao) {
        if (id == null || id <= 0) {
            throw new ValidacaoNegocioException(
                    "itemPedido.id",
                    "não é possível " + operacao + " um item sem ID válido",
                    "insira ou consulte o item antes de " + operacao + "."
            );
        }
    }

    @Override
    public ItemPedido inserirParaPedido(Long pedidoId, ItemPedido item, Connection conn) {
        if (pedidoId == null || pedidoId <= 0) {
            throw new ValidacaoNegocioException(
                    "pedidoId",
                    "o ID do pedido é obrigatório para inserir um item",
                    "persista o pedido antes de adicionar itens."
            );
        }
        if (item == null || item.getProduto() == null || item.getProduto().getId() == null) {
            throw new ValidacaoNegocioException(
                    "item.produto",
                    "o produto do item precisa ter ID válido",
                    "cadastre ou recupere o produto antes de inserir o item."
            );
        }

        String sql = "INSERT INTO itens_pedido (pedido_id, produto_id, quantidade, preco_praticado) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, pedidoId);
            ps.setLong(2, item.getProduto().getId());
            ps.setInt(3, item.getQuantidade());
            ps.setBigDecimal(4, item.getPrecoPraticado());

            if (ps.executeUpdate() == 0) {
                throw new ECommerceException("Nenhuma linha inserida ao adicionar item ao pedido.");
            }
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return new ItemPedido(
                            rs.getLong(1),
                            item.getProduto(),
                            item.getQuantidade(),
                            item.getPrecoPraticado()
                    );
                }
            }
            return item;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1452) {
                throw new ValidacaoNegocioException(
                        "fk_item_pedido_produto",
                        "referência inválida de pedido ou produto ao inserir item",
                        "verifique se o pedido e o produto existem na base de dados."
                );
            }
            throw new ECommerceException("Erro ao inserir item do pedido.", e);
        }
    }

    @Override
    public ItemPedido inserir(ItemPedido item, Connection conn) {
        throw new ValidacaoNegocioException(
                "pedidoId",
                "utilize inserirParaPedido(pedidoId, item, conn) para associar o item a um pedido",
                "forneça o ID do pedido ao persistir o item."
        );
    }

    @Override
    public Optional<ItemPedido> buscarPorId(Long id, Connection conn) {
        validarId(id, "buscar");
        String sql = "SELECT id, produto_id, quantidade, preco_praticado FROM itens_pedido WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Produto produto = produtoDao.buscarPorIdIncluindoInativos(rs.getLong("produto_id"), conn)
                            .orElseThrow(() -> new ECommerceException("Produto do item não encontrado."));
                    return Optional.of(new ItemPedido(
                            rs.getLong("id"),
                            produto,
                            rs.getInt("quantidade"),
                            rs.getBigDecimal("preco_praticado")
                    ));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao buscar item do pedido por ID.", e);
        }
    }

    @Override
    public List<ItemPedido> listarTodos(Connection conn) {
        String sql = "SELECT id, produto_id, quantidade, preco_praticado FROM itens_pedido";
        List<ItemPedido> itens = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Produto produto = produtoDao.buscarPorIdIncluindoInativos(rs.getLong("produto_id"), conn)
                        .orElseThrow(() -> new ECommerceException("Produto do item não encontrado."));
                itens.add(new ItemPedido(
                        rs.getLong("id"),
                        produto,
                        rs.getInt("quantidade"),
                        rs.getBigDecimal("preco_praticado")
                ));
            }
            return itens;
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao listar itens de pedido.", e);
        }
    }

    @Override
    public List<ItemPedido> listarPorPedidoId(Long pedidoId, Connection conn) {
        validarId(pedidoId, "listar itens do pedido");
        String sql = "SELECT id, produto_id, quantidade, preco_praticado FROM itens_pedido WHERE pedido_id = ?";
        List<ItemPedido> itens = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, pedidoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Produto produto = produtoDao.buscarPorIdIncluindoInativos(rs.getLong("produto_id"), conn)
                            .orElseThrow(() -> new ECommerceException("Produto do item não encontrado."));
                    itens.add(new ItemPedido(
                            rs.getLong("id"),
                            produto,
                            rs.getInt("quantidade"),
                            rs.getBigDecimal("preco_praticado")
                    ));
                }
                return itens;
            }
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao listar itens do pedido.", e);
        }
    }

    @Override
    public void atualizar(ItemPedido item, Connection conn) {
        if (item == null) {
            throw new ValidacaoNegocioException(
                    "itemPedido",
                    "o item do pedido não pode ser nulo",
                    "informe um item válido antes de atualizar."
            );
        }
        validarId(item.getId(), "atualizar");
        String sql = "UPDATE itens_pedido SET quantidade = ?, preco_praticado = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getQuantidade());
            ps.setBigDecimal(2, item.getPrecoPraticado());
            ps.setLong(3, item.getId());

            if (ps.executeUpdate() == 0) {
                throw new ValidacaoNegocioException(
                        "itemPedido.id",
                        "nenhum item encontrado com ID " + item.getId() + " para atualizar",
                        "verifique o ID do item antes de atualizar."
                );
            }
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao atualizar item do pedido.", e);
        }
    }

    @Override
    public void excluirPorId(Long id, Connection conn) {
        validarId(id, "excluir");
        String sql = "DELETE FROM itens_pedido WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);

            if (ps.executeUpdate() == 0) {
                throw new ValidacaoNegocioException(
                        "itemPedido.id",
                        "nenhum item encontrado com ID " + id + " para excluir",
                        "confirme o ID do item antes de excluir."
                );
            }
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao excluir item do pedido.", e);
        }
    }
}