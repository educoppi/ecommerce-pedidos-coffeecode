package com.senai.ecommerce.controller;

import com.senai.ecommerce.dto.ErroResponse;
import com.senai.ecommerce.exception.ECommerceException;
import com.senai.ecommerce.exception.EstoqueInsuficienteException;
import com.senai.ecommerce.exception.PagamentoRecusadoException;
import com.senai.ecommerce.exception.RecursoNaoEncontradoException;
import com.senai.ecommerce.exception.ValidacaoNegocioException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Converte as exceções do domínio em respostas HTTP com mensagem clara para o front-end.
 */
@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> naoEncontrado(RecursoNaoEncontradoException ex) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler({ValidacaoNegocioException.class, IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<ErroResponse> requisicaoInvalida(RuntimeException ex) {
        return responder(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(EstoqueInsuficienteException.class)
    public ResponseEntity<ErroResponse> estoqueInsuficiente(EstoqueInsuficienteException ex) {
        return responder(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(PagamentoRecusadoException.class)
    public ResponseEntity<ErroResponse> pagamentoRecusado(PagamentoRecusadoException ex) {
        return responder(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage());
    }

    @ExceptionHandler(ECommerceException.class)
    public ResponseEntity<ErroResponse> erroInterno(ECommerceException ex) {
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    private ResponseEntity<ErroResponse> responder(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status)
                .body(ErroResponse.de(status.value(), status.getReasonPhrase(), mensagem));
    }
}
