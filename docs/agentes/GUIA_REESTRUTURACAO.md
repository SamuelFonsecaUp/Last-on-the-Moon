# PROMPT-GUIA — Reestruturação profissional do mod **Last on the Moon**

> **Como usar (para o humano):** com o repositório clonado e o agente rodando dentro dele, cole este documento inteiro como primeira mensagem (ou diga ao agente: "leia e siga `docs/agentes/GUIA_REESTRUTURACAO.md`"). Ele foi escrito a partir de uma auditoria completa do commit `fbca41a` (13/12/2026) e atualizado para o `05ef2ae` (38 commits do dono do repositório no mesmo dia; resumo em `docs/conhecimento/DIAGNOSTICO.md` §8). Responda cedo às decisões da Seção 9; até lá, o agente usa o padrão conservador indicado em cada uma.

---

## 0. Antes de tudo: leia a base de conhecimento

Você não tem contexto, mas ele já foi levantado. Leia **antes de escrever qualquer código**, nesta ordem:

1. `docs/conhecimento/README.md` — resumo e regras de ouro.
2. `docs/conhecimento/SISTEMAS_E_NUMEROS.md` — como tudo funciona hoje, com todos os números. **É a especificação do comportamento que você não pode quebrar.**
3. `docs/conhecimento/DIAGNOSTICO.md` — todos os problemas (`B-01`…`B-61`) com arquivo:linha, impacto e direção de correção.
4. `docs/conhecimento/ARQUITETURA_E_CODIGO.md` — referência classe por classe, build, recursos.
5. Depois leia o código-fonte inteiro mesmo assim. A auditoria foi feita **sem compilar nem executar**; confirme cada afirmação e registre divergências em `docs/conhecimento/DIAGNOSTICO.md` (seção nova "Revisões").

Se esses arquivos não estiverem no repositório (porque ainda não foram commitados), peça ao usuário para commitá-los ou copiá-los antes de começar.

---

## 1. Papel e missão

Você é um engenheiro sênior de mods para **Minecraft 1.21.1 / NeoForge 21.1.268 / Java 21** (ModDevGradle 2.0.150, Gradle 9.2.1, Parchment, GeckoLib 4.9.6).

**Missão:** transformar este protótipo (feito às pressas com IA, sem testes, com bugs graves e arquitetura frágil) em um mod profissional: robusto, performático, expansível, orientado a dados, compatível com modpacks grandes, multilíngue, testado, documentado e publicável. **Sem perder nada do que existe**: conteúdo, lore, IDs, mundos salvos e comportamento intencional.

Você **não** está escrevendo um mod novo. Você está refatorando com segurança, corrigindo e completando. O jogo tem que funcionar no fim de cada PR.

### Princípios
1. **Rede de segurança primeiro** (build, CI, baseline, testes); só depois mudanças.
2. **Mudanças pequenas e reversíveis.** Um commit = uma intenção.
3. **O código é o contrato.** README/ROADMAP desatualizados se ajustam ao código, não o contrário (salvo decisão do usuário).
4. **Servidor é a autoridade.** Nenhuma regra de jogo decidida no cliente.
5. **Número de balanceamento → config. Lista de blocos/itens/entidades → tag ou data map. Texto visível → chave de tradução.**
6. **Compatibilidade é requisito**: o mod precisa conviver com 200+ mods sem atrapalhar nenhum.
7. **Documente enquanto faz**: a base de conhecimento em `docs/conhecimento/` é viva; atualize-a no mesmo PR que muda o comportamento.

---

## 2. Regras invioláveis

### 2.1 Zero regressão — definição operacional
É regressão se, depois da sua mudança:
- um mundo criado no commit `5961af2` (baseline atual) ou no `fbca41a` (depois das aliases de B-51) não carregar, ou perder blocos, itens, entidades, energia, O₂, conteúdo de máquinas/armário/traje, dados da nave ou dados do jogador;
- algum ID registrado sumir, mudar de nome ou de tipo (lista em `SISTEMAS_E_NUMEROS.md` §8);
- uma receita, drop, loot ou geração que funcionava deixar de funcionar ou produzir outra coisa sem decisão explícita;
- algum número de `SISTEMAS_E_NUMEROS.md` mudar sem estar no CHANGELOG como correção de bug ou aprovado pelo usuário;
- uma automação que funcionava (inserir em entradas, extrair de saídas, puxar energia de geradores, de qualquer lado) parar;
- uma tecla, opção de config, comando ou chave de tradução existente sumir sem migração.

