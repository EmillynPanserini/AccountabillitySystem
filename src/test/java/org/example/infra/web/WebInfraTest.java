package org.example.infra.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.example.domain.exception.RecursoNaoEncontradoException;
import org.example.domain.exception.RegraNegocioException;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = WebInfraTest.TesteInfraController.class)
@Import({
        CorsConfig.class,
        GlobalExceptionHandler.class,
        WebInfraTest.TesteInfraController.class
})
class WebInfraTest {

    @Autowired
    private MockMvc mockMvc;

    @RestController
    @RequestMapping("/teste-infra")
    static class TesteInfraController {

        @GetMapping("/ok")
        String ok() {
            return "ok";
        }

        @GetMapping("/404")
        void naoEncontrado() {
            throw new RecursoNaoEncontradoException("Conta não encontrada.");
        }

        @GetMapping("/422")
        void regraNegocio() {
            throw new RegraNegocioException("Lançamento desequilibrado.");
        }
    }

    @Test
    void devePermitirPreflightCorsDeLocalhost4200() throws Exception {
        mockMvc.perform(options("/teste-infra/ok")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }

    @Test
    void deveResponderGetComHeaderCors() throws Exception {
        mockMvc.perform(get("/teste-infra/ok")
                        .header("Origin", "http://localhost:4200"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }

    @Test
    void deveRetornarJsonPadronizadoPara404() throws Exception {
        mockMvc.perform(get("/teste-infra/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Conta não encontrada."));
    }

    @Test
    void deveRetornarJsonPadronizadoPara422() throws Exception {
        mockMvc.perform(get("/teste-infra/422"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.mensagem").value("Lançamento desequilibrado."));
    }
}