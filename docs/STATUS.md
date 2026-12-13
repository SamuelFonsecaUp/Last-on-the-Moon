# Status da reestruturação

| Campo | Valor |
| :--- | :--- |
| Fase atual | **Fase 1 — Correções P0** (em andamento). A Fase 0 está pronta no PR #1, com CI verde, esperando aprovação para o merge. |
| Branches | `overhaul/fase-00-fundacao` (PR #1, sobre `573df6a`) · `overhaul/fase-01-bugs-criticos` (empilhada sobre a Fase 0) |
| Baseline de comportamento | `573df6a` — vivo em `docs/conhecimento/SISTEMAS_E_NUMEROS.md`, congelado em `docs/baseline/behavior-573df6a.md` |
| Acesso | `gh` autenticado como `ppedrolacerda`, colaboradora com escrita no repositório desde 13/12/2026. |

## Fase 0 — feito
- [x] Base de conhecimento commitada e atualizada para o upstream `573df6a` (B-51…B-56 novos; B-14 resolvido no upstream; B-40 fechado como não-bug).
- [x] `./gradlew build` e `./gradlew runData` verdes; `runData` sem diff (com e sem `companion_mods`).
- [x] B-01: `gradlew` executável, `.gitattributes`, workflow com testes JUnit, GameTests, checagem de `src/generated` e jar.
- [x] Flag `companion_mods` (B-38, parte).
- [x] JUnit: baseline de IDs (`docs/baseline/registry-ids.json`) + completude de idioma.
- [x] GameTests em `src/gametest` (fora do jar): selador, vazamento, eletrolisador, 10 máquinas.
- [x] Verificações §6: compila; barramentos detectados automaticamente (conferido no log do servidor); `AttachmentType#sync` = 1 pacote por `setData` (confirma B-17); servidor dedicado sobe sem classe de cliente (B-37, via GameTest server).
- [x] `bus = Bus.GAME` depreciado removido (sem mudança de registro).
- [x] `CHANGELOG.md`, `CONTRIBUTING.md`, `.editorconfig`, `docs/baseline/behavior-573df6a.md`, roteiro `docs/baseline/save-check.md`.
- [x] `icicle` do upstream `eb0f5bc` documentado (`SISTEMAS_E_NUMEROS.md` §1.5, §5, §8, §9; 61 blocos, 13 block entities) e baseline congelada de novo no `573df6a`. Custo do ticker registrado como B-56.

## Fase 0 — falta
- [ ] Criar o mundo baseline seguindo `docs/baseline/save-check.md` (precisa do `runClient`).
- [ ] Smoke test no `runClient` (HUD, céu, telas, `ClientEvents` misto mod/game bus).
- [ ] Atualizar `.agent/rules/workflow.md` e `ROADMAP.md` para não contradizerem o guia (precisa de aprovação, guia §2.7).
- [x] CI verde no GitHub no PR #1.
- [ ] Merge do PR #1 na `main` (com aprovação do usuário).

## Fase 1 — feito
- [x] B-51: aliases `ancient_scrap_block` → `scrap_block` (bloco e item), `titanium_ingot` → `titanium_iron_alloy_ingot`, `circuit_board_t1` → `circuit_tier_1`; teste `RemovedIdAliasTest`.
- [x] B-03: mochila do traje sobre o componente vivo do peitoral (`SuitContentsContainer`); GameTests `SuitMenuTests` (reproduzem o exploit no código antigo). Achado novo: B-57 (mochila pela mão secundária).
- [x] B-04: estufa (e o O₂ que as máquinas mandam para a sala) detecta a sala pelos 6 vizinhos; GameTests `AtmosphereTests` (falham no código antigo).
- [x] B-05 mínimo: salas limpas no unload do nível e no stop do servidor, desregistradas no `setRemoved` do selador (quebra e chunk descarregado) e reescaneadas ao carregar; o cliente não lê mais o mapa do servidor (usa o `in_pressurized_area` do jogador). GameTest `removedSealerForgetsItsRoom`. A reescrita completa fica para a Fase 3.

## Fase 1 — falta
- [ ] B-02: fontes conforme D8 (padrão do guia: implementar as sugestões) + teste de alcançabilidade no CI.
- [ ] Conferir o mundo baseline (depende do mundo da Fase 0).

## Decisões pendentes do usuário (guia §9)
- **D20 — convenção de git:** o guia pede branch + PR e commits em inglês; `.agent/rules/git-sync.md` (do dono) pede push direto na `main` e títulos em português. Enquanto isso: branch + PR, inglês.
- **D19 — tanques T2–T4/eterno sem uso** (B-53).
- **D8 — fontes de `raw_silicon`, pós e blocos sem geração** (B-02), antes da Fase 1.
- **EULA** para usar o `runServer` de desenvolvimento (os testes usam o GameTest server, que não precisa).
- **Aprovação** para reescrever `.agent/rules/workflow.md` e `ROADMAP.md`.
- D1–D18: valem os padrões conservadores do guia até haver resposta.