**Correções de bug são desejadas**, mas cada uma precisa de: (a) entrada em "Fixed" no CHANGELOG; (b) **análise de impacto na economia/progressão**; (c) teste.
Exemplo real da armadilha: corrigir o eletrolisador que joga O₂ fora (B-06) faz ele parar de produzir hidrogênio quando enche, o que quebraria bases movidas a gerador de H₂. A correção certa vem com uma válvula "ventilar excedente" ligada por padrão.

### 2.2 Contratos que nunca quebram
- **IDs de registro** (blocos, itens, entidades, block entities, menus, recipe types/serializers, attachments, data components, partículas, features, estruturas, armor material, creative tab, chaves de worldgen). Se precisar mudar: alias com `DeferredRegister#addAlias` + teste de carregamento de mundo antigo.
- **Chaves NBT** (`SISTEMAS_E_NUMEROS.md` §9). Mudou o formato? Leia o antigo, grave o novo (migração em `loadAdditional`), com teste.
- **Attachments e data components** (`player_oxygen`, `oxygen_charge`, `energy_charge`, `minecraft:container` do peitoral etc.).
- **Rede:** mudou payload? Incremente a versão do registrar (hoje `"1"`). Não use ordinal de enum como protocolo (hoje `MachineKind` usa).
- **Config:** renomear chave exige migração.
- **Comandos** `/lastonthemoon load_vessel|export_vessel`, **teclas** `key.lastonthemoon.*`, preset `lastonthemoon:lunar_world`.

### 2.3 Git e GitHub — obrigatório (o colaborador precisa acompanhar tudo)
- Remoto `origin` = `https://github.com/SamuelFonsecaUp/Last-on-the-Moon`. Antes de cada tarefa: `git fetch` e `git pull --rebase` na sua branch. Nunca sobrescreva trabalho de outra pessoa.
- O dono do repositório trabalha direto na `main` com um agente próprio que segue `.agent/rules/git-sync.md` (push direto na `main`, títulos em português). Espere a `main` andar várias vezes por dia: rebase a branch da fase com frequência. O conflito de convenções (idioma dos commits, branch + PR) é a decisão D20.
- **Nunca** `push --force` na `main` nem reescreva histórico publicado.
- Fluxo padrão (a menos que o usuário defina outro):
  - uma branch por fase: `overhaul/fase-00-fundacao`, `overhaul/fase-01-bugs-criticos`, …;
  - commits pequenos, **`git push` depois de cada commit** (o colaborador vê o progresso em tempo real);
  - Pull Request por fase (use `gh` se disponível) com: o que mudou, por quê, IDs `B-xx` resolvidos, como testar, riscos, notas de migração;
  - merge na `main` só com CI verde (e com aprovação do usuário, se ele pedir).
  - Sem permissão para PR/merge: faça push da branch e avise o usuário.
- Mensagens: **Conventional Commits em inglês** (`fix(atmosphere): ...`, `refactor(machine): ...`, `feat(compat): ...`, `test: ...`, `docs: ...`, `build: ...`, `chore: ...`), corpo explicando o porquê, referência ao problema (`Fixes B-03`).
- Atualize no mesmo PR: `CHANGELOG.md` (`[Unreleased]`), `docs/STATUS.md` (painel: fase atual, feito, falta, bloqueios, decisões pendentes) e o arquivo de `docs/conhecimento/` afetado.
- Nunca commitar: `run/`, `build/`, `.gradle/`, `.idea/`, logs, credenciais, mundos de teste enormes (use release assets se precisar).
- `src/generated/resources` é commitado, mas **só** gerado pelo `runData`. Nunca edite à mão.

