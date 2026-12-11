package com.senai.ecommerce.repository;

import com.senai.ecommerce.model.Cliente;
import java.sql.Connection;
import java.util.Optional;

public interface ClienteRepository extends Repositorio<Cliente, Long> {
    Optional<Cliente> buscarPorDocumento(String documento, Connection conn);
}