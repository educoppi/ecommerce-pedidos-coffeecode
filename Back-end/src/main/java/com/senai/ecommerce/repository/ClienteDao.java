package com.senai.ecommerce.repository;


import com.senai.ecommerce.exception.ECommerceException;
import com.senai.ecommerce.exception.ValidacaoNegocioException;
import com.senai.ecommerce.model.Cliente;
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
public class ClienteDao implements ClienteRepository {
    private final DataSource dataSource;

    public ClienteDao(DataSource dataSource) {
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
                    "cliente.id",
                    "não é possível " + operacao + " um cliente sem ID válido",
                    "insira ou consulte o cliente antes de " + operacao + "."
            );
        }
    }

    @Override
    public Cliente inserir(Cliente c, Connection conn) {
        String sql = "INSERT INTO clientes (nome, documento, email, telefone, endereco) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNome());
            ps.setString(2, c.getDocumento());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getTelefone());
            ps.setString(5, c.getEndereco());

            if (ps.executeUpdate() == 0) {
                throw new ECommerceException("Nenhuma linha inserida ao cadastrar o cliente.");
            }
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    c.setId(rs.getLong(1));
                }
            }
            return c;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new ValidacaoNegocioException(
                        "cliente.documento",
                        "já existe um cliente registado com o documento '" + c.getDocumento() + "'",
                        "utilize outro documento ou recupere o cliente existente."
                );
            }
            throw new ECommerceException("Erro ao inserir cliente no MySQL.", e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id, Connection conn) {
        String sql = "SELECT id, nome, documento, email, telefone, endereco FROM clientes WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cliente c = new Cliente(
                            rs.getString("nome"),
                            rs.getString("documento"),
                            rs.getString("email"),
                            rs.getString("telefone"),
                            rs.getString("endereco")
                    );
                    c.setId(rs.getLong("id"));
                    return Optional.of(c);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao buscar cliente por ID.", e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorDocumento(String documento, Connection conn) {
        String sql = "SELECT id, nome, documento, email, telefone, endereco FROM clientes WHERE documento = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, documento);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cliente c = new Cliente(
                            rs.getString("nome"),
                            rs.getString("documento"),
                            rs.getString("email"),
                            rs.getString("telefone"),
                            rs.getString("endereco")
                    );
                    c.setId(rs.getLong("id"));
                    return Optional.of(c);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao buscar cliente por documento.", e);
        }
    }

    @Override
    public List<Cliente> listarTodos(Connection conn) {
        String sql = "SELECT id, nome, documento, email, telefone, endereco FROM clientes";
        List<Cliente> clientes = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente c = new Cliente(
                        rs.getString("nome"),
                        rs.getString("documento"),
                        rs.getString("email"),
                        rs.getString("telefone"),
                        rs.getString("endereco")
                );
                c.setId(rs.getLong("id"));
                clientes.add(c);
            }
            return clientes;
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao listar clientes.", e);
        }
    }

    @Override
    public void atualizar(Cliente c, Connection conn) {
        validarId(c.getId(), "atualizar");
        String sql = "UPDATE clientes SET nome = ?, documento = ?, email = ?, telefone = ?, endereco = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNome());
            ps.setString(2, c.getDocumento());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getTelefone());
            ps.setString(5, c.getEndereco());
            ps.setLong(6, c.getId());

            if (ps.executeUpdate() == 0) {
                throw new ValidacaoNegocioException(
                        "cliente.id",
                        "nenhum cliente encontrado com ID " + c.getId() + " para atualizar",
                        "verifique o ID do cliente antes de atualizar."
                );
            }
        } catch (SQLException e) {
            throw new ECommerceException("Erro ao atualizar cliente.", e);
        }
    }

    @Override
    public void excluirPorId(Long id, Connection conn) {
        validarId(id, "excluir");
        String sql = "DELETE FROM clientes WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);

            if (ps.executeUpdate() == 0) {
                throw new ValidacaoNegocioException(
                        "cliente.id",
                        "nenhum cliente encontrado com ID " + id + " para excluir",
                        "confirme o ID do cliente antes de excluir."
                );
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new ValidacaoNegocioException(
                        "cliente",
                        "este cliente possui pedidos registados e não pode ser excluído (política RESTRICT)",
                        "mantenha o cliente para preservar o histórico de pedidos."
                );
            }
            throw new ECommerceException("Erro ao excluir cliente.", e);
        }
    }
}