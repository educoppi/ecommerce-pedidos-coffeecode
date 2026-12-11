package com.senai.ecommerce.dto;

public record ClienteRequest(
        String nome,
        String documento,
        String email,
        String telefone,
        String endereco
) {
}
