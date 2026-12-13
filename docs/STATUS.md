# Status da reestruturação

| Campo | Valor |
| :--- | :--- |
| Fase atual | **Fase 0 — Fundação e rede de segurança** (em andamento) |
| Branch | `overhaul/fase-00-fundacao` (a partir de `d45fdaf`; a `main` já está em `886b277`, rebase pendente) |
| Baseline de comportamento | `d45fdaf` (`docs/conhecimento/SISTEMAS_E_NUMEROS.md`) |
| Bloqueio | push e PR: falta autenticação no GitHub (`gh auth login`) e confirmar permissão de escrita no repositório do SamuelFonsecaUp |

## Fase 0 — feito
- [x] Base de conhecimento commitada e atualizada para o `d45fdaf` (B-51…B-55 novos; B-14 resolvido no upstream; B-40 revisado).
- [x] `./gradlew build` e `./gradlew runData` verdes; `runData` sem diff (com e sem `companion_mods`).
- [x] B-01: `gradlew` executável, `.gitattributes`, workflow com testes + checagem de `src/generated` + jar.
- [x] Flag `companion_mods` (B-38, parte).
- [x] JUnit + baseline de IDs (`docs/baseline/registry-ids.json`) + completude de idioma.

## Fase 0 — falta
- [ ] Infra de GameTests (source set fora do jar; NeoForge 21.1.268 tem `@GameTestHolder`/`@PrefixGameTestTemplate`, sem template vazio pronto → criar `empty.nbt`). Depois, passo de GameTests no CI.
- [ ] Smoke test de servidor dedicado (B-37). `runServer` exige aceitar a EULA do Minecraft (`run/eula.txt`): **decisão do usuário**. Alternativa: `runGameTestServer`, que não pede EULA.
- [ ] Smoke test no `runClient`; confirmar política de envio do `AttachmentType#sync`.
- [ ] Mundo baseline + `docs/baseline/save-check.md` (precisa do jogo aberto).
- [ ] `docs/baseline/behavior-d45fdaf.md` (cópia congelada de `SISTEMAS_E_NUMEROS.md`).
- [ ] `.editorconfig`, `CONTRIBUTING.md`.
- [ ] Atualizar `.agent/rules/workflow.md` e `ROADMAP.md` (precisa de aprovação, guia §2.7).
- [ ] Remover `bus = Bus.GAME` depreciado (`LunarPhysicsEvents`, `ModFuelEvents`).
- [ ] Rebase sobre a `main` atual, push e PR.

## Decisões pendentes do usuário (guia §9)
- **D20 — convenção de git:** o guia pede branch + PR e commits em inglês; `.agent/rules/git-sync.md` (do dono) pede push direto na `main` e títulos em português. Enquanto isso: branch + PR, inglês.
- **D19 — tanques T2–T4/eterno sem uso** (B-53).
- **B-51 — aliases dos 3 IDs removidos no upstream:** proposto para a Fase 1 (sem custo para mundos novos).
- **EULA** para o `runServer` de desenvolvimento.
- D1–D18: valem os padrões conservadores do guia até haver resposta.
