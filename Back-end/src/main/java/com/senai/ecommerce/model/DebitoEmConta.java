package com.senai.ecommerce.model;

import com.senai.ecommerce.model.interfaces.ProcessadorPagamento;
import com.senai.ecommerce.exception.PagamentoRecusadoException;
import java.math.BigDecimal;
import java.util.UUID;

public class DebitoEmConta implements ProcessadorPagamento {
    private final String banco;
    private final String conta;
    private BigDecimal saldoDisponivel;
    private String comprovante;

    public DebitoEmConta(String banco, String conta, BigDecimal saldoDisponivel) {
        this.banco = banco;
        this.conta = conta;
        this.saldoDisponivel = saldoDisponivel;
    }

    @Override
    public boolean processar(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new PagamentoRecusadoException(
                    getDescricao(),
                    valor,
                    "valor inválido para débito",
                    "informe um valor maior que zero para o pagamento."
            );
        }
        if (this.saldoDisponivel.compareTo(valor) < 0) {
            throw new PagamentoRecusadoException(
                    getDescricao(),
                    valor,
                    "saldo insuficiente (" + this.saldoDisponivel + " disponível)",
                    "adicione saldo à conta ou utilize outra forma de pagamento."
            );
        }
        this.saldoDisponivel = this.saldoDisponivel.subtract(valor);
        this.comprovante = "DEB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return true;
    }

    @Override
    public String getComprovante() {
        return comprovante;
    }

    @Override
    public String getDescricao() {
        return "Débito em Conta [" + banco + " - " + conta + "]";
    }
}