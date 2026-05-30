# multi-agent

Mini CLI di agenti AI in Java puro: un supervisor smista la richiesta a uno specialista, lo specialista usa i suoi tool, un answering agent riscrive la risposta finale. Backend Google Gemini.

## Cosa fa

Scrivi una domanda. Il supervisor decide chi se ne occupa (`file` o `math`), lo specialista lavora — eventualmente chiamando piu' tool in parallelo — e l'answering agent ti restituisce una risposta pulita.

```
> quanto fa (15 + 7) * 3?
  [supervisor] -> math
  [math] uso il tool: calc
  [calc] 66.0
66

> leggi test.txt e dimmi quante righe ha
  [supervisor] -> file
  [file] uso il tool: count_lines
  [count_lines] 5
Il file test.txt ha 5 righe.
```

Tool inclusi: `read_file`, `list_dir`, `count_lines`, `calc`. I tool su filesystem sono confinati alla cartella corrente (vedi `Sandbox`).

## Setup

1. JDK 17+ e Maven 3.9+
2. Chiave Gemini gratuita: https://aistudio.google.com/app/apikey
3. `cp .env.example .env` e incolla la chiave dentro

```powershell
mvn package
java -jar target/multi-agent-1.0.0.jar
```

Flag: `--mock` (offline), `--md` (risposta in markdown).

Comandi CLI: `/stats`, `/save NOME`, `/load NOME`, `/quit`.

## Architettura

```mermaid
flowchart LR
    U[Utente] --> S[Sanitize]
    S --> R[Route]
    R --> SUP[Supervisor]
    SUP -->|delega| F[FileAgent]
    SUP -->|delega| M[MathAgent]
    F --> TR[(ToolRegistry)]
    M --> TR
    F --> A[Answer]
    M --> A
    A --> AA[AnsweringAgent]
    AA --> O[Output]
    O --> U
```

Il `Supervisor` e' un `Agent` che contiene altri `Agent`: il client (la pipeline) non sa se sta parlando a un singolo o a un team.

## Dove vivono le cose

```
config/        lettura .env
model/         Message, Role, Reply, ToolCall (record)
errors/        AgentException (con userMessage), ToolException
util/          Json, Sanitizer, Sandbox, ShortLogFormatter
tools/         Tool, ToolInfo (annotation), ToolRegistry (scan via reflection)
  builtin/     ReadFileTool, ListDirTool, CountLinesTool, CalcTool
llm/           LlmClient, GeminiClient (HTTP), MockClient
strategy/      RetryStrategy (Fixed, Exponential), AnswerFormat (Plain, Markdown)
conversation/  Conversation iterabile, MessageIterator, ConversationStore (JSON)
observer/      AgentListener, EventBus, ConsoleListener, StatsListener
agent/         Agent, Context, SingleAgent, SupervisorAgent, AnsweringAgent,
               AgentBuilder, AgentFactory
pipeline/      Request, Handler, Sanitize/Route/Answer/Output handlers
App.java       wiring + REPL
```

## Sicurezza

- API key da `.env` (gitignored) o env var, mai nel codice
- `Sandbox` blocca path traversal sui tool file
- Sanitizer toglie caratteri di controllo e tronca a lunghezza massima
- Gli `AgentException` portano un messaggio "safe" per l'utente; lo stack trace finisce solo nel file `logs/`
- `ConsoleHandler` a `SEVERE` per non sporcare la CLI
- `CalcTool` e' un parser scritto a mano (niente `eval`, niente librerie)

## Test

```powershell
mvn test
```

36 test in `src/test/java`. I test sugli agent usano Mockito per simulare `LlmClient` e `ToolInvoker`, cosi' girano offline.

## Limiti

- **Un agent per richiesta.** Il Supervisor sceglie uno solo dei child per turno. L'architettura (Composite + ExecutorService gia' presente) permette di estendere a piu' agent in parallelo, ma serve una strategia di merge dei risultati che e' fuori scope.
- `CalcTool`: solo `+ - * /` e parentesi. Voluto: zero rischio code execution.
- `ReadFileTool`: rifiuta file > 20KB.
- `MockClient`: risposta canned, utile solo per smoke test.

## Pattern e tecnologie in uso

Obbligatori: Factory (`AgentFactory`), Composite (`Agent`/`SupervisorAgent`), Iterator (`MessageIterator`), Exception Shielding (`AgentException` + `Handler`), Collections, Generics (`Tool<A,R>`), I/O (`ConversationStore`, tool file), Logging (`java.util.logging` + `logging.properties`), JUnit.

Opzionali: Multithreading (`ExecutorService` per tool paralleli), Observer (`EventBus`/`AgentListener`), Stream API (statistiche, conversazione), Strategy (`RetryStrategy`, `AnswerFormat`), Chain of Responsibility (pipeline), Builder (`AgentBuilder`), Reflection (scan tool via `@ToolInfo`), Custom Annotation (`@ToolInfo`), Singleton (`ToolRegistry`), Mockito.
