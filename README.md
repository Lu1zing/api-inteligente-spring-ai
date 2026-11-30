# API Inteligente de Orçamento com Spring AI e Reconhecimento de Fala

Desafio de projeto do bootcamp **Itaú – Java com Inteligência Artificial (DIO)**, evoluído a partir do projeto
final do módulo 05 da trilha [dio-spring-boot-learning-track](https://github.com/digitalinnovationone/dio-spring-boot-learning-track/tree/main/05-spring-ai).

## O que o projeto faz

Uma API de orçamento que entende comandos de voz sobre gastos:

1. O cliente envia um áudio (ex.: *"gastei 80 reais no mercado"*).
2. O áudio vira texto (Whisper, via `TranscriptionModel`).
3. O `ChatClient` entende a intenção e escolhe uma ferramenta (*Tool Calling*).
4. A ferramenta executa um caso de uso real: registrar, listar ou resumir transações.
5. A resposta final é convertida em voz (`TextToSpeechModel`) e devolvida em MP3.

A arquitetura em camadas (domínio, aplicação, infraestrutura) é a mesma do projeto base: a IA chama os
mesmos casos de uso que os endpoints REST, sem pular as regras de negócio.

## Melhorias implementadas

| Melhoria | Onde | Por quê |
|---|---|---|
| **Validação antes de salvar** | `domain/Transaction`, `domain/InvalidTransactionException` | Transação sem descrição, sem categoria ou com valor ≤ 0 é recusada no domínio. Vale para o REST e para a IA. |
| **Erro 400 legível no REST** | `infrastructure/http/RestExceptionHandler` | A validação vira um `ProblemDetail` com a mensagem, em vez de erro 500. |
| **Nova ferramenta: resumo por categoria** | `application/SummarizeSpendingByCategoryUseCase` | Responde *"quanto gastei com farmácia?"* com quantidade e total em reais. Também exposta em `GET /transactions/{categoria}/summary`. |
| **Correção da conversão centavos → reais** | `application/output/TransactionOutput` | O valor é guardado em centavos, mas a saída mostrava `8000.0` para R$ 80,00. Agora mostra `80.0`. |
| **Prompt de sistema mais preciso** | `resources/prompts/system-message.st` | Instrui a converter reais em centavos, usar a ferramenta de resumo, explicar recusas e responder curto (a resposta vira áudio). |
| **Testes unitários** | `src/test/java/.../domain`, `.../application` | Cobrem validação, conversão de valores e o resumo, sem banco nem chave da OpenAI. |

## Tecnologias

Java 25 · Spring Boot 4 · Spring AI 2 (OpenAI: `gpt-4o-mini`, `whisper-1`, `gpt-4o-mini-tts`) ·
Spring Data JPA · MySQL (Docker Compose) · JUnit 5 · Gradle · Lombok

## Como executar

Pré-requisitos: JDK 25, Docker e uma chave da OpenAI.

```bash
export OPENAI_API_KEY="sua_chave"
./gradlew bootRun   # o Spring sobe o MySQL do compose.yml automaticamente
```

## Como testar

Testes unitários (não precisam de banco nem de chave):

```bash
./gradlew test --tests 'dio.budgeting.domain.*' --tests 'dio.budgeting.application.*'
```

Os testes `*IT` chamam a OpenAI de verdade e só rodam com `OPENAI_API_KEY` definida.

### Fluxo principal (voz)

```bash
curl -X POST http://localhost:8080/transactions/ai \
  -F "file=@src/test/resources/audio/recording-1.m4a" \
  --output resposta.mp3
```

### Endpoints REST

`amount` é sempre em **centavos**. Categorias: `GROCERIES`, `PHARMA`, `AUTO`.

```bash
# registrar R$ 80,50 no mercado
curl -X POST http://localhost:8080/transactions -H "Content-Type: application/json" \
  -d '{"description":"Mercado","category":"GROCERIES","amount":8050}'

# listar por categoria
curl http://localhost:8080/transactions/GROCERIES

# resumo da categoria (nova)
curl http://localhost:8080/transactions/GROCERIES/summary
# {"category":"GROCERIES","count":1,"total":80.5}

# transação inválida → 400
curl -X POST http://localhost:8080/transactions -H "Content-Type: application/json" \
  -d '{"description":"Mercado","category":"GROCERIES","amount":0}'
# {"status":400,"detail":"O valor da transação deve ser maior que zero.", ...}
```

## O que aprendi

- Com `@Tool`, a IA não acessa o banco diretamente: ela só pode chamar casos de uso que eu exponho, e as
  regras de negócio continuam valendo.
- Colocar a validação no domínio protege as duas entradas (REST e voz) com um único código.
- O prompt de sistema faz parte da aplicação: unidade de medida (centavos), qual ferramenta usar e o
  tamanho da resposta precisam estar explícitos.
- Separar testes unitários dos testes de integração com a OpenAI deixa o ciclo de desenvolvimento rápido
  e sem custo.
