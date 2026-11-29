package org.example.api.planocontas.dto;

import org.example.domain.planocontas.ContaContabil;
import org.example.domain.planocontas.GrupoConta;
import org.example.domain.planocontas.NaturezaConta;
import org.example.domain.planocontas.TipoConta;

import java.math.BigDecimal;

public record ContaContabilResponse(
        Long id,
        Long empresaId,
        String codigo,
        String nome,
        GrupoConta grupo,
        String subgrupo,
        TipoConta tipo,
        NaturezaConta natureza,
        BigDecimal saldoInicial
) {
    public static ContaContabilResponse fromEntity(ContaContabil conta) {
        return new ContaContabilResponse(
                conta.getId(),
                conta.getEmpresaId(),
                conta.getCodigo(),
                conta.getNome(),
                conta.getGrupo(),
                conta.getSubgrupo(),
                conta.getTipo(),
                conta.getNatureza(),
                conta.getSaldoInicial()
        );
    }
}