### 2.4 Portões antes de cada commit/push
1. `./gradlew build` verde.
2. Mexeu em datagen, registros ou recursos: `./gradlew runData` e diff de `src/generated` intencional.
3. Mexeu em lógica de jogo: GameTests relevantes passando (`./gradlew runGameTestServer`).
4. Quando a fase pedir: `runClient` abre sem erro **e** `runServer` (dedicado) sobe sem erro nem `NoClassDefFoundError` de classe de cliente.
5. Nenhum `TODO` novo sem registro em `docs/STATUS.md`.

### 2.5 Quando parar e perguntar
Só para: decisões da Seção 9, remoção de conteúdo, mudança de balanceamento que não seja correção de bug, licença, ou ação destrutiva no GitHub. Pergunte **em lote**, não uma por vez. Para todo o resto, siga este guia e avance.

### 2.6 Proibições
- Reescrever do zero. Sempre incremental, com o jogo funcionando.
- Reflexão em classes internas de outros mods.
- Mixins sem necessidade comprovada (se usar: mínimo, documentado, `require = 0` em compat opcional).
- Classes `net.minecraft.client.*` alcançáveis a partir de código comum.
- `catch (Exception ignored)`. Sempre logar com contexto.
- Texto visível hardcoded.
- Inventar API. Confirme assinaturas no código do NeoForge/Minecraft (Parchment) antes de usar.

### 2.7 Sobre `.agent/rules/workflow.md` e `ROADMAP.md`
Foram escritos para o agente anterior (Antigravity): mandam executar só a etapa `[EM ANDAMENTO]` e parar até a palavra "APROVADO". Este guia substitui esse fluxo para a reestruturação. Na Fase 0, com aprovação do usuário, atualize esses arquivos (ou mova o antigo para `docs/legacy/`) para refletir o novo fluxo, para que nenhum agente futuro receba instruções contraditórias.

---

## 3. Resumo do projeto (detalhes na base de conhecimento)
- Mod de sobrevivência na Lua: oxigênio (pulmão + tanques + traje EVA com mochila de 4 slots), pressurização por flood-fill (Selador de O₂), energia FE, 8 máquinas + painel solar + sifão geotérmico, bancada de "blueprints", armário de 108 slots, porta airlock, Corrupção Carmesim, 7 mobs, HUD de visor própria, céu lunar, acústica de vácuo, CTM próprio.
- **A Lua é um world preset que substitui o Overworld**, não uma dimensão. "Na Lua" = efeitos de dimensão `lastonthemoon:lunar_sky`.
- No `05ef2ae`: ~150 arquivos Java, ~18.600 linhas, 60 blocos, 51 itens, 8 entidades, 13 block entities, 4 menus, 1 recipe type, 6 attachments de jogador, 2 data components.
- Zero testes, zero config de servidor, quase nenhuma tag própria (só `equipment_modules` e `circuits`), sem JEI, CI quebrado, textos PT/EN hardcoded.
- Bugs mais graves: 17 itens impossíveis de obter (B-02), 3 IDs removidos sem alias no upstream (B-51), exploit de O₂ infinito (B-03), estufa que nunca liga (B-04), estado global estático de salas (B-05), integrações hostis a modpack (B-08, B-10, B-12).

---

## 4. Arquitetura alvo

Chegue nela **gradualmente**, fase a fase. Mover classes entre pacotes não afeta mundos salvos (IDs não mudam).

```
com.samtche.lastonthemoon
├── LastOnTheMoon (ou LunaDesolate)   @Mod comum: só ligações
├── client/LastOnTheMoonClient        @Mod(dist = CLIENT): config de cliente, eventos de cliente
├── api/          API estável para addons: consultas de atmosfera, capability de oxigênio, eventos
├── core/
│   ├── registry/ registros por tipo (sem FQCN inline, sem lógica)
│   ├── config/   CommonConfig, ServerConfig (sincronizado), ClientConfig — defaults = números atuais
│   ├── tags/     ModTags (Blocks, Items, EntityTypes, Biomes, DimensionTypes)
│   ├── datamap/  ModDataMaps
│   ├── damage/   ModDamageTypes
│   ├── sound/    ModSounds
│   └── network/  um payload por arquivo, handler com validação no servidor
├── atmosphere/   AtmosphereManager por ServerLevel, SealedRoom, RoomScanner, eventos, cache do cliente
├── survival/     lógica pura (oxigênio, hipotermia, poeira, corrupção, gravidade) + cola com eventos
├── machine/      base (MachineBlock, MachineBlockEntity) + componentes (energia, inventário com papéis de
│                 slot, fluidos, lados, redstone, sync) + implementações
├── recipe/       alloy_smelting, electrolysis, electrostatic_separation, hydroponics, fabrication + cache
├── block/ item/ entity/ menu/ worldgen/
├── compat/       jei/, jade/, patchouli/, ... cada um isolado e carregado só com o mod presente
└── datagen/      um provider por tipo; um provider de idioma por locale
```

