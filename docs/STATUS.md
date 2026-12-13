# Status da reestruturação

| Campo | Valor |
| :--- | :--- |
| Fase atual | **Fase 0 — Fundação e rede de segurança** (quase pronta; falta o que depende do jogo aberto e do GitHub) |
| Branch | `overhaul/fase-00-fundacao` (rebaseada sobre `573df6a`) |
| Baseline de comportamento | `a287531` — vivo em `docs/conhecimento/SISTEMAS_E_NUMEROS.md`, congelado em `docs/baseline/behavior-a287531.md` |
| Acesso | `gh` autenticado como `ppedrolacerda`, colaboradora com escrita no repositório desde 13/12/2026. |

## Fase 0 — feito
- [x] Base de conhecimento commitada e atualizada para o upstream `a287531` (B-51…B-55 novos; B-14 resolvido no upstream; B-40 fechado como não-bug).
- [x] `./gradlew build` e `./gradlew runData` verdes; `runData` sem diff (com e sem `companion_mods`).
- [x] B-01: `gradlew` executável, `.gitattributes`, workflow com testes JUnit, GameTests, checagem de `src/generated` e jar.
- [x] Flag `companion_mods` (B-38, parte).
- [x] JUnit: baseline de IDs (`docs/baseline/registry-ids.json`) + completude de idioma.
- [x] GameTests em `src/gametest` (fora do jar): selador, vazamento, eletrolisador, 10 máquinas.
- [x] Verificações §6: compila; barramentos detectados automaticamente (conferido no log do servidor); `AttachmentType#sync` = 1 pacote por `setData` (confirma B-17); servidor dedicado sobe sem classe de cliente (B-37, via GameTest server).
- [x] `bus = Bus.GAME` depreciado removido (sem mudança de registro).
- [x] `CHANGELOG.md`, `CONTRIBUTING.md`, `.editorconfig`, `docs/baseline/behavior-a287531.md`, roteiro `docs/baseline/save-check.md`.

## Fase 0 — falta
- [ ] Criar o mundo baseline seguindo `docs/baseline/save-check.md` (precisa do `runClient`).
- [ ] Smoke test no `runClient` (HUD, céu, telas, `ClientEvents` misto mod/game bus).
- [ ] Atualizar `.agent/rules/workflow.md` e `ROADMAP.md` para não contradizerem o guia (precisa de aprovação, guia §2.7).
- [ ] CI verde no GitHub no PR da Fase 0 e merge (com aprovação do usuário).
- [ ] Documentar em `SISTEMAS_E_NUMEROS.md` o `icicle` (`IcicleBlock`, `IcicleBlockEntity`: queda, dano, geração no `lunar_tree`) vindo do upstream `eb0f5bc`; atualizar contagens (61 blocos, 13 block entities) e congelar de novo `docs/baseline/behavior-*.md` antes do merge.

## Próxima fase (Fase 1 — correções P0)
B-51 (aliases dos 3 IDs removidos), B-02 (fontes conforme D8; teste de alcançabilidade no CI), B-03 (menu do traje), B-04 (hidropônico), B-05 mínimo.

## Decisões pendentes do usuário (guia §9)
- **D20 — convenção de git:** o guia pede branch + PR e commits em inglês; `.agent/rules/git-sync.md` (do dono) pede push direto na `main` e títulos em português. Enquanto isso: branch + PR, inglês.
- **D19 — tanques T2–T4/eterno sem uso** (B-53).
- **D8 — fontes de `raw_silicon`, pós e blocos sem geração** (B-02), antes da Fase 1.
- **EULA** para usar o `runServer` de desenvolvimento (os testes usam o GameTest server, que não precisa).
- **Aprovação** para reescrever `.agent/rules/workflow.md` e `ROADMAP.md`.
- D1–D18: valem os padrões conservadores do guia até haver resposta.
