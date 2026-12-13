# Base de Conhecimento — Last on the Moon

> **Leia isto primeiro se você é um agente (ou pessoa) sem contexto.**
> Esta pasta guarda tudo o que foi aprendido numa auditoria completa do mod, para que ninguém precise redescobrir.

| Campo | Valor |
| :--- | :--- |
| Snapshot auditado | commit `fbca41a` (branch `main`), 13/12/2026 |
| Atualizado para | commit `05ef2ae` (38 commits do SamuelFonsecaUp em 13/12/2026: circuitos T1–T5, remoção de 3 IDs, O₂ só pelo slot do traje, menu de pausa próprio, 4 plantas novas da floresta subterrânea, a baga térmica comestível, o sincelo de gelo, a remoção da costela fossilizada, texturas novas). Ver `DIAGNOSTICO.md` §8 "Revisões". |
| Repositório | `https://github.com/SamuelFonsecaUp/Last-on-the-Moon` (dono: SamuelFonsecaUp) |
| Stack | Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21 · ModDevGradle 2.0.150 · Gradle 9.2.1 · Parchment 2024.11.17 · GeckoLib 4.9.6 |
| Mod ID | `lastonthemoon` · pacote `com.samtche.lastonthemoon` · classe principal `LunaDesolate` |
| Tamanho | 149 arquivos Java (139 no `fbca41a`), ~18.600 linhas; ~1.300 arquivos no total |
| Método da auditoria | leitura integral de todo o código Java, recursos escritos à mão e gerados, build scripts, docs e CI; scripts de checagem (lang, IDs, alcançabilidade de itens) |
| Verificado em execução | `./gradlew build` (com testes) e `./gradlew runData` passam no `5961af2` (runData sem diff em `src/generated`). Jogo ainda não executado: ver `DIAGNOSTICO.md` §6 "Verificações pendentes". |

## Arquivos desta base

| Arquivo | Conteúdo |
| :--- | :--- |
| [`ARQUITETURA_E_CODIGO.md`](ARQUITETURA_E_CODIGO.md) | Build, estrutura de pastas, ciclo de vida, referência classe por classe (o que faz, com quem fala, armadilhas), recursos/datagen. |
| [`SISTEMAS_E_NUMEROS.md`](SISTEMAS_E_NUMEROS.md) | Como cada sistema de jogo funciona hoje, com todos os números (baseline para "zero regressão"), inventário completo de IDs, entidades, máquinas, receitas, worldgen, NBT. |
| [`DIAGNOSTICO.md`](DIAGNOSTICO.md) | Todos os problemas encontrados (P0–P3) com `arquivo:linha`, impacto e direção de correção; análise de progressão (itens impossíveis de obter); compatibilidade com modpacks; divergências docs×código; verificações pendentes. |
| `src/test/.../progression/SurvivalReachabilityTest.java` | Teste (JUnit, roda no CI) que calcula quais itens são obtíveis em sobrevivência a partir do baú inicial, worldgen, mobs, receitas (com a bancada que cada tipo exige), loot com o nível de ferramenta, máquinas e blueprints. Substituiu o antigo `scripts/reachability.py`. |
| [`../agentes/GUIA_REESTRUTURACAO.md`](../agentes/GUIA_REESTRUTURACAO.md) | Prompt-guia para o agente que vai reestruturar o mod (regras, arquitetura alvo, plano por fases). |

## Resumo em 30 segundos

- **O que é:** mod de sobrevivência "hard sci-fi" na Lua. O jogador cai com a nave S.V. Brasílis, precisa de oxigênio (pulmão + tanques + traje EVA), pressurizar salas (Selador de O₂ com flood-fill), gerar energia FE, processar recursos lunares e enfrentar a Corrupção Carmesim.
- **A Lua NÃO é uma dimensão própria.** É um *world preset* (`lastonthemoon:lunar_world`) que substitui o Overworld. "Estar na Lua" = o dimension type do nível usa os efeitos `lastonthemoon:lunar_sky`.
- **Estado real:** protótipo funcional, gerado às pressas com IA. Muito conteúdo (60 blocos, 51 itens, 8 entidades, 13 block entities no `05ef2ae`), mas com bugs graves: **17 itens impossíveis de obter em sobrevivência** (o `raw_silicon` não tem fonte), exploit de O₂ infinito no menu do traje, estufa hidropônica que nunca liga, estado global estático de salas pressurizadas, CI quebrado, textos hardcoded PT/EN, integrações hostis a modpacks (esconde o Jade, substitui a tela de título e o menu de pausa, cancela spawns de outros mods).
- **Sem testes, sem config de servidor, sem tags próprias, sem JEI.** Quase tudo é hardcoded em Java.

## Regras de ouro para quem for mexer

1. IDs de registro e chaves NBT são contrato com os mundos salvos. Nunca renomeie/remova sem alias e migração (lista completa em `SISTEMAS_E_NUMEROS.md` §8 e §9). Três IDs foram removidos no upstream sem alias; a Fase 1 criou os aliases (`DIAGNOSTICO.md` B-51). Para remover um ID, faça igual: `addAlias` + teste.
2. Os números de `SISTEMAS_E_NUMEROS.md` são o comportamento atual. Mudou um número? É mudança de balanceamento: precisa de decisão do usuário ou de estar registrada como correção de bug.
3. O README.md e o ROADMAP.md da raiz **estão desatualizados** em vários pontos (IDs que não existem, números errados). O código é a fonte da verdade. Ver `DIAGNOSTICO.md` §5.
4. `.agent/rules/workflow.md` é uma regra do agente anterior (Antigravity): manda só executar a etapa `[EM ANDAMENTO]` do ROADMAP e parar até a palavra "APROVADO". O guia de reestruturação substitui esse fluxo para o trabalho de overhaul; atualize esse arquivo na Fase 0 com aprovação do usuário.
   `.agent/rules/git-sync.md` (do dono do repositório, 13/12/2026) manda commitar direto na `main` com títulos em português. Isso conflita com o fluxo do guia (branch + PR, Conventional Commits em inglês); o conflito está registrado em `docs/STATUS.md` como decisão pendente.
5. Mantenha esta base atualizada: quem mudar comportamento, atualize o arquivo correspondente aqui no mesmo PR.
