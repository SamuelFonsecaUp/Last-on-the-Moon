# Como contribuir — Last on the Moon

Mod para Minecraft 1.21.1 / NeoForge 21.1.268 / Java 21. Antes de mexer no código, leia `AGENTS.md` e a base de conhecimento em `docs/conhecimento/` (comece pelo `README.md` de lá).

## Regras que protegem os mundos salvos
1. **IDs de registro e chaves NBT não mudam nem somem.** Se precisar, use `DeferredRegister#addAlias` e migração no `loadAdditional`, com teste. O `RegistryBaselineTest` falha se um ID da baseline desaparecer.
2. **Números de jogo** (`docs/conhecimento/SISTEMAS_E_NUMEROS.md`) só mudam como correção de bug registrada no `CHANGELOG.md` ou com decisão do dono do mod.
3. **Texto visível** sempre por chave de tradução, em `en_us` e `pt_br` (via `ModLanguageProvider`).
4. **Lógica de jogo só no servidor.** Nada de `net.minecraft.client.*` em código comum.
5. **`src/generated/resources`** só muda rodando `./gradlew runData`. Nunca edite à mão.

## Comandos
| Comando | Para quê |
| :--- | :--- |
| `./gradlew build` | compila e roda os testes JUnit |
| `./gradlew runData` | regenera `src/generated/resources` (commite o resultado) |
| `./gradlew runGameTestServer` | roda os GameTests (`src/gametest`) num servidor dedicado e sai |
| `./gradlew runClient` / `runServer` | jogo de desenvolvimento |
| `-Pcompanion_mods=false` | qualquer comando acima sem Sodium, Iris, JEI, Jade etc. (só o mod) |
| `./gradlew test -Pupdate_baseline=true` | registra IDs **novos** em `docs/baseline/registry-ids.json` |
| `./gradlew test --tests '*SurvivalReachabilityTest*'` | lista itens impossíveis de obter em sobrevivência (roda também no `build` e no CI) |

## Testes
- **JUnit** (`src/test`): rodam com o mod e os registros carregados. Use para lógica pura e contratos (IDs, idiomas).
- **GameTests** (`src/gametest`): rodam num mundo de verdade; não vão para o jar. Templates vazios ficam em `src/gametest/resources/data/lastonthemoon/structure/` (gere outros tamanhos com `docs/conhecimento/scripts/make_empty_structure.py`). Os testes de `MachineBaselineTests` fixam o comportamento atual: se um deles quebrar, ou é regressão ou é mudança de comportamento que precisa ir para o `CHANGELOG.md`.

## Git
- Uma branch por tarefa ou fase (ex.: `overhaul/fase-01-bugs-criticos`), commits pequenos (um commit = uma intenção), push depois de cada commit.
- Mensagens em Conventional Commits (`fix(atmosphere): ...`, `refactor(machine): ...`, `test: ...`, `docs: ...`) citando o problema (`Fixes B-03`). Idioma: inglês, até a decisão D20 (`docs/STATUS.md`) — a regra do dono em `.agent/rules/git-sync.md` pede títulos em português.
- Pull Request descrevendo o que mudou, por quê, IDs `B-xx` resolvidos, como testar, riscos e migrações. Atualize no mesmo PR: `CHANGELOG.md` (`[Unreleased]`), `docs/STATUS.md` e o arquivo afetado de `docs/conhecimento/`.
- Nunca `push --force` na `main`. Nunca commitar `run/`, `build/`, `.gradle/`, `.idea/`, logs ou credenciais.

## Antes de cada push
1. `./gradlew build` verde.
2. Mexeu em datagen, registros ou recursos: `./gradlew runData` e confira o diff de `src/generated`.
3. Mexeu em lógica de jogo: `./gradlew runGameTestServer` verde.
4. O CI do GitHub repete os passos 1 e 2 e publica o jar.
