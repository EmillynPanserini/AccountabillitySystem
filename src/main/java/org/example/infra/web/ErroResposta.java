package org.example.infra.web;

import java.time.OffsetDateTime;
import java.util.List;

public record ErroResposta(
        OffsetDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        List<CampoErro> campos
) {
    public record CampoErro(String campo, String mensagem) {}
}