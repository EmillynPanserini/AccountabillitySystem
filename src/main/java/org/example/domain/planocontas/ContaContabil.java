package org.example.domain.planocontas;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(
    name = "plano_contas",
    uniqueConstraints = @UniqueConstraint(name = "uk_plano_contas_empresa_codigo", columnNames = {"empresa_id", "codigo"})
)
public class ContaContabil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;

    @Column(nullable = false, length = 30)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private GrupoConta grupo;

    @Column(length = 100)
    private String subgrupo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoConta tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NaturezaConta natureza;

    @Column(name = "saldo_inicial", nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoInicial = BigDecimal.ZERO;

    public ContaContabil() {
    }

    public ContaContabil(Long empresaId, String codigo, String nome, GrupoConta grupo,
                         String subgrupo, TipoConta tipo, NaturezaConta natureza, BigDecimal saldoInicial) {
        this.empresaId = empresaId;
        this.codigo = codigo;
        this.nome = nome;
        this.grupo = grupo;
        this.subgrupo = subgrupo;
        this.tipo = tipo;
        this.natureza = natureza;
        this.saldoInicial = saldoInicial != null ? saldoInicial : BigDecimal.ZERO;
    }

    public Long getId() { return id; }
    public Long getEmpresaId() { return empresaId; }
    public void setEmpresaId(Long empresaId) { this.empresaId = empresaId; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public GrupoConta getGrupo() { return grupo; }
    public void setGrupo(GrupoConta grupo) { this.grupo = grupo; }
    public String getSubgrupo() { return subgrupo; }
    public void setSubgrupo(String subgrupo) { this.subgrupo = subgrupo; }
    public TipoConta getTipo() { return tipo; }
    public void setTipo(TipoConta tipo) { this.tipo = tipo; }
    public NaturezaConta getNatureza() { return natureza; }
    public void setNatureza(NaturezaConta natureza) { this.natureza = natureza; }
    public BigDecimal getSaldoInicial() { return saldoInicial; }
    public void setSaldoInicial(BigDecimal saldoInicial) {
        this.saldoInicial = saldoInicial != null ? saldoInicial : BigDecimal.ZERO;
    }
}