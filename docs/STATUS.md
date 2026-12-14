# Status da reestruturação

| Campo | Valor |
| :--- | :--- |
| Fase atual | **Fase 4 aplicada na `main`** (cache/histerese da fundidora `B-30`/`B-31`, `ventExcessByproducts` `B-18`, capability da bateria `B-16`). Próxima: **Fase 5 — Itens, traje e progressão**. |
| Histórico | Fase 0 = PR #1 (`8c1c865`). Fase 1 = PR #2. O dono (SamuelFonsecaUp) continua commitando direto na `main`. |
| Baseline de comportamento | Congelado em `docs/baseline/behavior-5961af2.md` (estado do upstream quando a Fase 0 entrou). O vivo é `docs/conhecimento/SISTEMAS_E_NUMEROS.md`, já com as mudanças do upstream até o `05ef2ae` e as da Fase 1. |
| Acesso | `gh` autenticado como `ppedrolacerda`, colaboradora com escrita no repositório desde 13/12/2026. |

## Para o próximo agente: como começar
1. Leia `AGENTS.md`, `docs/conhecimento/README.md` e o guia (`docs/agentes/GUIA_REESTRUTURACAO.md`).
2. `git fetch` e confira se a `main` andou (o dono commita várias vezes por dia). Leia cada commit novo do dono: **ele remove IDs de registro sem alias com frequência** (B-51, B-59, B-61). `RegistryBaselineTest` acusa; a correção é `addAlias` para o item ou bloco mais próximo (ver `ModItems`/`ModBlocks`, bloco `static`) mais uma entrada em `RemovedIdAliasTest`. Documente cada commit do upstream em `DIAGNOSTICO.md` §8.
3. Crie a branch da fase a partir da `main` (`overhaul/fase-02-fundacao-codigo`). Traga a `main` para a branch **por merge** (não rebase: não reescreva histórico publicado). Um PR por fase.
4. Portões antes de cada push: `./gradlew build runGameTestServer runData -Pcompanion_mods=false` e `git status --porcelain src/generated` vazio. Atualizar baseline de IDs só para adições: `./gradlew test -Pupdate_baseline=true` (preserva IDs com alias).
5. `SurvivalReachabilityTest` garante que todo item tem fonte em sobrevivência. Item novo sem fonte quebra o build: dê uma fonte ou registre em `KNOWN_UNREACHABLE` com o ID do bug.
6. A pasta principal `C:\Projetos\Last-on-the-Moon` tem trabalho não commitado de outra sessão (branch `feat/corrupted-sentinel-boss`, chefe "Corrupted Sentinel"). Não mexa nela; trabalhe na worktree `C:\Projetos\Last-on-the-Moon-overhaul`.

## Fase 0 — feito (PR #1)
- [x] Base de conhecimento (`docs/conhecimento/`), guia de reestruturação, `AGENTS.md`/`CLAUDE.md`.
- [x] B-01: CI consertado (`gradlew` executável, `.gitattributes`) e ampliado: build, testes JUnit, GameTests, checagem de `src/generated` e jar como artifact.
- [x] Flag `companion_mods` (B-38, parte).
- [x] JUnit: baseline de IDs (`docs/baseline/registry-ids.json`, aceita IDs com alias) + completude de idioma.
- [x] GameTests em `src/gametest` (fora do jar).
- [x] Verificações §6: compila; barramentos detectados automaticamente; `AttachmentType#sync` = 1 pacote por `setData` (confirma B-17); servidor dedicado sobe sem classe de cliente (B-37, via GameTest server).
- [x] `bus = Bus.GAME` depreciado removido (sem mudança de registro).
- [x] `CHANGELOG.md`, `CONTRIBUTING.md`, `.editorconfig`, `docs/baseline/behavior-5961af2.md`, roteiro `docs/baseline/save-check.md`.

