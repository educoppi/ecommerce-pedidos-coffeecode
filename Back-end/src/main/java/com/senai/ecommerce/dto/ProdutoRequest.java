package com.senai.ecommerce.dto;

public record ProdutoRequest(
        String codigo,
        String nome,
        String descricao,
        double preco,
        int quantidadeEmEstoque,
        Boolean ativo
) {
    /** Produto novo fica ativo quando o campo não é enviado. */
    public boolean ativoOuPadrao() {
        return ativo == null || ativo;
    }
}
