package com.senai.ecommerce.model.interfaces;

import java.math.BigDecimal;

public interface ProcessadorPagamento {
    boolean processar(BigDecimal valor);
    String getComprovante();
    String getDescricao();
}