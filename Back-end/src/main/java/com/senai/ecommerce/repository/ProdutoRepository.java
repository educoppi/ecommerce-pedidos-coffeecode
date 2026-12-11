package com.senai.ecommerce.repository;

import com.senai.ecommerce.model.Produto;
import java.sql.Connection;
import java.util.List;

public interface ProdutoRepository extends Repositorio<Produto, Long> {
    List<Produto> listarAtivos(Connection conn);
    void baixarEstoque(Long produtoId, int quantidade, Connection conn);
    void softDelete(Long produtoId, Connection conn);
}