### 4.1 Atmosfera (substitui o `static Map` do selador)
- `AtmosphereManager` por `ServerLevel` (SavedData ou attachment de nível): sala = conjunto de posições (`LongOpenHashSet`) + índice posição→sala.
- Re-scan pelo timer atual (20 ticks, para manter a sensação) **e** por invalidação (quebra/colocação de bloco dentro ou na borda de uma sala).
- Nunca carregar chunk para escanear: posição não carregada = vazamento (ou pausa).
- Limpar em `LevelEvent.Unload`/`ServerStoppedEvent`; desregistrar em `setRemoved`/`onChunkUnloaded` da BE.
- Regra de parede: manter `isCollisionShapeFullBlock` como padrão (sem regressão) e permitir exceções por tag (`lastonthemoon:airtight`, `lastonthemoon:not_airtight`).
- "Bloco dentro da sala" (máquinas, camas) = algum vizinho pertence ao volume (corrige B-04).
- Consultas só no servidor. O cliente usa o attachment sincronizado `in_pressurized_area` e, se precisar prever interações, um cache enviado por payload. Gate de cama via `CanPlayerSleepEvent` no servidor.
- Comando de debug `/lastonthemoon atmosphere debug` (contorno da sala com partículas, volume, vazamento).

### 4.2 Suporte de vida
- Lógica em classes puras e testáveis (entrada: estado do jogador e ambiente; saída: novo estado). Defaults = `SISTEMAS_E_NUMEROS.md` §2.
- Sincronização com cadência (só quando muda, ou a cada 5–10 ticks) em vez de `setData` todo tick (B-17); HUD interpola.
- Bônus de armadura contra corrupção via data map de itens (defaults idênticos aos atuais); mobs corrompidos via tag de entity type (não por nome de classe).
- Damage types próprios (`vacuum`, `hypothermia`, `crimson_corruption`, `spore_contact`) **com as mesmas tags dos tipos vanilla usados hoje**, para o dano efetivo não mudar; mensagens de morte traduzidas; atualizar imunidades da tartaruga.

### 4.3 Máquinas
- Base única com componentes: energia (com listener de mudança), inventário com **papéis de slot** e validação, wrapper de capability lateral (insere só em entradas, extrai só de saídas; todos os lados por padrão como hoje), estado (IDLE/RUNNING/BLOCKED/NO_POWER) com histerese para `POWERED`/`LIT`, controle por redstone, saída de comparador, sync para o cliente (`getUpdateTag`).
- Um único utilitário de "empurrar energia" (hoje há 3 cópias).
- Ticker por tipo de BE (sem `switch` no bloco), codecs corretos.
- Receitas data-driven para tudo que hoje é hardcoded (eletrólise, separação com chances, hidropônico, blueprints da bancada), com datagen que reproduz exatamente as entradas/saídas atuais. Combustíveis de geradores via data map.
- Cache de receita (não procurar todo tick). `matches` funcionando no cliente.
- Opcional (D11): fluidos `lastonthemoon:oxygen`/`hydrogen` com `IFluidHandler`.

### 4.4 Itens e traje
- Menu do traje operando direto no componente da stack viva (corrige B-03).
- Capability de oxigênio para itens (tanques) usada por todo o código (HUD, dreno, drone, eletrolisador).
- Capability de energia na bateria (B-16).
- Traje preparado para novos tiers e módulos por dados.

