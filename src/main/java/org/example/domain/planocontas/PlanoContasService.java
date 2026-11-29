package org.example.domain.planocontas;

import org.example.api.planocontas.dto.ContaContabilRequest;
import org.example.api.planocontas.dto.ContaContabilResponse;
import org.example.domain.exception.RecursoNaoEncontradoException;
import org.example.domain.exception.RegraNegocioException;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class PlanoContasService {

    private final ContaContabilRepository repository;

    public PlanoContasService(ContaContabilRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ContaContabilResponse> listarPorEmpresa(Long empresaId) {
        return repository.findByEmpresaIdOrderByCodigoAsc(empresaId)
                .stream()
                .map(ContaContabilResponse::fromEntity)
                .toList();
    }

    @Transactional
    public ContaContabilResponse criar(Long empresaId, ContaContabilRequest request) {
        String codigoNormalizado = normalizarCodigo(request.codigo());

        if (repository.existsByEmpresaIdAndCodigo(empresaId, codigoNormalizado)) {
            throw new RegraNegocioException("Já existe uma conta com o código '" + codigoNormalizado + "' nesta empresa.");
        }

        ContaContabil conta = new ContaContabil(
                empresaId,
                codigoNormalizado,
                request.nome().trim(),
                request.grupo(),
                request.subgrupo() != null ? request.subgrupo().trim() : null,
                request.tipo(),
                request.natureza(),
                request.saldoInicial()
        );

        return ContaContabilResponse.fromEntity(repository.save(conta));
    }

    @Transactional
    public ContaContabilResponse atualizar(Long empresaId, String codigoAtual, ContaContabilRequest request) {
        String codigoAtualNormalizado = normalizarCodigo(codigoAtual);
        String novoCodigoNormalizado = normalizarCodigo(request.codigo());

        ContaContabil conta = repository.findByEmpresaIdAndCodigo(empresaId, codigoAtualNormalizado)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Conta '" + codigoAtualNormalizado + "' não encontrada para esta empresa."));

        if (!codigoAtualNormalizado.equals(novoCodigoNormalizado)
                && repository.existsByEmpresaIdAndCodigo(empresaId, novoCodigoNormalizado)) {
            throw new RegraNegocioException("Já existe outra conta com o código '" + novoCodigoNormalizado + "' nesta empresa.");
        }

        conta.setCodigo(novoCodigoNormalizado);
        conta.setNome(request.nome().trim());
        conta.setGrupo(request.grupo());
        conta.setSubgrupo(request.subgrupo() != null ? request.subgrupo().trim() : null);
        conta.setTipo(request.tipo());
        conta.setNatureza(request.natureza());
        conta.setSaldoInicial(request.saldoInicial());

        return ContaContabilResponse.fromEntity(repository.save(conta));
    }

    @Transactional
    public void excluir(Long empresaId, String codigo) {
        String codigoNormalizado = normalizarCodigo(codigo);

        ContaContabil conta = repository.findByEmpresaIdAndCodigo(empresaId, codigoNormalizado)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Conta '" + codigoNormalizado + "' não encontrada para esta empresa."));

        if (verificarLancamentosVinculados(conta.getId())) {
            throw new RegraNegocioException(
                    "Não é possível excluir a conta '" + codigoNormalizado + "' pois ela já possui lançamentos vinculados.");
        }

        repository.delete(conta);
    }

    @Transactional
    public List<ContaContabilResponse> carregarPlanoPadrao(Long empresaId) {
        if (repository.existsByEmpresaId(empresaId)) {
            throw new RegraNegocioException("A empresa já possui contas cadastradas. Remova-as antes de carregar o plano padrão.");
        }

        List<ContaContabil> contasPadrao = List.of(
                // 1 - ATIVO
                new ContaContabil(empresaId, "1", "ATIVO", GrupoConta.ATIVO, null, TipoConta.SINTETICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "1.1", "ATIVO CIRCULANTE", GrupoConta.ATIVO, "Circulante", TipoConta.SINTETICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "1.1.01", "Caixa Geral", GrupoConta.ATIVO, "Disponibilidades", TipoConta.ANALITICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "1.1.02", "Bancos Conta Movimento", GrupoConta.ATIVO, "Disponibilidades", TipoConta.ANALITICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "1.1.03", "Clientes a Receber", GrupoConta.ATIVO, "Créditos", TipoConta.ANALITICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "1.1.04", "Estoque de Mercadorias", GrupoConta.ATIVO, "Estoques", TipoConta.ANALITICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "1.2", "ATIVO NÃO CIRCULANTE", GrupoConta.ATIVO, "Não Circulante", TipoConta.SINTETICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "1.2.01", "Móveis e Utensílios", GrupoConta.ATIVO, "Imobilizado", TipoConta.ANALITICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "1.2.02", "Equipamentos de Informática", GrupoConta.ATIVO, "Imobilizado", TipoConta.ANALITICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "1.2.03", "(-) Depreciação Acumulada", GrupoConta.ATIVO, "Imobilizado", TipoConta.ANALITICA, NaturezaConta.CREDORA, BigDecimal.ZERO),

                // 2 - PASSIVO E PATRIMÔNIO LÍQUIDO
                new ContaContabil(empresaId, "2", "PASSIVO", GrupoConta.PASSIVO, null, TipoConta.SINTETICA, NaturezaConta.CREDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "2.1", "PASSIVO CIRCULANTE", GrupoConta.PASSIVO, "Circulante", TipoConta.SINTETICA, NaturezaConta.CREDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "2.1.01", "Fornecedores a Pagar", GrupoConta.PASSIVO, "Obrigações", TipoConta.ANALITICA, NaturezaConta.CREDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "2.1.02", "Salários e Encargos a Pagar", GrupoConta.PASSIVO, "Obrigações Trabalhistas", TipoConta.ANALITICA, NaturezaConta.CREDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "2.1.03", "Impostos a Recolher", GrupoConta.PASSIVO, "Obrigações Tributárias", TipoConta.ANALITICA, NaturezaConta.CREDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "2.3", "PATRIMÔNIO LÍQUIDO", GrupoConta.PATRIMONIO_LIQUIDO, "Patrimônio Líquido", TipoConta.SINTETICA, NaturezaConta.CREDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "2.3.01", "Capital Social Subscrito", GrupoConta.PATRIMONIO_LIQUIDO, "Capital", TipoConta.ANALITICA, NaturezaConta.CREDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "2.3.02", "Lucros ou Prejuízos Acumulados", GrupoConta.PATRIMONIO_LIQUIDO, "Reservas/Resultados", TipoConta.ANALITICA, NaturezaConta.CREDORA, BigDecimal.ZERO),

                // 3 - DESPESAS
                new ContaContabil(empresaId, "3", "DESPESAS E CUSTOS", GrupoConta.DESPESAS, null, TipoConta.SINTETICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "3.1.01", "Custo das Mercadorias Vendidas (CMV)", GrupoConta.DESPESAS, "Custos", TipoConta.ANALITICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "3.2.01", "Despesas com Salários", GrupoConta.DESPESAS, "Despesas Operacionais", TipoConta.ANALITICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "3.2.02", "Despesas com Aluguel e Energia", GrupoConta.DESPESAS, "Despesas Operacionais", TipoConta.ANALITICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "3.2.03", "Despesa com Depreciação", GrupoConta.DESPESAS, "Despesas Operacionais", TipoConta.ANALITICA, NaturezaConta.DEVEDORA, BigDecimal.ZERO),

                // 4 - RECEITAS
                new ContaContabil(empresaId, "4", "RECEITAS", GrupoConta.RECEITAS, null, TipoConta.SINTETICA, NaturezaConta.CREDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "4.1.01", "Receita Bruta de Vendas", GrupoConta.RECEITAS, "Receita Operacional", TipoConta.ANALITICA, NaturezaConta.CREDORA, BigDecimal.ZERO),
                new ContaContabil(empresaId, "4.1.02", "Receita de Prestação de Serviços", GrupoConta.RECEITAS, "Receita Operacional", TipoConta.ANALITICA, NaturezaConta.CREDORA, BigDecimal.ZERO)
        );

        return repository.saveAll(contasPadrao)
                .stream()
                .map(ContaContabilResponse::fromEntity)
                .toList();
    }

    @Transactional
    public List<ContaContabilResponse> importarEmLote(Long empresaId, List<ContaContabilRequest> contasImportadas) {
        if (contasImportadas == null || contasImportadas.isEmpty()) {
            throw new RegraNegocioException("A lista de contas para importação não pode estar vazia.");
        }

        Set<String> codigosNoLote = new HashSet<>();

        List<ContaContabil> entidades = contasImportadas.stream().map(req -> {
            String codigo = normalizarCodigo(req.codigo());

            if (!codigosNoLote.add(codigo)) {
                throw new RegraNegocioException("Código duplicado dentro do arquivo de importação: '" + codigo + "'.");
            }
            if (repository.existsByEmpresaIdAndCodigo(empresaId, codigo)) {
                throw new RegraNegocioException("Já existe uma conta cadastrada com o código '" + codigo + "' nesta empresa.");
            }

            return new ContaContabil(
                    empresaId,
                    codigo,
                    req.nome().trim(),
                    req.grupo(),
                    req.subgrupo() != null ? req.subgrupo().trim() : null,
                    req.tipo(),
                    req.natureza(),
                    req.saldoInicial()
            );
        }).toList();

        return repository.saveAll(entidades)
                .stream()
                .map(ContaContabilResponse::fromEntity)
                .toList();
    }

    private String normalizarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new RegraNegocioException("O código da conta é obrigatório.");
        }
        return codigo.trim();
    }

    private boolean verificarLancamentosVinculados(Long contaId) {
        try {
            return repository.possuiLancamentosVinculados(contaId);
        } catch (DataAccessException ex) {
            return false;
        }
    }
}