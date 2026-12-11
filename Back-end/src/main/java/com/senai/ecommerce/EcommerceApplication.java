package com.senai.ecommerce;

import com.senai.ecommerce.controller.CheckoutController;
import com.senai.ecommerce.exception.ECommerceException;
import com.senai.ecommerce.exception.EstoqueInsuficienteException;
import com.senai.ecommerce.exception.PagamentoRecusadoException;
import com.senai.ecommerce.exception.ValidacaoNegocioException;
import java.math.BigDecimal;
import java.time.LocalDate;

import com.senai.ecommerce.model.DebitoEmConta;
import com.senai.ecommerce.model.Pix;
import com.senai.ecommerce.model.Produto;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class EcommerceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceApplication.class, args);
    }

    @Bean
    public CommandLineRunner executarComprovacaoFluxos(CheckoutController controller) {
        return args -> {
            Produto notebook = new Produto("NB-01", "Notebook Pro", "16GB RAM", 3500.00, 3, true);

            // 1. Erro de cadastro (e-mail inválido)
            controller.executarFluxoCompleto(
                    "Lucas Silva",
                    "12345678901",
                    "lucas-sem-arroba.com",
                    notebook,
                    1,
                    new Pix(Pix.TipoChave.EMAIL, "lucas@exemplo.com")
            );

            // 2. Erro de estoque insuficiente
            controller.executarFluxoCompleto(
                    "Lucas Silva",
                    "12345678901",
                    "lucas@exemplo.com",
                    notebook,
                    5,
                    new Pix(Pix.TipoChave.EMAIL, "lucas@exemplo.com")
            );

            // 3. Erro de pagamento recusado por saldo insuficiente
            controller.executarFluxoCompleto(
                    "Lucas Silva",
                    "12345678901",
                    "lucas@exemplo.com",
                    notebook,
                    1,
                    new DebitoEmConta("Banco Central", "0001-1", new BigDecimal("500.00"))
            );

            // 4. Fluxo válido completo
            controller.executarFluxoCompleto(
                    "Lucas Silva",
                    "12345678901",
                    "lucas@exemplo.com",
                    notebook,
                    1,
                    new DebitoEmConta("Banco Central", "0001-1", new BigDecimal("5000.00"))
            );
        };
    }
}