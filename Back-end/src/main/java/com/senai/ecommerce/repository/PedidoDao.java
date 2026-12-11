package com.senai.ecommerce.repository;

import com.senai.ecommerce.exception.ECommerceException;
import com.senai.ecommerce.exception.ValidacaoNegocioException;
import com.senai.ecommerce.model.Cliente;
import com.senai.ecommerce.model.Pedido;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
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
public class PedidoDao implements PedidoRepository {
    private final DataSource dataSource;
    private final ClienteDao clienteDao;

    public PedidoDao(DataSource dataSource, ClienteDao clienteDao) {
        this.dataSource = dataSource;
        this.clienteDao = clienteDao;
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
                    "pedido.id",
                    "não é possível " + operacao + " um pedido sem ID válido",
                    "persista ou consulte o pedido antes de " + operacao + "."
            );
        }
    }

    @Override
    public Pedido inserir(Pedido pedido, Connection conn) {
        if (pedido == null) {
            throw new ValidacaoNegocioException(
                    "pedido",
                    "o pedido não pode ser nulo",
                    "informe um pedido válido antes de inserir."
            );
        }
        if (pedido.getCliente() == null || pedido.getCliente().getId() == null) {
            throw new ValidacaoNegocioException(
                    "pedido.cliente",
                    "o cliente precisa estar cadastrado com ID antes de criar o pedido",
                    "insira ou recupere o cliente antes de salvar o pedido."
            );
        }

        String sql = "INSERT INTO pedidos (numero, cliente_id, data_pedido, situacao, valor_total) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pedido.getNumero());
            ps.setLong(2, pedido.getCliente().getId());
            ps.setDate(3, Date.valueOf(pedido.getData()));
            ps.setString(4, pedido.getSituacao());
            ps.setBigDecimal(5, pedido.calcularValorTotal());

            if (ps.executeUpdate() == 0) {
                throw new ECommerceException("Nenhuma linha inserida ao criar o pedido.");
            }
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return new Pedido(
                            rs.getLong(1),
                            pedido.getNumero(),
                            pedido.getCliente(),
                            pedido.getData(),
                            pedido.getSituacao()
                    );
                }
            }
            return pedido;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new ValidacaoNegocioException(
                        "pedido.numero",
                        "já existe um pedido com o número '" + pedido.getNumero() + "'",
                        "informe outro número para o pedido."
                );
            }
            if (e.getErrorCode() == 1452) {
                throw new ValidacaoNegocioException(
                        "pedido.cliente_id",
                        "o cliente associado ao pedido não existe na base de dados",
                        "cadastre ou selecione um cliente válido."
                );
            }
            throw new ECommerceException("Erro ao inserir pedido no MySQL.", e);
        }
    }

    @Override
    public Optional<Pedido> buscarPorId(Long id, Connection conn) {
        validarId(id, "buscar");
        String sql = "SELECT id, numero, cliente_id, data_pedido, situacao FROM pedidos WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cliente cliente = clienteDao.buscarPorId(rs.getLong("cliente_id"), conn)
                            .orElseThrow(() -> new ECommerceException("Cliente do pedido não encontrado."));
                    return Optional.of(new Pedido(
                            rs.getLong("id"),
                            rs.getString("numero"),
                            cliente,
                            rs.getDate("data_pedido").toLocalDate(),
                            rs.getString("situacao")
                    ));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao buscar pedido por ID.", e);
        }
    }

    @Override
    public List<Pedido> listarTodos(Connection conn) {
        String sql = "SELECT id, numero, cliente_id, data_pedido, situacao FROM pedidos";
        List<Pedido> pedidos = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = clienteDao.buscarPorId(rs.getLong("cliente_id"), conn)
                        .orElseThrow(() -> new ECommerceException("Cliente associado ao pedido não encontrado."));
                pedidos.add(new Pedido(
                        rs.getLong("id"),
                        rs.getString("numero"),
                        cliente,
                        rs.getDate("data_pedido").toLocalDate(),
                        rs.getString("situacao")
                ));
            }
            return pedidos;
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao listar pedidos.", e);
        }
    }

    @Override
    public List<Pedido> listarPorClienteId(Long clienteId, Connection conn) {
        if (clienteId == null || clienteId <= 0) {
            throw new ValidacaoNegocioException(
                    "clienteId",
                    "o ID do cliente para consulta é inválido",
                    "informe um ID de cliente válido."
            );
        }
        String sql = "SELECT id, numero, cliente_id, data_pedido, situacao FROM pedidos WHERE cliente_id = ?";
        List<Pedido> pedidos = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                Cliente cliente = clienteDao.buscarPorId(clienteId, conn)
                        .orElseThrow(() -> new ECommerceException("Cliente não encontrado para os pedidos consultados."));
                while (rs.next()) {
                    pedidos.add(new Pedido(
                            rs.getLong("id"),
                            rs.getString("numero"),
                            cliente,
                            rs.getDate("data_pedido").toLocalDate(),
                            rs.getString("situacao")
                    ));
                }
                return pedidos;
            }
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao listar pedidos do cliente.", e);
        }
    }

    @Override
    public void atualizar(Pedido pedido, Connection conn) {
        if (pedido == null) {
            throw new ValidacaoNegocioException(
                    "pedido",
                    "o pedido não pode ser nulo",
                    "informe um pedido válido antes de atualizar."
            );
        }
        validarId(pedido.getId(), "atualizar");
        atualizarTotalESituacao(pedido.getId(), pedido.calcularValorTotal(), pedido.getSituacao(), conn);
    }

    @Override
    public void atualizarTotalESituacao(Long pedidoId, BigDecimal valorTotal, String situacao, Connection conn) {
        validarId(pedidoId, "atualizar total e situação de");
        String sql = "UPDATE pedidos SET valor_total = ?, situacao = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, valorTotal);
            ps.setString(2, situacao);
            ps.setLong(3, pedidoId);

            if (ps.executeUpdate() == 0) {
                throw new ValidacaoNegocioException(
                        "pedido.id",
                        "nenhum pedido encontrado com ID " + pedidoId + " para atualizar",
                        "verifique o ID do pedido antes de atualizar."
                );
            }
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao atualizar total e situação do pedido.", e);
        }
    }

    @Override
    public void excluirPorId(Long id, Connection conn) {
        validarId(id, "excluir");
        String sql = "DELETE FROM pedidos WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);

            if (ps.executeUpdate() == 0) {
                throw new ValidacaoNegocioException(
                        "pedido.id",
                        "nenhum pedido encontrado com ID " + id + " para excluir",
                        "confirme o ID do pedido antes de excluir."
                );
            }
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao excluir pedido.", e);
        }
    }
}