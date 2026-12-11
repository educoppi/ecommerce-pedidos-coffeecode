package com.senai.ecommerce.exception;

public class ValidacaoNegocioException extends ECommerceException {
    private final String campo;

    public ValidacaoNegocioException(String campo, String problema, String acaoSugerida) {
        super(String.format(
                "Valor inválido no campo '%s': %s. O que fazer: %s",
                campo,
                problema,
                acaoSugerida
        ));
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}