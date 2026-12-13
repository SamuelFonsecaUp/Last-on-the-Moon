# AGENTS.md — leia antes de mexer neste repositório

Mod **Last on the Moon** (`lastonthemoon`) para Minecraft 1.21.1 / NeoForge 21.1.268 / Java 21.

## Onde está o conhecimento
- `docs/conhecimento/README.md` — comece aqui (resumo, regras de ouro, índice).
- `docs/conhecimento/SISTEMAS_E_NUMEROS.md` — comportamento atual com todos os números, IDs e chaves NBT (contrato que não pode quebrar).
- `docs/conhecimento/DIAGNOSTICO.md` — bugs e problemas conhecidos (`B-01`…`B-61`) com arquivo:linha.
- `docs/conhecimento/ARQUITETURA_E_CODIGO.md` — build, estrutura e referência classe por classe.
- `docs/agentes/GUIA_REESTRUTURACAO.md` — plano e regras da reestruturação profissional em andamento.

## Regras rápidas
1. Nunca renomeie/remova IDs de registro nem chaves NBT sem alias e migração.
2. Zero regressão: números de `SISTEMAS_E_NUMEROS.md` só mudam como correção de bug documentada ou com aprovação do usuário.
3. Texto visível sempre por chave de tradução (`en_us` + `pt_br`).
4. Lógica de jogo só no servidor; nada de classes de cliente em código comum.
5. `src/generated/resources` só via `./gradlew runData`.
6. Git: branch por tarefa, Conventional Commits em inglês, push a cada commit, PR descrito, nunca `push --force` na `main`. Atualize `CHANGELOG.md`, `docs/STATUS.md` e `docs/conhecimento/` no mesmo PR.
7. Antes de cada push: `./gradlew build` verde.

## Comandos
- `./gradlew build` — compila e testa.
- `./gradlew runClient` / `runServer` — jogo de desenvolvimento.
- `./gradlew runData` — regenera `src/generated/resources`.
- `./gradlew runGameTestServer` — GameTests.
- `./gradlew test --tests '*SurvivalReachabilityTest*'` — itens impossíveis de obter em sobrevivência (também roda no `./gradlew build`).

## Atenção
`.agent/rules/workflow.md` e `ROADMAP.md` foram escritos para um agente anterior e estão desatualizados (ver `docs/agentes/GUIA_REESTRUTURACAO.md` §2.7). Em caso de conflito, vale o guia de reestruturação, salvo instrução diferente do usuário.
