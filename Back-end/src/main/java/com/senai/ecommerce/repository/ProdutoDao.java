package com.senai.ecommerce.repository;


import com.senai.ecommerce.exception.ECommerceException;
import com.senai.ecommerce.exception.EstoqueInsuficienteException;
import com.senai.ecommerce.exception.ValidacaoNegocioException;
import com.senai.ecommerce.model.Produto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

@Repository
public class ProdutoDao implements ProdutoRepository {
    private final DataSource dataSource;

    public ProdutoDao(DataSource dataSource) {
        this.dataSource = dataSource;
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
                    "produto.id",
                    "não é possível " + operacao + " um produto sem ID válido",
                    "insira ou consulte o produto antes de " + operacao + "."
            );
        }
    }

    @Override
    public Produto inserir(Produto p, Connection conn) {
        String sql = "INSERT INTO produtos (codigo, nome, descricao, preco, quantidade_em_estoque, ativo) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNome());
            ps.setString(3, p.getDescricao());
            ps.setDouble(4, p.getPreco());
            ps.setInt(5, p.getQuantidadeEmEstoque());
            ps.setBoolean(6, p.isAtivo());

            if (ps.executeUpdate() == 0) {
                throw new ECommerceException("Nenhuma linha inserida ao cadastrar o produto.");
            }
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getLong(1));
                }
            }
            return p;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new ValidacaoNegocioException(
                        "produto.codigo",
                        "já existe um produto cadastrado com o código '" + p.getCodigo() + "'",
                        "informe outro código ou utilize o produto já registado."
                );
            }
            throw new ECommerceException("Erro ao inserir produto no MySQL.", e);
        }
    }

    @Override
    public Optional<Produto> buscarPorId(Long id, Connection conn) {
        String sql = "SELECT id, codigo, nome, descricao, preco, quantidade_em_estoque, ativo FROM produtos WHERE id = ? AND ativo = TRUE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Produto p = new Produto(
                            rs.getString("codigo"),
                            rs.getString("nome"),
                            rs.getString("descricao"),
                            rs.getDouble("preco"),
                            rs.getInt("quantidade_em_estoque"),
                            rs.getBoolean("ativo")
                    );
                    p.setId(rs.getLong("id"));
                    return Optional.of(p);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao buscar produto por ID.", e);
        }
    }

    /**
     * Busca o produto mesmo que esteja inativo (soft delete), para exibir o histórico de pedidos.
     */
    public Optional<Produto> buscarPorIdIncluindoInativos(Long id, Connection conn) {
        String sql = "SELECT id, codigo, nome, descricao, preco, quantidade_em_estoque, ativo FROM produtos WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Produto p = new Produto(
                            rs.getString("codigo"),
                            rs.getString("nome"),
                            rs.getString("descricao"),
                            rs.getDouble("preco"),
                            rs.getInt("quantidade_em_estoque"),
                            rs.getBoolean("ativo")
                    );
                    p.setId(rs.getLong("id"));
                    return Optional.of(p);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao buscar produto por ID.", e);
        }
    }

    @Override
    public List<Produto> listarTodos(Connection conn) {
        return listarAtivos(conn);
    }

    @Override
    public List<Produto> listarAtivos(Connection conn) {
        String sql = "SELECT id, codigo, nome, descricao, preco, quantidade_em_estoque, ativo FROM produtos WHERE ativo = TRUE";
        List<Produto> produtos = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Produto p = new Produto(
                        rs.getString("codigo"),
                        rs.getString("nome"),
                        rs.getString("descricao"),
                        rs.getDouble("preco"),
                        rs.getInt("quantidade_em_estoque"),
                        rs.getBoolean("ativo")
                );
                p.setId(rs.getLong("id"));
                produtos.add(p);
            }
            return produtos;
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao listar produtos ativos.", e);
        }
    }

    @Override
    public void atualizar(Produto p, Connection conn) {
        validarId(p.getId(), "atualizar");
        String sql = "UPDATE produtos SET nome = ?, descricao = ?, preco = ?, quantidade_em_estoque = ?, ativo = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNome());
            ps.setString(2, p.getDescricao());
            ps.setDouble(3, p.getPreco());
            ps.setInt(4, p.getQuantidadeEmEstoque());
            ps.setBoolean(5, p.isAtivo());
            ps.setLong(6, p.getId());

            if (ps.executeUpdate() == 0) {
                throw new ValidacaoNegocioException(
                        "produto.id",
                        "nenhum produto encontrado com ID " + p.getId() + " para atualizar",
                        "verifique se o produto existe na base de dados."
                );
            }
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao atualizar produto.", e);
        }
    }

    @Override
    public void baixarEstoque(Long produtoId, int quantidade, Connection conn) {
        validarId(produtoId, "baixar estoque de");
        if (quantidade <= 0) {
            throw new ValidacaoNegocioException(
                    "quantidade",
                    "a quantidade para baixa de estoque deve ser maior que zero",
                    "informe uma quantidade positiva."
            );
        }

        String sql = "UPDATE produtos SET quantidade_em_estoque = quantidade_em_estoque - ? WHERE id = ? AND ativo = TRUE AND quantidade_em_estoque >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantidade);
            ps.setLong(2, produtoId);
            ps.setInt(3, quantidade);

            if (ps.executeUpdate() == 0) {
                Produto atual = buscarPorId(produtoId, conn).orElse(null);
                int disponivel = atual != null ? atual.getQuantidadeEmEstoque() : 0;
                String codigo = atual != null ? atual.getCodigo() : String.valueOf(produtoId);
                throw new EstoqueInsuficienteException(
                        codigo,
                        quantidade,
                        disponivel,
                        "reduza a quantidade do item ou reponha o estoque do produto."
                );
            }
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao baixar estoque do produto.", e);
        }
    }

    @Override
    public void softDelete(Long produtoId, Connection conn) {
        validarId(produtoId, "inativar");
        String sql = "UPDATE produtos SET ativo = FALSE, excluido_em = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.from(Instant.now()));
            ps.setLong(2, produtoId);

            if (ps.executeUpdate() == 0) {
                throw new ValidacaoNegocioException(
                        "produto.id",
                        "nenhum produto encontrado com ID " + produtoId + " para exclusão lógica",
                        "confirme o ID do produto antes de desativá-lo."
                );
            }
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao executar soft delete do produto.", e);
        }
    }

    @Override
    public void excluirPorId(Long id, Connection conn) {
        validarId(id, "excluir");
        String sql = "DELETE FROM produtos WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);

            if (ps.executeUpdate() == 0) {
                throw new ValidacaoNegocioException(
                        "produto.id",
                        "nenhum produto encontrado com ID " + id + " para excluir",
                        "verifique se o registo já foi removido."
                );
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new ValidacaoNegocioException(
                        "produto",
                        "este produto já possui itens de pedido associados e não pode ser excluído fisicamente",
                        "utilize softDelete(id, conn) para desativar o produto sem perder o histórico."
                );
            }
            throw new ECommerceException("Erro ao excluir produto.", e);
        }
    }
}