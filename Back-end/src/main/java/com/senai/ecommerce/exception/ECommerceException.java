package com.senai.ecommerce.exception;

public class ECommerceException extends RuntimeException {

    public ECommerceException(String mensagem) {
        super(mensagem);
    }

    public ECommerceException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}