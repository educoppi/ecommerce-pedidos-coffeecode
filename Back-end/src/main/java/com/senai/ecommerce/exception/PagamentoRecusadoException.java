package com.senai.ecommerce.exception;

import java.math.BigDecimal;

public class PagamentoRecusadoException extends ECommerceException {
    private final String meioPagamento;
    private final BigDecimal valorTentado;
    private final String motivoRecusa;

    public PagamentoRecusadoException(
            String meioPagamento,
            BigDecimal valorTentado,
            String motivoRecusa,
            String acaoSugerida
    ) {
        super(String.format(
                "Pagamento via %s no valor de %s foi recusado (%s). O que fazer: %s",
                meioPagamento,
                valorTentado,
                motivoRecusa,
                acaoSugerida
        ));
        this.meioPagamento = meioPagamento;
        this.valorTentado = valorTentado;
        this.motivoRecusa = motivoRecusa;
    }

    public String getMeioPagamento() {
        return meioPagamento;
    }

    public BigDecimal getValorTentado() {
        return valorTentado;
    }

    public String getMotivoRecusa() {
        return motivoRecusa;
    }
}