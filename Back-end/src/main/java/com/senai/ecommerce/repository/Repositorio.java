package com.senai.ecommerce.repository;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface Repositorio<T, ID> {
    T inserir(T entidade, Connection conn);
    Optional<T> buscarPorId(ID id, Connection conn);
    List<T> listarTodos(Connection conn);
    void atualizar(T entidade, Connection conn);
    void excluirPorId(ID id, Connection conn);
}