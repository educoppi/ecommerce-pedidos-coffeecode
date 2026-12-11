package com.senai.ecommerce.service;

import com.senai.ecommerce.exception.ECommerceException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.sql.DataSource;
import org.springframework.stereotype.Component;

/**
 * Abre uma conexão, executa a operação do repositório e garante o fechamento da conexão.
 */
@Component
public class ConexaoBanco {
    private final DataSource dataSource;

    public ConexaoBanco(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public <T> T executar(Function<Connection, T> operacao) {
        try (Connection conn = dataSource.getConnection()) {
            return operacao.apply(conn);
        } catch (SQLException e) {
            throw new ECommerceException(
                    "Não foi possível acessar o banco de dados. O que fazer: verifique se o MySQL está em execução.",
                    e
            );
        }
    }

    public void executarSemRetorno(Consumer<Connection> operacao) {
        executar(conn -> {
            operacao.accept(conn);
            return null;
        });
    }
}