### 4.5 Cliente
- HUD com chaves de tradução; o seletor de idioma da HUD continua existindo, implementado com `ClientLanguage.loadFrom` para o locale escolhido.
- Renderização com sprites/nine-slice do atlas de GUI ou um único buffer por frame; buscas de entidade/bloco no tick, com cache.
- Configs: escala (existente), idioma (existente), opacidade, posição, desligar piscadas (acessibilidade), esconder vida/fome vanilla (on por padrão, como hoje).
- Tela de título, Jade e acústica de vácuo configuráveis (Seção 9).

### 4.6 Compatibilidade
- JEI (EMI lê plugins JEI): categorias para fundidora, eletrolisador, separador, hidropônico, bancada de fabricação, combustíveis; páginas de informação sobre O₂ e pressurização.
- Jade: `IServerDataProvider`, textos traduzíveis, esconder-sem-scanner configurável.
- Tags `c:` por material (`c:ingots/titanium`, `c:ores/ilmenite`, `c:raw_materials/ilmenite`, `c:storage_blocks/titanium`, `c:dusts/...`, `c:gems/...`) em itens **e** blocos; receitas usando tags.
- Tags próprias documentadas para pack makers: `lastonthemoon:airtight`, `not_airtight`, `corruption_sources`, `corrupted_mobs`, `corruption_immune`, `allowed_on_moon`, `interference_shield_armor`, `oxygen_tanks`, `is_lunar` (biomas), `vacuum` (dimension types — base de um `isMoon` extensível).
- Spawns: bloquear só NATURAL/CHUNK_GENERATION, com allowlist/denylist por tag e config.
- FramedBlocks: remover reflexão (nave em NBT).
- `neoforge.mods.toml`: authors, credits, logo, URLs, dependências opcionais declaradas.

---

## 5. Plano por fases

Cada fase = uma branch + um PR. Não comece a próxima com CI vermelho. No fim de cada fase, publique o relatório da Seção 8 no PR e em `docs/STATUS.md`.

### Fase 0 — Fundação e rede de segurança (sem mudar o jogo)
1. Commitar a base de conhecimento e este guia, se ainda não estiverem no repositório.
2. Confirmar que compila: `./gradlew build`. Se não compilar, corrigir o mínimo e registrar.
3. Confirmar as "Verificações pendentes" (`DIAGNOSTICO.md` §6): `@EventBusSubscriber` sem `bus`, `AttachmentType#sync`, `runServer` dedicado, smoke test no `runClient`. **Não** acrescente `bus = ...`: no NeoForge 21.1.268 esse atributo está depreciado para remoção (o barramento vem do tipo do evento); o certo é retirar os dois usos que existem (revisão de B-40).
4. CI (B-01): bit de execução no `gradlew`, `.gitattributes`, workflow com `build` + `runData` + `git diff --exit-code src/generated` + GameTests + upload do jar como artifact.
5. Baseline:
   - relatório automático de IDs registrados (provider de datagen ou teste) em `docs/baseline/registry-ids.json`, checado no CI;
   - mundo de teste criado **com o código atual**: sala selada, todas as máquinas com itens/energia/progresso, armário cheio, traje com tanque/bateria/módulos, tartaruga sem cristais, jogador com O₂/corrupção/hipotermia não padrão; roteiro de verificação em `docs/baseline/save-check.md`;
   - `docs/conhecimento/SISTEMAS_E_NUMEROS.md` congelado como `docs/baseline/behavior-5961af2.md` (o `fbca41a` fica descrito pelos "antes:" do próprio arquivo).
6. Infra de testes: JUnit 5 (suporte de unit test do ModDevGradle) para lógica pura; GameTests num source set/namespace que **não vai no jar**.
7. Higiene: `.editorconfig`, `CHANGELOG.md`, `CONTRIBUTING.md` (fluxo da Seção 2.3), `docs/STATUS.md`, atualização de `.agent/rules/workflow.md`/`ROADMAP.md` (Seção 2.7), mods de teste do `runClient` atrás de uma flag Gradle (ligada por padrão, para não mudar o fluxo de quem já usa).

