# Mission Control API

API REST para gerenciar **missões espaciais** e avaliar se uma missão está **pronta para lançamento**. Construída com **Java 25** e **Spring Boot 4**, com testes automatizados usando **JUnit 5**, **Mockito** e **MockMvc**.

![Java](https://img.shields.io/badge/Java-25-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-6DB33F) ![JUnit](https://img.shields.io/badge/JUnit-5-25A162) ![Mockito](https://img.shields.io/badge/Mockito-mock-blue) ![Maven](https://img.shields.io/badge/Maven-build-C71A36)

O projeto partiu de uma base de estudos. A minha contribuição é a suíte de testes da avaliação de missões: testes unitários do service com Mockito, testes do contrato HTTP do controller com MockMvc e o cliente REST para chamar a API.

---

## Funcionalidades

- **Avaliação de missão:** `GET /avaliacoes/missoes/{id}` informa se a missão está pronta para lançamento e, se não estiver, o motivo.
- **Missões:** listagem (com filtro opcional por status), busca por ID, cadastro com validação, atualização e exclusão em `/missoes`.
- **Autorização de lançamento:** `/missoes/autorizar` consulta as condições climáticas na API pública Open-Meteo.
- **Sondas:** listagem e busca por ID em `/sondas`.
- **Tratamento de erros:** respostas em JSON com o campo `message` para ID inválido (400) e missão inexistente (404).

## Regras de negócio da avaliação

| Regra | Resultado |
|---|---|
| Status `PLANEJADA`, pelo menos um tripulante e lançamento no ano atual ou posterior | `200 OK` com `prontaParaLancamento: true` |
| Status diferente de `PLANEJADA` | `200 OK` com `false` e "A missão precisa estar planejada" |
| Lista de tripulantes nula ou vazia | `200 OK` com `false` e "A missão precisa ter ao menos um tripulante" |
| Ano de lançamento no passado | `200 OK` com `false` e "O ano de lançamento não pode estar no passado" |
| ID nulo, zero ou negativo | `400 Bad Request` com "O ID da missão deve ser positivo" |
| Missão inexistente | `404 Not Found` com "Missão não encontrada" |

Uma missão reprovada ainda responde `200 OK`, porque a avaliação foi feita com sucesso.

## Testes automatizados

| Classe | Tipo | O que cobre |
|---|---|---|
| `AvaliacaoMissaoServiceTest` | Unitário (JUnit 5 + Mockito), sem contexto Spring | Aprovação, cada critério de reprovação em cenário separado, missão inexistente e IDs inválidos. Usa `verify` para garantir que a busca acontece uma única vez com ID válido e nunca com ID inválido. **11 testes** |
| `AvaliacaoMissaoControllerTest` | Fatia web (`@WebMvcTest` + MockMvc + `@MockitoBean`) | `200` com resultado `true` e `false`, `400` e `404`. Valida os campos do JSON com `jsonPath` e confere que o ID da rota chega ao service. **5 testes** |

## Conceitos aplicados

| Conceito | Uso no projeto |
|---|---|
| Mock de dependência | `@Mock MissaoService` + `@InjectMocks AvaliacaoMissaoService` |
| Stub de retorno e de exceção | `when(...).thenReturn(...)` e `when(...).thenThrow(...)` |
| Verificação de interação | `verify(..., times(1))`, `never()` e `verifyNoMoreInteractions` |
| Testes parametrizados | `@ParameterizedTest` com `@EnumSource`, `@NullAndEmptySource`, `@NullSource` e `@ValueSource` |
| Teste da camada web isolada | `@WebMvcTest(AvaliacaoMissaoController.class)` carrega só o necessário para o controller |
| Asserções no JSON | `jsonPath("$.missaoId")`, `$.prontaParaLancamento`, `$.mensagem` e `$.message` |
| Tratamento de exceções | `@ExceptionHandler` converte as exceções em `400` e `404` |
| Testes estáveis no tempo | O ano de referência vem de `Year.now()`, então os testes não quebram na virada do ano |

## Como executar

Pré-requisito: **JDK 25**.

```bash
# rodar a aplicação (porta 8080)
./mvnw spring-boot:run

# rodar só os testes da avaliação
./mvnw test -Dtest="AvaliacaoMissao*"
```

Exemplos de chamada:

```bash
curl -i http://127.0.0.1:8080/avaliacoes/missoes/1    # 200, pronta = true
curl -i http://127.0.0.1:8080/avaliacoes/missoes/2    # 200, pronta = false
curl -i http://127.0.0.1:8080/avaliacoes/missoes/99   # 404
curl -i http://127.0.0.1:8080/avaliacoes/missoes/0    # 400
```

O arquivo `http/avaliacao-missoes.http` traz as mesmas chamadas para o HTTP Client do IntelliJ.

## Evidências

As capturas da execução dos testes e das chamadas à API estão em [`capturas-de-tela/`](capturas-de-tela).

## Estrutura

```
src/main/java/br/com/infnet/missioncontrol
├── controller   # AvaliacaoMissaoController, MissaoController, SondaController
├── model        # Missao, AvaliacaoMissaoResponse, ErrorResponse...
└── service      # AvaliacaoMissaoService, MissaoService, OpenMeteoClient...

src/test/java/br/com/infnet/missioncontrol
├── controller   # AvaliacaoMissaoControllerTest
└── service      # AvaliacaoMissaoServiceTest
```
