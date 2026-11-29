package org.example.api.planocontas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.example.domain.planocontas.GrupoConta;
import org.example.domain.planocontas.NaturezaConta;
import org.example.domain.planocontas.TipoConta;

import java.math.BigDecimal;

public record ContaContabilRequest(
        @NotBlank(message = "O código da conta é obrigatório.")
        String codigo,

        @NotBlank(message = "O nome da conta é obrigatório.")
        String nome,

        @NotNull(message = "O grupo da conta é obrigatório.")
        GrupoConta grupo,

        String subgrupo,

        @NotNull(message = "O tipo da conta (SINTETICA ou ANALITICA) é obrigatório.")
        TipoConta tipo,

        @NotNull(message = "A natureza da conta (DEVEDORA ou CREDORA) é obrigatória.")
        NaturezaConta natureza,

        BigDecimal saldoInicial
) {
}