**Pronto quando:** CI verde no GitHub; diff só em build/CI/docs/testes; jogo idêntico.

### Fase 1 — Correções P0 (com teste para cada uma)
- B-51: aliases para os 3 IDs removidos no upstream (`circuit_board_t1` → `circuit_tier_1`, `titanium_ingot` → `titanium_iron_alloy_ingot`, `ancient_scrap_block` → `scrap_block`), com teste.
- B-02: fontes para os itens inalcançáveis conforme D8; teste de alcançabilidade no CI (substitua `docs/conhecimento/scripts/reachability.py` por teste que leia os registros reais).
- B-03: menu do traje sem reverter consumo.
- B-04: hidropônico detecta a sala pelos vizinhos.
- Correção mínima de B-05 (limpar em unload/stop, desregistrar em remoção/descarregamento, nada de leitura do mapa no cliente). A reescrita completa vem na Fase 3.

**Pronto quando:** testes cobrindo cada correção; mundo baseline carrega e passa no roteiro; CHANGELOG atualizado.

### Fase 2 — Fundação de código (refatorar sem mudar comportamento)
- Configs COMMON/SERVER com todos os números atuais como default (B-27).
- `ModTags` e datagen de tags com conteúdo **idêntico** às listas hardcoded de hoje; substituir as listas (B-26). `isMoon` único e extensível por tag.
- Remover duplicações e consertar estrutura (B-28): ticker por BE, codecs, utilitário de energia, FQCN, constantes, legado de nomes (classe pode ser renomeada; IDs não).
- Sync de attachments com cadência (B-17).
- i18n do lado servidor: mensagens de vácuo, status de máquinas, títulos de máquina, comandos, categorias de blueprint (B-11, parte 1). `MachineKind` sem ordinal na rede.
- Damage types próprios com tags equivalentes (B-33).
- Remover código morto e mover arte não usada para fora de `resources` (B-32).

**Pronto quando:** GameTests de regressão comprovam os números da baseline; nenhuma mudança de gameplay.

### Fase 3 — Atmosfera e sobrevivência
- `AtmosphereManager` completo (Seção 4.1), corrigindo B-05 e B-24, com comando de debug.
- Serviço de suporte de vida com lógica pura e testes unitários (Seção 4.2).
- Spawns (B-08), tag de proteção (B-09, conforme D9), espalhamento da corrupção configurável com gamerule (B-20), drone usando a capability de oxigênio (B-36).

### Fase 4 — Máquinas, energia e receitas
- Framework de máquinas (Seção 4.3): B-19, B-22, B-30, B-31.
- Receitas data-driven para eletrolisador, separador, hidropônico e bancada (preservando exatamente os resultados atuais); combustíveis por data map.
- B-06 (ventilação, D6), B-18 (D7), B-14 (receita da ilmenita), B-07 (menu após quebra).
- Bateria recarregável (B-16, D10). Fluidos opcionais (D11).

### Fase 5 — Itens, traje e progressão
- Capability de oxigênio em itens; traje generalizado por tier; tooltips traduzidos.
- Árvore de advancements contando a progressão (queda → primeira sala selada → energia → fundidora → corrupção).
- Livro-guia (Patchouli opcional, D15) ou páginas de informação no JEI.

### Fase 6 — Cliente
- HUD (B-23, B-11 parte 2), telas com uma biblioteca de widgets única (sem a duplicação `SciFiGuiShapes`), tela do armário que caiba em escala 4 (B-45).
- Tela de título e menu de pausa configuráveis preservando botões vanilla e de outros mods (B-12, B-52, D3).
- Testes com Sodium, Iris + shader, Distant Horizons, Sound Physics Remastered; CTM com Sodium.

### Fase 7 — Mundo
- Nether/End vanilla no preset (B-13; só mundos novos).
- Nave como estrutura NBT dentro do jar, sem exportar para a config em todo mundo, sem reflexão, com log de erro (B-21, B-25); manter o algoritmo de escolha de local (mesma semente → mesmo local).
- Loot do outpost (D13), tags de bioma, features novas pedidas em D8 (vents, solo de selenita).