## Fase 1 — feito (PR #2)
- [x] B-51: aliases `ancient_scrap_block` → `scrap_block` (bloco e item), `titanium_ingot` → `titanium_iron_alloy_ingot`, `circuit_board_t1` → `circuit_tier_1`.
- [x] B-59: alias do item `icicle` → `lunar_ice_shard` (o que o bloco dropa desde o `df5c7ac`).
- [x] B-61: aliases `corrupted_fossilized_rib` (bloco e item) → `minecraft:bone_block` e item `crystalline_crimson_cluster` → `crimson_shard` (upstream `05ef2ae`).
- [x] B-03: mochila do traje sobre o componente vivo do peitoral (`SuitContentsContainer`); fim do exploit de O₂ e energia infinitos. GameTests `SuitMenuTests`.
- [x] B-04: estufa (e o O₂ que as máquinas mandam para a sala) detecta a sala pelos 6 vizinhos. GameTests `AtmosphereTests`.
- [x] B-05 mínimo: salas limpas no unload do nível e no stop do servidor, desregistradas no `setRemoved` do selador e reescaneadas ao carregar; o cliente não lê mais o mapa do servidor (usa o `in_pressurized_area` do jogador). GameTest `removedSealerForgetsItsRoom`.
- [x] Teste de alcançabilidade no CI (`SurvivalReachabilityTest`, substitui o script Python): modela bancadas, fornalhas, máquinas com energia e o nível de ferramenta.
- [x] B-58 (novo, decisão D21): bancada com 4 troncos lunares, gravetos de tronco lunar, pedregulho lunar nas tags de pedra vanilla, picareta de pedra no baú inicial (também em nave vinda de NBT antigo).
- [x] B-02 (decisão D8): solo de selenita e vents geotérmicos na floresta; separador com poeira lunar → silício bruto (+25% pó de quartzo) e cristal de He-3 → pó de He-3 (`separations()`, GameTests `SeparatorTests`); estufa com musgo lunar; receita do regolito corrompido. **Inalcançáveis: 71 → 0.**

## Ficou para depois
Precisa do jogo aberto (o agente não consegue jogar):
- [ ] Criar o mundo baseline seguindo `docs/baseline/save-check.md` e conferir o roteiro (Fase 0 e Fase 1).
- [ ] Smoke test no `runClient` (HUD, céu, telas, `ClientEvents` misto mod/game bus) e um teste rápido da sobrevivência nova (bancada de tronco lunar, picareta inicial, vents na floresta, separador com poeira).

Bugs conhecidos que não eram P0 (detalhes em `DIAGNOSTICO.md`):
- B-56 (sincelo com block entity ticando, medir com profiler), B-57 (mochila aberta pela mão secundária fecha na hora), B-60 (atalho `.lnk` na raiz, do dono), além de B-06…B-50 e B-52…B-55 previstos nas fases 2–9.

## Próxima fase: Fase 2 — Fundação de código (refatorar sem mudar comportamento)
Configs COMMON/SERVER com os números atuais como default (B-27); `ModTags` e datagen de tags iguais às listas hardcoded (B-26) e `isMoon` único; estrutura (B-28: ticker por BE, codecs, utilitário de energia único, FQCN); sync de attachments com cadência (B-17); i18n do lado servidor (B-11 parte 1, `MachineKind` sem ordinal na rede); damage types próprios com as mesmas tags (B-33); código morto e arte não usada (B-32). Pronto quando os GameTests de regressão comprovarem os números da baseline.

## Decisões
Tomadas pelo usuário em 13/12/2026:
- **D8 — fontes dos itens impossíveis (B-02):** padrão do guia (ver Fase 1 acima).
- **D21 — início da sobrevivência (B-58):** receitas + kit (ver Fase 1 acima).
- **Merge dos PRs #1 e #2 na `main`:** aprovados e feitos.

Pendentes (guia §9):
- **D20 — convenção de git:** o guia pede branch + PR e commits em inglês; `.agent/rules/git-sync.md` (do dono) pede push direto na `main` e títulos em português. Enquanto isso: branch + PR, inglês.
- **D19 — tanques T2–T4/eterno sem uso** (B-53): agora craftáveis, mas o traje T1 só aceita o tanque básico.
- **EULA** para usar o `runServer` de desenvolvimento (os testes usam o GameTest server, que não precisa).
- **Aprovação** para reescrever `.agent/rules/workflow.md` e `ROADMAP.md` (guia §2.7).
- **B-60:** remover o `Área de Trabalho.lnk` da raiz (arquivo do dono).
- D1–D7, D9–D18: valem os padrões conservadores do guia até haver resposta.
