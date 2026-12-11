package com.senai.ecommerce.exception;

public class RecursoNaoEncontradoException extends ECommerceException {

    public RecursoNaoEncontradoException(String recurso, Long id) {
        super(recurso + " com ID " + id + " não foi encontrado(a).");
    }

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