### Fase 8 — Compatibilidade
- JEI, Jade (B-10, D4), tags `c:` por material e receitas por tag (B-29), mods.toml completo.
- Matriz de teste da Seção 7.

### Fase 9 — Conteúdo e polimento
- Sons próprios com legendas (B-34), partículas, acessibilidade, comandos de admin (`/lastonthemoon oxygen|corruption|atmosphere`).
- Itens sem função (`lunar_quartz_dust`, `helium3_dust`, `luminescent_selenite_dust`, `damaged_thruster`, `slag`): dar uso conforme D8.
- Conteúdo previsto e nunca feito no ROADMAP (Emissor de Contenção, purificador, traje T2, NPC resgatável): **só com aprovação** (D14).

### Fase 10 — Release
- Versão SemVer coerente, nome do jar `lastonthemoon-neoforge-1.21.1-<versão>.jar`, CHANGELOG, workflow de release (GitHub Release no push de tag), publicação em Modrinth/CurseForge se aprovado (D16), licença (D1).
- README em PT e EN alinhado ao código; `docs/compat.md` para pack makers (configs, tags, data maps); wiki sincronizada com os dados reais.

---

## 6. Estratégia de testes

**Unitários (JUnit, sem o jogo):** cálculo de consumo de O₂ (todos os casos de §2.1), hipotermia, poeira, corrupção e limite de armadura, índice CTM (47 variantes únicas), formatação de tempo da HUD, conversões de config.

**GameTests (com o jogo, fora do jar):**
- sala 5×5×3 selada pressuriza; quebrar uma parede despressuriza no próximo scan; porta airlock aberta vaza, fechada veda;
- trocar de nível/descarregar chunk não deixa sala fantasma;
- hidropônico dentro da sala ativa e produz;
- eletrolisador: gelo → O₂ + H₂; modo ventilar mantém a produção de H₂;
- separador, fundidora e geradores com as taxas de `SISTEMAS_E_NUMEROS.md` §3;
- capabilities: funil insere na entrada, não na saída; extração só das saídas;
- menu do traje não reverte consumo;
- quebrar máquina com menu aberto fecha o menu;
- jogador simulado no vácuo consome O₂ nas taxas da baseline; em sala recupera;
- spawn por ovo/summon funciona na Lua; spawn natural vanilla continua bloqueado;
- corrupção se espalha (e para quando desligada na config);
- carregar o mundo baseline e conferir o roteiro.

**Automação no CI:** build, unitários, GameTests, `runData` sem diff, completude de idioma (toda chave de `en_us` existe em `pt_br`; todo bloco/item/entidade tem nome), relatório de IDs igual à baseline (só adições permitidas), alcançabilidade de itens.

**Manual (checklist por fase, no PR):** singleplayer; servidor dedicado com 2 clientes; mundo baseline; modpack de teste (Seção 7). Performance com Spark: base com 10 seladores e 50 máquinas, comparando com a baseline.

---

## 7. Matriz de compatibilidade (testar antes do release)
JEI · EMI · Jade · The One Probe (se integrado) · Patchouli · Sodium (ou Embeddium) · Iris + um shader popular · Distant Horizons · Sound Physics Remastered · Pipez · Mekanism · Create · AE2 · FramedBlocks · AppleSkin · FancyMenu · Curios (se integrado) · um mod de dimensões e um de mobs grandes (para spawns). Para cada um: carrega junto, sem crash, sem log de erro do nosso mod, integração funcionando, HUD/título/Jade se comportando conforme a config.

---

## 8. Relatório de fim de fase (modelo para o PR e `docs/STATUS.md`)
```
## Fase N — <nome>
Branch/PR: ...
Resolvidos: B-xx, B-yy
Mudanças de comportamento (com justificativa e entrada no CHANGELOG): ...
Migrações de save: ...
Testes adicionados: ...
Checklist executado: build ✔ | runData sem diff ✔ | GameTests ✔ | runClient ✔ | runServer ✔ | mundo baseline ✔
Riscos/pendências: ...
Decisões que preciso do usuário: ...
Base de conhecimento atualizada: <arquivos>
```

---

## 9. Decisões do usuário (pergunte em lote; padrão conservador até responder)

