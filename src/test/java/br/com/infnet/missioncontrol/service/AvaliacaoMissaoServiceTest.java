package br.com.infnet.missioncontrol.service;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.model.Missao;
import br.com.infnet.missioncontrol.model.StatusMissao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Year;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Teste unitário de AvaliacaoMissaoService.
 * O service é real; MissaoService é um mock. O contexto do Spring não é carregado.
 */
@ExtendWith(MockitoExtension.class)
class AvaliacaoMissaoServiceTest {

    private static final Long ID_VALIDO = 1L;

    @Mock
    private MissaoService missaoService;

    @InjectMocks
    private AvaliacaoMissaoService avaliacaoMissaoService;

    private static int anoAtual() {
        return Year.now().getValue();
    }

    private static Missao criarMissao(StatusMissao status, List<String> tripulantes, Integer anoLancamento) {
        Missao missao = new Missao();
        missao.setId(ID_VALIDO);
        missao.setNome("Aurora Lunar");
        missao.setDestino("Lua");
        missao.setStatus(status);
        missao.setTripulantes(tripulantes);
        missao.setAnoLancamento(anoLancamento);
        missao.setEmail("teste@teste.com");
        return missao;
    }

    // ---------- Missão que atende a todos os critérios ----------

    @Test
    @DisplayName("Deve aprovar missão PLANEJADA, com tripulante e lançamento no ano atual")
    void deveAprovarMissaoQueAtendeTodosOsCriterios() {
        // Arrange
        Missao missao = criarMissao(StatusMissao.PLANEJADA, List.of("Lia", "Mateus"), anoAtual());
        when(missaoService.buscarPeloId(ID_VALIDO)).thenReturn(missao);

        // Act
        AvaliacaoMissaoResponse resposta = avaliacaoMissaoService.avaliar(ID_VALIDO);

        // Assert
        assertEquals(ID_VALIDO, resposta.missaoId());
        assertTrue(resposta.prontaParaLancamento());
        assertEquals("Missão pronta para lançamento", resposta.mensagem());
        verify(missaoService, times(1)).buscarPeloId(ID_VALIDO);
        verifyNoMoreInteractions(missaoService);
    }

    @Test
    @DisplayName("Deve aprovar missão com lançamento em ano posterior ao atual")
    void deveAprovarMissaoComLancamentoEmAnoPosterior() {
        // Arrange
        Missao missao = criarMissao(StatusMissao.PLANEJADA, List.of("Lia"), anoAtual() + 1);
        when(missaoService.buscarPeloId(ID_VALIDO)).thenReturn(missao);

        // Act
        AvaliacaoMissaoResponse resposta = avaliacaoMissaoService.avaliar(ID_VALIDO);

        // Assert
        assertTrue(resposta.prontaParaLancamento());
        assertEquals("Missão pronta para lançamento", resposta.mensagem());
        verify(missaoService, times(1)).buscarPeloId(ID_VALIDO);
    }

    // ---------- Descumprimento de cada critério ----------

    @ParameterizedTest(name = "status {0}")
    @EnumSource(value = StatusMissao.class, names = {"EM_ANDAMENTO", "CONCLUIDA"})
    @DisplayName("Não deve aprovar missão cujo status não é PLANEJADA")
    void naoDeveAprovarMissaoComStatusDiferenteDePlanejada(StatusMissao status) {
        // Arrange
        Missao missao = criarMissao(status, List.of("Lia"), anoAtual());
        when(missaoService.buscarPeloId(ID_VALIDO)).thenReturn(missao);

        // Act
        AvaliacaoMissaoResponse resposta = avaliacaoMissaoService.avaliar(ID_VALIDO);

        // Assert
        assertEquals(ID_VALIDO, resposta.missaoId());
        assertFalse(resposta.prontaParaLancamento());
        assertEquals("A missão precisa estar planejada", resposta.mensagem());
        verify(missaoService, times(1)).buscarPeloId(ID_VALIDO);
    }

    @ParameterizedTest(name = "tripulantes = {0}")
    @NullAndEmptySource
    @DisplayName("Não deve aprovar missão sem tripulantes")
    void naoDeveAprovarMissaoSemTripulantes(List<String> tripulantes) {
        // Arrange
        Missao missao = criarMissao(StatusMissao.PLANEJADA, tripulantes, anoAtual());
        when(missaoService.buscarPeloId(ID_VALIDO)).thenReturn(missao);

        // Act
        AvaliacaoMissaoResponse resposta = avaliacaoMissaoService.avaliar(ID_VALIDO);

        // Assert
        assertEquals(ID_VALIDO, resposta.missaoId());
        assertFalse(resposta.prontaParaLancamento());
        assertEquals("A missão precisa ter ao menos um tripulante", resposta.mensagem());
        verify(missaoService, times(1)).buscarPeloId(ID_VALIDO);
    }

    @Test
    @DisplayName("Não deve aprovar missão com lançamento em ano passado")
    void naoDeveAprovarMissaoComLancamentoNoPassado() {
        // Arrange
        Missao missao = criarMissao(StatusMissao.PLANEJADA, List.of("Lia"), anoAtual() - 1);
        when(missaoService.buscarPeloId(ID_VALIDO)).thenReturn(missao);

        // Act
        AvaliacaoMissaoResponse resposta = avaliacaoMissaoService.avaliar(ID_VALIDO);

        // Assert
        assertEquals(ID_VALIDO, resposta.missaoId());
        assertFalse(resposta.prontaParaLancamento());
        assertEquals("O ano de lançamento não pode estar no passado", resposta.mensagem());
        verify(missaoService, times(1)).buscarPeloId(ID_VALIDO);
    }

    // ---------- Missão inexistente ----------

    @Test
    @DisplayName("Deve lançar NoSuchElementException quando a missão não existe")
    void deveLancarNoSuchElementExceptionQuandoMissaoNaoExiste() {
        // Arrange
        Long idInexistente = 99L;
        when(missaoService.buscarPeloId(idInexistente)).thenReturn(null);

        // Act
        NoSuchElementException excecao = assertThrows(NoSuchElementException.class,
                () -> avaliacaoMissaoService.avaliar(idInexistente));

        // Assert
        assertEquals("Missão não encontrada", excecao.getMessage());
        verify(missaoService, times(1)).buscarPeloId(idInexistente);
        verifyNoMoreInteractions(missaoService);
    }

    // ---------- ID inválido: nulo, zero ou negativo ----------

    @ParameterizedTest(name = "id = {0}")
    @NullSource
    @ValueSource(longs = {0L, -1L})
    @DisplayName("Deve lançar IllegalArgumentException para ID nulo, zero ou negativo sem consultar a missão")
    void deveLancarIllegalArgumentExceptionParaIdInvalido(Long idInvalido) {
        // Act
        IllegalArgumentException excecao = assertThrows(IllegalArgumentException.class,
                () -> avaliacaoMissaoService.avaliar(idInvalido));

        // Assert
        assertEquals("O ID da missão deve ser positivo", excecao.getMessage());
        verify(missaoService, never()).buscarPeloId(any());
        verifyNoMoreInteractions(missaoService);
    }
}
