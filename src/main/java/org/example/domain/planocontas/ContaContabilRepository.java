package org.example.domain.planocontas;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ContaContabilRepository extends JpaRepository<ContaContabil, Long> {

    List<ContaContabil> findByEmpresaIdOrderByCodigoAsc(Long empresaId);

    Optional<ContaContabil> findByEmpresaIdAndCodigo(Long empresaId, String codigo);

    boolean existsByEmpresaIdAndCodigo(Long empresaId, String codigo);

    boolean existsByEmpresaId(Long empresaId);

    // Consulta nativa segura para verificar se já existem partidas/lançamentos vinculados à conta
    @Query(value = """
            SELECT COUNT(*) > 0
            FROM partidas_lancamento p
            WHERE p.conta_id = :contaId
            """, nativeQuery = true)
    boolean possuiLancamentosVinculados(@Param("contaId") Long contaId);
}