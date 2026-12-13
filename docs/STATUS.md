# Status da reestruturação

| Campo | Valor |
| :--- | :--- |
| Fase atual | **Fase 1 — Correções P0** (em andamento, PR #2). A Fase 0 entrou na `main` pelo PR #1 (`8c1c865`, 13/12/2026). |
| Branch | `overhaul/fase-01-bugs-criticos` (PR #2 para a `main`). Recebe a `main` por merge, sem reescrever histórico publicado. |
| Baseline de comportamento | `5961af2`: vivo em `docs/conhecimento/SISTEMAS_E_NUMEROS.md`, congelado em `docs/baseline/behavior-5961af2.md` |
| Acesso | `gh` autenticado como `ppedrolacerda`, colaboradora com escrita no repositório desde 13/12/2026. |

## Fase 0 — feito (PR #1, mesclado)
- [x] Base de conhecimento commitada e atualizada para o upstream `5961af2` (B-51…B-60 novos; B-14 resolvido no upstream; B-40 fechado como não-bug).
- [x] `./gradlew build` e `./gradlew runData` verdes; `runData` sem diff (com e sem `companion_mods`).
- [x] B-01: `gradlew` executável, `.gitattributes`, workflow com testes JUnit, GameTests, checagem de `src/generated` e jar.
- [x] Flag `companion_mods` (B-38, parte).
- [x] JUnit: baseline de IDs (`docs/baseline/registry-ids.json`, aceita IDs com alias) + completude de idioma.
- [x] GameTests em `src/gametest` (fora do jar): selador, vazamento, eletrolisador, 10 máquinas.
- [x] Verificações §6: compila; barramentos detectados automaticamente (conferido no log do servidor); `AttachmentType#sync` = 1 pacote por `setData` (confirma B-17); servidor dedicado sobe sem classe de cliente (B-37, via GameTest server).
- [x] `bus = Bus.GAME` depreciado removido (sem mudança de registro).
- [x] `CHANGELOG.md`, `CONTRIBUTING.md`, `.editorconfig`, `docs/baseline/behavior-5961af2.md`, roteiro `docs/baseline/save-check.md`.
- [x] `icicle` documentado (`SISTEMAS_E_NUMEROS.md` §1.5, §5, §8, §9). Custo do ticker registrado como B-56; remoção do item no upstream como B-59; atalho `.lnk` commitado por engano como B-60.
- [x] CI verde e merge na `main` (aprovado pelo usuário).

## Fase 0 — ficou para depois (precisa do jogo aberto ou de aprovação)
- [ ] Criar o mundo baseline seguindo `docs/baseline/save-check.md` (precisa do `runClient`).
- [ ] Smoke test no `runClient` (HUD, céu, telas, `ClientEvents` misto mod/game bus).
- [ ] Atualizar `.agent/rules/workflow.md` e `ROADMAP.md` para não contradizerem o guia (precisa de aprovação, guia §2.7).

## Fase 1 — feito
- [x] B-51: aliases `ancient_scrap_block` → `scrap_block` (bloco e item), `titanium_ingot` → `titanium_iron_alloy_ingot`, `circuit_board_t1` → `circuit_tier_1`; teste `RemovedIdAliasTest`.
- [x] B-03: mochila do traje sobre o componente vivo do peitoral (`SuitContentsContainer`); GameTests `SuitMenuTests` (reproduzem o exploit no código antigo). Achado novo: B-57 (mochila pela mão secundária).
- [x] B-04: estufa (e o O₂ que as máquinas mandam para a sala) detecta a sala pelos 6 vizinhos; GameTests `AtmosphereTests` (falham no código antigo).
- [x] B-05 mínimo: salas limpas no unload do nível e no stop do servidor, desregistradas no `setRemoved` do selador (quebra e chunk descarregado) e reescaneadas ao carregar; o cliente não lê mais o mapa do servidor (usa o `in_pressurized_area` do jogador). GameTest `removedSealerForgetsItsRoom`. A reescrita completa fica para a Fase 3.
- [x] Upstream `05ef2ae` mesclado. B-61: aliases `corrupted_fossilized_rib` (bloco e item) → `minecraft:bone_block` e item `crystalline_crimson_cluster` → `crimson_shard`; `RemovedIdAliasTest`.
- [x] B-59: alias do item `icicle` → `lunar_ice_shard` (o que o bloco dropa desde o `df5c7ac`); `RemovedIdAliasTest`.
- [x] Teste de alcançabilidade no CI (`SurvivalReachabilityTest`, substitui o script Python): modela bancadas, fornalhas, máquinas com energia e o nível de ferramenta. Revelou o B-58 (71 itens inalcançáveis, listados no teste até as correções).
- [x] B-58 (D21): bancada com 4 troncos lunares, gravetos de tronco lunar, pedregulho lunar nas tags de pedra vanilla, picareta de pedra no baú inicial (inclusive em nave vinda de NBT antigo). Inalcançáveis: 71 → 34.
- [x] B-02 (D8), parte 1: solo de selenita e vents geotérmicos geram na floresta (energia sem circuito pelo sifão). Inalcançáveis: 34 → 15.
- [x] B-02 (D8), parte 2: separador com poeira lunar → silício bruto (+25% pó de quartzo) e cristal de He-3 → pó de He-3, numa tabela (`separations()`) que o teste de alcançabilidade lê; GameTests `SeparatorTests` (inclusive as entradas antigas). Inalcançáveis: 15 → 2.
- [x] B-02 (D8), parte 3: estufa com musgo lunar e receita do regolito corrompido. **Inalcançáveis: 0**; o teste quebra o build se algum item novo ficar sem fonte.

## Fase 1 — falta
- [ ] Conferir o mundo baseline (depende do mundo da Fase 0).

## Decisões
Tomadas pelo usuário em 13/12/2026:
- **D8 — fontes dos itens impossíveis (B-02):** seguir o padrão do guia. Separador: poeira lunar → silício bruto (+25% pó de quartzo) e cristal de He-3 → pó de He-3; floresta subterrânea gera solo de selenita e vents geotérmicos; estufa com receita de musgo lunar no lugar da terra; regolito corrompido por receita (8 regolito + 1 cristal carmesim).
- **D21 — início da sobrevivência (B-58):** receitas + kit. 4 troncos lunares → bancada (2×2); tronco lunar → gravetos; pedregulho lunar nas tags vanilla de pedra (fornalha e ferramentas de pedra); picareta de pedra no baú inicial da nave (só mundos novos).
- **Merge do PR #1:** aprovado e feito.

Pendentes (guia §9):
- **D20 — convenção de git:** o guia pede branch + PR e commits em inglês; `.agent/rules/git-sync.md` (do dono) pede push direto na `main` e títulos em português. Enquanto isso: branch + PR, inglês.
- **D19 — tanques T2–T4/eterno sem uso** (B-53).
- **EULA** para usar o `runServer` de desenvolvimento (os testes usam o GameTest server, que não precisa).
- **Aprovação** para reescrever `.agent/rules/workflow.md` e `ROADMAP.md`.
- **B-60:** remover o `Área de Trabalho.lnk` da raiz (arquivo do dono).
- D1–D7, D9–D18: valem os padrões conservadores do guia até haver resposta.
