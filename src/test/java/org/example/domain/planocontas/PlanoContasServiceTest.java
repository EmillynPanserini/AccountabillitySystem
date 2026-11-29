package org.example.domain.planocontas;

import org.example.api.planocontas.dto.ContaContabilRequest;
import org.example.api.planocontas.dto.ContaContabilResponse;
import org.example.domain.exception.RecursoNaoEncontradoException;
import org.example.domain.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlanoContasServiceTest {

    @Mock
    private ContaContabilRepository repository;

    @InjectMocks
    private PlanoContasService service;

    @Test
    void deveImpedirCadastroDeCodigoDuplicadoNaMesmaEmpresa() {
        var request = new ContaContabilRequest(
                "1.1.01", "Caixa Geral", GrupoConta.ATIVO,
                "Disponibilidades", TipoConta.ANALITICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO
        );

        when(repository.existsByEmpresaIdAndCodigo(1L, "1.1.01")).thenReturn(true);

        var ex = assertThrows(RegraNegocioException.class, () -> service.criar(1L, request));
        assertTrue(ex.getMessage().contains("1.1.01"));
        verify(repository, never()).save(any());
    }

    @Test
    void deveImpedirExclusaoDeContaComLancamentosVinculados() {
        var conta = new ContaContabil(
                1L, "1.1.01", "Caixa Geral", GrupoConta.ATIVO,
                "Disponibilidades", TipoConta.ANALITICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO
        );

        when(repository.findByEmpresaIdAndCodigo(1L, "1.1.01")).thenReturn(Optional.of(conta));
        when(repository.possuiLancamentosVinculados(any())).thenReturn(true);

        var ex = assertThrows(RegraNegocioException.class, () -> service.excluir(1L, "1.1.01"));
        assertTrue(ex.getMessage().contains("lançamentos vinculados"));
        verify(repository, never()).delete(any());
    }

    @Test
    void deveExcluirContaQuandoNaoPossuirLancamentosVinculados() {
        var conta = new ContaContabil(
                1L, "1.1.01", "Caixa Geral", GrupoConta.ATIVO,
                "Disponibilidades", TipoConta.ANALITICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO
        );

        when(repository.findByEmpresaIdAndCodigo(1L, "1.1.01")).thenReturn(Optional.of(conta));
        when(repository.possuiLancamentosVinculados(any())).thenReturn(false);

        assertDoesNotThrow(() -> service.excluir(1L, "1.1.01"));
        verify(repository).delete(conta);
    }

    @Test
    void deveLancar404AoAtualizarContaInexistente() {
        var request = new ContaContabilRequest(
                "9.9.99", "Inexistente", GrupoConta.ATIVO,
                null, TipoConta.ANALITICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO
        );

        when(repository.findByEmpresaIdAndCodigo(1L, "9.9.99")).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.atualizar(1L, "9.9.99", request));
    }

    @Test
    void deveCarregarPlanoPadraoQuandoEmpresaNaoPossuirContas() {
        when(repository.existsByEmpresaId(1L)).thenReturn(false);
        when(repository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        List<ContaContabilResponse> resultado = service.carregarPlanoPadrao(1L);

        assertFalse(resultado.isEmpty());
        verify(repository).saveAll(anyList());
    }

    @Test
    void deveImpedirImportacaoComCodigosDuplicadosNoProprioLote() {
        var conta1 = new ContaContabilRequest("1.1.01", "Caixa", GrupoConta.ATIVO, null, TipoConta.ANALITICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO);
        var conta2 = new ContaContabilRequest("1.1.01", "Caixa 2", GrupoConta.ATIVO, null, TipoConta.ANALITICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO);

        assertThrows(RegraNegocioException.class, () -> service.importarEmLote(1L, List.of(conta1, conta2)));
        verify(repository, never()).saveAll(anyList());
    }
}