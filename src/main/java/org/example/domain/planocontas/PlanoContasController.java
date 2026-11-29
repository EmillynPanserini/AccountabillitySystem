package org.example.api.planocontas;

import jakarta.validation.Valid;
import org.example.api.planocontas.dto.ContaContabilRequest;
import org.example.api.planocontas.dto.ContaContabilResponse;
import org.example.domain.planocontas.PlanoContasService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/empresas/{empresaId}/plano-contas")
public class PlanoContasController {

    private final PlanoContasService service;

    public PlanoContasController(PlanoContasService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<ContaContabilResponse>> listar(@PathVariable Long empresaId) {
        return ResponseEntity.ok(service.listarPorEmpresa(empresaId));
    }

    @PostMapping
    public ResponseEntity<ContaContabilResponse> criar(
            @PathVariable Long empresaId,
            @Valid @RequestBody ContaContabilRequest request) {
        ContaContabilResponse criada = service.criar(empresaId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<ContaContabilResponse> atualizar(
            @PathVariable Long empresaId,
            @PathVariable String codigo,
            @Valid @RequestBody ContaContabilRequest request) {
        return ResponseEntity.ok(service.atualizar(empresaId, codigo, request));
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> excluir(
            @PathVariable Long empresaId,
            @PathVariable String codigo) {
        service.excluir(empresaId, codigo);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/padrao")
    public ResponseEntity<List<ContaContabilResponse>> carregarPadrao(@PathVariable Long empresaId) {
        List<ContaContabilResponse> contas = service.carregarPlanoPadrao(empresaId);
        return ResponseEntity.status(HttpStatus.CREATED).body(contas);
    }

    @PostMapping("/importar")
    public ResponseEntity<List<ContaContabilResponse>> importar(
            @PathVariable Long empresaId,
            @Valid @RequestBody List<ContaContabilRequest> contas) {
        List<ContaContabilResponse> importadas = service.importarEmLote(empresaId, contas);
        return ResponseEntity.status(HttpStatus.CREATED).body(importadas);
    }
}