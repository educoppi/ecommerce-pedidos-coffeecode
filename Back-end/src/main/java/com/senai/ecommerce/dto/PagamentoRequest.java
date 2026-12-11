package com.senai.ecommerce.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Dados da forma de pagamento. Preencha apenas os campos do tipo escolhido:
 * PIX: tipoChavePix, chavePix
 * BOLETO: codigoDeBarras, dataDeVencimento
 * CARTAO_CREDITO: numeroCartao, bandeira, parcelas
 * DEBITO_EM_CONTA: banco, conta, saldoDisponivel
 */
public record PagamentoRequest(
        TipoPagamento tipo,
        String tipoChavePix,
        String chavePix,
        String codigoDeBarras,
        LocalDate dataDeVencimento,
        String numeroCartao,
        String bandeira,
        Integer parcelas,
        String banco,
        String conta,
        BigDecimal saldoDisponivel
) {
    public enum TipoPagamento {
        PIX, BOLETO, CARTAO_CREDITO, DEBITO_EM_CONTA
    }
}
