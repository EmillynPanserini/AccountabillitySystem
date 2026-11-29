package org.example.infra.web;

import jakarta.servlet.http.HttpServletRequest;
import org.example.domain.exception.RecursoNaoEncontradoException;
import org.example.domain.exception.RegraNegocioException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> handleValidacao(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        List<ErroResposta.CampoErro> campos = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> new ErroResposta.CampoErro(err.getField(), err.getDefaultMessage()))
                .toList();

        return responder(
                HttpStatus.BAD_REQUEST,
                "Erro de validação",
                "Um ou mais campos estão inválidos.",
                request.getRequestURI(),
                campos
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResposta> handleJsonInvalido(
            HttpMessageNotReadableException ex,
            HttpServletRequest request
    ) {
        return responder(
                HttpStatus.BAD_REQUEST,
                "Requisição malformada",
                "Não foi possível ler o corpo da requisição JSON.",
                request.getRequestURI(),
                List.of()
        );
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> handleNaoEncontrado(
            RecursoNaoEncontradoException ex,
            HttpServletRequest request
    ) {
        return responder(
                HttpStatus.NOT_FOUND,
                "Recurso não encontrado",
                ex.getMessage(),
                request.getRequestURI(),
                List.of()
        );
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResposta> handleRegraNegocio(
            RegraNegocioException ex,
            HttpServletRequest request
    ) {
        return responder(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "Violação de regra de negócio",
                ex.getMessage(),
                request.getRequestURI(),
                List.of()
        );
    }

    private ResponseEntity<ErroResposta> responder(
            HttpStatus status,
            String erro,
            String mensagem,
            String caminho,
            List<ErroResposta.CampoErro> campos
    ) {
        ErroResposta body = new ErroResposta(
                OffsetDateTime.now(),
                status.value(),
                erro,
                mensagem,
                caminho,
                campos
        );
        return ResponseEntity.status(status).body(body);
    }
}