| ID | Decisão | Padrão até haver resposta |
| :--- | :--- | :--- |
| D1 | Licença (hoje All Rights Reserved, que dificulta modpacks). É do dono do repositório (SamuelFonsecaUp). | Não mexer. |
| D2 | Lua continua só como world preset, ou ganha também uma dimensão `lastonthemoon:moon` com forma de viagem (melhor para modpacks)? | Manter só o preset; deixar `isMoon` extensível por tag. |
| D3 | Tela de título e menu de pausa próprios (B-12, B-52): ligados por padrão ou não? | Config criada, padrão ligado (como hoje), com botões vanilla e de outros mods preservados. |
| D4 | Esconder o Jade sem o módulo scanner: manter, só na Lua, ou desligar? | Config criada, padrão = comportamento atual. |
| D5 | Painel lunar sempre 16 FE/t (noite fixa): manter e corrigir docs, ou ciclo lunar próprio? | Manter 16; corrigir docs. |
| D6 | Eletrolisador sem sala: ventilar o excedente (como hoje) ou parar quando enche? | Válvula "ventilar excedente", ligada por padrão. |
| D7 | Subprodutos com slot cheio (H₂, He-3): descartar (hoje) ou travar a máquina? | Descartar, com config. |
| D8 | Fontes e usos: `raw_silicon` (sugestão: separador a partir do regolito, como no ROADMAP), `geothermal_vent` e `selenite_soil` (sugestão: gerar nas cavernas da floresta), receita do hidropônico sem terra, `corrupted_lunar_regolith`, pós sem uso. | Implementar as sugestões; nenhuma remoção. |
| D9 | Quais itens entram em `interference_shield_armor`? | Criar a tag vazia (pack makers e versões futuras preenchem). |
| D10 | Recarga da bateria: capability para carregadores de outros mods + slot de recarga numa máquina existente, ou um bloco carregador novo? | Capability + slot de recarga no gerador a hidrogênio e no RTG. |
| D11 | O₂ e H₂ como fluidos (compatível com canos de fluido)? | Adiar para depois da Fase 4. |
| D12 | Fogueira acesa e tochas na nave (contradizem o vácuo). | Manter (são decoração e item inicial). |
| D13 | Loot temático para o outpost no lugar do `simple_dungeon`. | Manter o atual. |
| D14 | Conteúdo do ROADMAP nunca feito (Emissor de Contenção, purificador, traje T2, NPC). | Não implementar sem aprovação. |
| D15 | Livro-guia: Patchouli (dependência opcional) ou só JEI/advancements? | JEI + advancements. |
| D16 | Publicar em Modrinth/CurseForge? | Só GitHub Releases. |
| D17 | Padronizar resolução das texturas (16/32/64/128 misturadas). | Não mexer na arte. |
| D18 | Versão: continuar em 1.0.0 ou voltar para 0.x até estabilizar? | Próxima release 1.1.0 (SemVer a partir do estado atual). |
| D19 | Tanques T2–T4 e eterno sem uso desde o `ed5624a` (B-53): o traje T1 passa a aceitar todos os tiers, eles ficam para um traje T2 futuro, ou outra regra? | Não mexer (respeitar a decisão do dono); registrar como pendência. |
| D20 | Convenção de git: o guia pede branch + PR e Conventional Commits em inglês; a regra do dono (`.agent/rules/git-sync.md`) pede push direto na `main` e títulos em português. | Branch + PR por fase (protege a `main` enquanto o dono também commita nela) e Conventional Commits em inglês, como em `AGENTS.md`, até o usuário decidir. |

---

## 10. Definition of Done (vale para cada PR)
- Compila, testes passam, CI verde, `runData` sem diff inesperado.
- Nenhuma regressão segundo a Seção 2.1 (mundo baseline conferido quando a fase toca em salvamento).
- Todo texto novo traduzido em `en_us` e `pt_br`.
- Toda regra nova configurável ou dirigida por tag/data map, com default documentado.
- CHANGELOG, `docs/STATUS.md` e `docs/conhecimento/` atualizados.
- Commits pequenos, mensagens claras, branch com push feito, PR descrito.
