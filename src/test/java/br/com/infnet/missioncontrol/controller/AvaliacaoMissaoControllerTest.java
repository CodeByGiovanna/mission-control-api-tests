package br.com.infnet.missioncontrol.controller;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.service.AvaliacaoMissaoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste do contrato HTTP de AvaliacaoMissaoController.
 * O controller é real; AvaliacaoMissaoService é substituído por um mock (@MockitoBean).
 */
@WebMvcTest(AvaliacaoMissaoController.class)
class AvaliacaoMissaoControllerTest {

    private static final String URL = "/avaliacoes/missoes/{id}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AvaliacaoMissaoService avaliacaoMissaoService;

    @Test
    @DisplayName("GET /avaliacoes/missoes/{id} deve retornar 200 OK para missão pronta para lançamento")
    void deveRetornar200QuandoMissaoEstaPronta() throws Exception {
        // Arrange
        Long id = 1L;
        when(avaliacaoMissaoService.avaliar(id))
                .thenReturn(new AvaliacaoMissaoResponse(id, true, "Missão pronta para lançamento"));

        // Act e Assert
        mockMvc.perform(get(URL, id))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.missaoId").value(1))
                .andExpect(jsonPath("$.prontaParaLancamento").value(true))
                .andExpect(jsonPath("$.mensagem").value("Missão pronta para lançamento"));

        verify(avaliacaoMissaoService, times(1)).avaliar(id);
        verifyNoMoreInteractions(avaliacaoMissaoService);
    }

    @Test
    @DisplayName("GET /avaliacoes/missoes/{id} deve retornar 200 OK mesmo quando a missão não está pronta")
    void deveRetornar200QuandoMissaoNaoEstaPronta() throws Exception {
        // Arrange
        Long id = 2L;
        when(avaliacaoMissaoService.avaliar(id))
                .thenReturn(new AvaliacaoMissaoResponse(id, false, "A missão precisa estar planejada"));

        // Act e Assert
        mockMvc.perform(get(URL, id))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.missaoId").value(2))
                .andExpect(jsonPath("$.prontaParaLancamento").value(false))
                .andExpect(jsonPath("$.mensagem").value("A missão precisa estar planejada"));

        verify(avaliacaoMissaoService, times(1)).avaliar(id);
        verifyNoMoreInteractions(avaliacaoMissaoService);
    }

    @ParameterizedTest(name = "id = {0}")
    @ValueSource(longs = {0L, -1L})
    @DisplayName("GET /avaliacoes/missoes/{id} deve retornar 400 Bad Request para ID inválido")
    void deveRetornar400ParaIdInvalido(Long idInvalido) throws Exception {
        // Arrange
        when(avaliacaoMissaoService.avaliar(idInvalido))
                .thenThrow(new IllegalArgumentException("O ID da missão deve ser positivo"));

        // Act e Assert
        mockMvc.perform(get(URL, idInvalido))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("O ID da missão deve ser positivo"));

        verify(avaliacaoMissaoService, times(1)).avaliar(idInvalido);
        verifyNoMoreInteractions(avaliacaoMissaoService);
    }

    @Test
    @DisplayName("GET /avaliacoes/missoes/{id} deve retornar 404 Not Found para missão inexistente")
    void deveRetornar404ParaMissaoInexistente() throws Exception {
        // Arrange
        Long idInexistente = 99L;
        when(avaliacaoMissaoService.avaliar(idInexistente))
                .thenThrow(new NoSuchElementException("Missão não encontrada"));

        // Act e Assert
        mockMvc.perform(get(URL, idInexistente))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Missão não encontrada"));

        verify(avaliacaoMissaoService, times(1)).avaliar(idInexistente);
        verifyNoMoreInteractions(avaliacaoMissaoService);
    }
}
