# Diagnóstico completo (snapshot `fbca41a`, atualizado para `05ef2ae`)

> As linhas `Arquivo.java:N` são do `fbca41a`, salvo indicação. As mudanças do upstream até o `05ef2ae` estão resumidas na §8 "Revisões".

Severidade:
- **P0** — quebra progressão, permite exploit, inutiliza sistema inteiro ou quebra a infraestrutura.
- **P1** — bug funcional sério, incompatibilidade com modpack/multiplayer, i18n quebrado.
- **P2** — arquitetura, performance, manutenibilidade.
- **P3** — polimento e consistência.

Cada item: **evidência** (onde), **impacto**, **direção de correção** e, quando houver, **cuidado de regressão**. Os IDs `B-xx` são usados pelo guia de reestruturação e devem ser citados nos commits (`Fixes B-03`).

---

## 1. P0

### B-01 — CI quebrado
- **Evidência:** `git ls-files -s gradlew` → modo `100644`. O workflow roda `./gradlew build` no Ubuntu.
- **Impacto:** todo push/PR falha com "Permission denied"; não existe verificação automática.
- **Correção:** `git update-index --chmod=+x gradlew`; `.gitattributes` com `gradlew text eol=lf` e `*.bat text eol=crlf`; ampliar o workflow (ver guia, Fase 0).

### B-02 — Progressão bloqueada: 17 itens impossíveis de obter em sobrevivência (`d45fdaf`; eram 15 no `fbca41a`)
- **Fase 1, em andamento (D8 decidida pelo usuário):** solo de selenita e vents geotérmicos geram nas cavernas da floresta (`ore_selenite_soil`, `ore_geothermal_vent`). Com os vents, o sifão geotérmico vira a primeira fonte de energia sem circuito (todos os outros geradores exigem silício ou circuito, e o silício exige a fundidora ligada). Inalcançáveis: 34 → 15. Separador: poeira lunar → silício bruto (+25% pó de quartzo) e cristal de He-3 → pó de He-3. Inalcançáveis: 15 → 2. Receitas da estufa com musgo lunar e do regolito corrompido (8 regolito + 1 cristal carmesim). ✔ **Resolvido na Fase 1: nenhum item inalcançável**, e o `SurvivalReachabilityTest` impede que volte a acontecer.
- **Evidência:** análise de alcançabilidade (antes `scripts/reachability.py`; desde a Fase 1, o teste `SurvivalReachabilityTest`, que também modela bancadas e ferramentas e revelou o B-58) sobre todas as receitas, loot tables, saídas de máquina, blueprints, baú inicial, blocos da nave/outpost e loot vanilla `simple_dungeon`, considerando que no preset lunar não há terra, água, lava, mobs vanilla nem Nether acessível.

| Item | Por que não dá para obter |
| :--- | :--- |
| `raw_silicon` | nenhuma receita, loot ou máquina produz. É ingrediente de 8 receitas (9 no `fbca41a`). |
| `oxygen_tank_tier2` | receita exige `raw_silicon` |
| `oxygen_tank_tier3`, `oxygen_tank_tier4`, `oxygen_tank_eternal` | cada um exige o tier anterior |
| `rebreather_module`, `visor_lamp_module`, `grav_damper_module`, `seismic_ping_module` | receitas exigem `raw_silicon` |
| `hydroponic_planter` | receita exige `minecraft:dirt`, que não existe na Lua |
| `geothermal_vent` | não gera no mundo e não tem receita → o `geothermal_siphon` (craftável) é inútil |
| `selenite_soil` | não gera e não tem receita |
| `corrupted_lunar_regolith` | não gera (as regras de superfície usam `corrupted_regolith`) e não tem receita |
| `lunar_quartz_dust`, `helium3_dust` | sem fonte. Desde o `fe339ac`/`8ac906e` têm uso (circuitos T4/T5; `helium3_dust` → `helium3_crystal` na fornalha) |
| `circuit_tier_4`, `circuit_tier_5` | exigem `lunar_quartz_dust` / `helium3_dust` (novos no `fe339ac`) |

  Além disso: `basic_eva_helmet` e `oxygen_tank_basic` só existem **uma vez** (baú inicial). As receitas deles exigem `raw_silicon`; se o capacete quebrar por durabilidade, o jogador perde a HUD para sempre. Desde o `ed5624a` o slot de O₂ do traje só aceita `oxygen_tank_basic`, então perder esse único tanque deixa o jogador só com o pulmão. A receita de `lunar_glass` na bancada de trabalho também exige `raw_silicon` (a bancada de fabricação tem caminho alternativo). `luminescent_selenite_dust` (drop de 3 mobs), `damaged_thruster` (drop do drone) e `slag` (subproduto) não têm uso em nenhuma receita.
  Fontes frágeis (alcançáveis, mas finitas ou aleatórias): `minecraft:redstone` (circuito T1 na bancada de trabalho; só do bloco de redstone da nave e do loot do outpost), `minecraft:gold_ingot`/`gold_nugget` (circuitos T2/T3; só do loot `simple_dungeon` do outpost). A bancada de fabricação exige `circuit_tier_1`, então o primeiro circuito precisa vir da receita com redstone; depois a blueprint (silício + sucata + crimson shard) dispensa a redstone.
- **Direção:** adicionar fontes, nunca remover itens. Sugestão alinhada ao design original do ROADMAP (Etapa 5: "1 Regolito → 60% Poeira, 30% Silício Bruto, 10% Fragmento de Gelo"): separador gera `raw_silicon` por chance; gerar `geothermal_vent` e `selenite_soil` nas cavernas da floresta escondida (README os descreve lá); receita alternativa do hidropônico sem terra; fontes para `lunar_quartz_dust` e `helium3_dust` (ex.: subproduto do separador/moagem); fonte renovável de redstone/ouro ou trocar por material lunar. **Decisão do usuário (D8 no guia).** Depois, um teste automatizado de alcançabilidade no CI.

### B-58 — Sem bancada de trabalho, fornalha e primeira picareta na Lua (achado na Fase 1)
- ✔ **Resolvido na Fase 1** conforme D21: receitas `crafting_table_from_lunar_logs` e `stick_from_lunar_log`, `lunar_cobblestone` nas tags de pedra vanilla, picareta de pedra em `CrashedSurveyVesselBuilder.starterKit()` (e no baú de naves vindas de NBT antigo). `SurvivalReachabilityTest` caiu de 71 para 34 itens inalcançáveis; o resto é B-02. Achado junto: todo gerador exige silício ou circuito, exceto o sifão geotérmico, cujos vents não geram (B-02); sem vents não há energia para a fundidora fazer o primeiro silício.
- **Evidência:** `SurvivalReachabilityTest` (modela a bancada que cada receita exige e o nível de ferramenta para colher cada bloco). No preset lunar não existe madeira vanilla (o `lunar_log` não vira tábua e não está em nenhuma tag de item), nem pedregulho, pedra negra ou ardósia, nem terra. O baú inicial tem traje, tanque, bateria, bife e tochas. Basalto, pedregulho lunar, gelo e todos os minérios exigem picareta para dropar (`requiresCorrectToolForDrops`). As únicas bancadas no mundo são o alto-forno e a bancada de fabricação da nave (usáveis no lugar).
- **Impacto:** em sobrevivência não dá para fazer a bancada de trabalho (4 tábuas), a fornalha (8 pedregulhos) nem nenhuma picareta. Ficam impossíveis 38 receitas 3×3 (todas as máquinas, circuitos, tanques, módulos), as receitas só de fornalha (`distilled_water_cell`, `lunar_basalt`, `cracked_lunar_basalt_bricks`) e a colheita de basalto e minérios: 71 dos 103 itens do mod (sem contar os 7 ovos). O script Python não via isso porque tratava toda receita como disponível.
- **Direção (decisão D21 do usuário, 13/12/2026):** receitas com material lunar + kit. 4 `lunar_log` → bancada de trabalho (2×2); `lunar_log` → gravetos; `lunar_cobblestone` nas tags vanilla `#minecraft:stone_crafting_materials` e `#minecraft:stone_tool_materials` (fornalha e ferramentas de pedra); picareta de pedra no baú inicial (só mundos novos; mundos antigos fazem picareta de ferro com o ferro do outpost).

### B-03 — Exploit: O₂ e energia infinitos pelo menu do traje
- ✔ **Resolvido na Fase 1:** o menu usa `SuitContentsContainer`, uma visão ao vivo do componente do peitoral (relê quando o servidor drena, grava a cada mudança, não grava nada ao fechar). GameTests `SuitMenuTests` (o primeiro falha no código antigo: o menu aberto mostra 10.000 FE com a bateria real em 9.940).
- **Evidência:** `EvaSuitMenu` copia o conteúdo do peitoral para um `SimpleContainer` ao abrir e grava essa cópia de volta em todo `setChanged()` e em `removed()` (`EvaSuitMenu.java:50`, `:107`). Enquanto o menu está aberto, o servidor continua drenando o tanque/bateria **no peitoral real** (`PlayerOxygenHandler`).
- **Impacto:** abrir a mochila (tecla C) no vácuo, esperar e fechar restaura o tanque e a bateria ao valor do momento da abertura. Repetível → oxigênio e energia infinitos.
- **Direção:** o menu deve operar diretamente sobre o componente do item vivo (ex.: `ComponentItemHandler` do NeoForge ligado à stack equipada) ou o servidor deve drenar através do mesmo handler do menu aberto. Teste: abrir menu, simular N ticks de dreno, fechar, conferir que o O₂ não voltou.

### B-04 — Estufa hidropônica nunca liga
- ✔ **Resolvido na Fase 1:** `OxygenSealerBlockEntity.isBlockInPressurizedRoom` (o bloco ou um dos 6 vizinhos está no volume) usado pela estufa; `feedOxygenToRoom` usa a mesma regra. GameTests `AtmosphereTests` (estufa numa sala liga e colhe; fora da sala fica desligada; estufa a 11 blocos do selador alimenta a sala).
- **Evidência:** `HydroponicPlanterBlockEntity.java:63` chama `isPositionPressurized(level, pos)` com a posição **da própria máquina**. O conjunto da sala só contém posições sem colisão cheia (`OxygenSealerBlockEntity.java:158`, `:184`); a máquina é bloco cheio → nunca está no conjunto.
- **Impacto:** a etapa 3 de produção de O₂ não funciona (e, por B-02, a máquina nem é craftável).
- **Direção:** "máquina dentro da sala" = algum dos 6 vizinhos pertence ao volume. Mesma regra deve valer para qualquer bloco funcional consultando a atmosfera.

---

## 2. P1

### B-05 — Estado global estático das salas pressurizadas
- ✔ **Correção mínima na Fase 1** (impactos 1, 2, 4 e parte do 3): mapa limpo no unload do nível e no stop do servidor; sala desregistrada no `setRemoved` da BE (quebra e descarregamento de chunk) e reescaneada no primeiro tick após carregar; `isPositionPressurized`/`isBlockInPressurizedRoom`/`feedOxygenToRoom` não leem nada no cliente; `LunarEnvironmentHelper.isPressurized(level, pos, ator)` usa no cliente o `in_pressurized_area` sincronizado do jogador. GameTest `removedSealerForgetsItsRoom` (falha no código antigo). **Falta (Fase 3):** `AtmosphereManager` por `ServerLevel`, re-scan por invalidação, não carregar chunks no flood-fill (B-24).
- **Evidência:** `private static final Map<ResourceKey<Level>, Map<BlockPos, Set<BlockPos>>> ACTIVE_ROOMS` (`OxygenSealerBlockEntity.java:34`). Só é limpo quando um selador é quebrado ou perde energia/O₂ no seu próprio tick.
- **Impactos:**
  1. **Salas fantasma entre mundos (singleplayer):** sair do mundo A e abrir o mundo B na mesma sessão mantém as salas de A (a chave é `minecraft:overworld`) → em B, coordenadas que eram salas em A são respiráveis.
  2. **Salas fantasma por chunk descarregado:** se o chunk do selador descarrega, o tick para e a sala fica registrada para sempre.
  3. **Vazamento de memória** em servidores longos.
  4. **Checagens no cliente:** `LunarPhysicsEvents` (`:57`, `:93`, `:114`, `:157`, `:173`, `:192`) roda também no lado cliente e consulta esse mapa. No singleplayer funciona por acidente (mesma JVM, acesso entre threads). Em **servidor dedicado** o mapa do cliente está sempre vazio: o cliente "acha" que tudo é vácuo e cancela localmente camas, âncoras, balde, isqueiro, foguetes e elytra dentro de salas. O pacote ainda vai para o servidor (que decide certo), mas o resultado é dessincronização visual e elytra "travando".
- **Direção:** `AtmosphereManager` por `ServerLevel` (persistido, limpo em unload/stop, desregistro em `setRemoved`/`onChunkUnloaded`), consultas só no servidor; cliente usa estado sincronizado (attachment `in_pressurized_area` já existe) ou cache enviado por payload.

### B-06 — Eletrolisador joga fora O₂ (com armadilha de economia)
- **Evidência:** a cada 10 ticks chama `feedOxygenToRoom(level, pos, 20)` (void) e depois `be.oxygenMb -= 20` (`ElectrolyzerBlockEntity.java:81-82`), haja ou não destino.
- **Impacto:** 40 mB/s destruídos sem sala próxima. **Porém** esse vazamento é o que mantém o eletrolisador processando gelo (com o tanque cheio ele para) e, portanto, produzindo `hydrogen_cell` para o gerador a hidrogênio.
- **Cuidado de regressão:** corrigir só o desconto faria o eletrolisador parar ao encher 10.000 mB e quebraria bases que dependem de H₂. A correção precisa de um modo "ventilar excedente" (ligado por padrão) que preserve o fluxo atual. **Decisão D6.**

### B-07 — Menu de máquina continua aberto depois que a máquina é quebrada
- **Evidência:** `MachineMenu.stillValid` só mede distância (`MachineMenu.java:166`). Os itens vão para o chão em `drops()` (o `Containers.dropContents` consome as próprias stacks do handler, então não há duplicação), mas o handler órfão continua aceitando itens.
- **Impacto:** itens colocados no menu depois da quebra somem ao fechar.
- **Direção:** `stillValid(ContainerLevelAccess, player, bloco)` + checar que a BE ainda existe.

### B-08 — Bloqueio de spawn cancela tudo, não só spawn natural
- **Evidência:** `LunarPhysicsEvents.onEntityNaturalSpawn` (`:203`) usa `FinalizeSpawnEvent` sem filtrar o tipo de spawn: cancela mobs vanilla e de **qualquer outro mod** (MONSTER/CREATURE/AMBIENT/aquáticos) também quando vêm de ovo, `/summon`, spawner, estrutura, evento ou item de invocação.
- **Impacto:** em modpack, bosses e mobs invocados por itens de outros mods não aparecem na Lua; ovos e comandos falham silenciosamente.
- **Direção:** filtrar `NATURAL`/`CHUNK_GENERATION` (e talvez `PATROL`/`EVENT`), allowlist/denylist por tag de entity type (`lastonthemoon:allowed_on_moon`), config.

### B-09 — Proteção contra interferência impossível
- **Evidência:** `ResonanceCystEntity.java:49` cria a tag `lastonthemoon:interference_shield_armor`, usada também em `CorruptionHazardEvents`. Nenhum arquivo de tag existe.
- **Impacto:** nenhum equipamento protege da interferência sônica nem do dano de contato da corrupção.
- **Direção:** criar a tag (datagen) e decidir quais itens entram (D9). Pack makers podem preencher.

### B-10 — Integração com Jade hostil e errada
- **Evidência:** `LunaJadePlugin.java:35` esconde o HUD do Jade inteiro sem capacete EVA + módulo scanner, em qualquer dimensão. O componente lê `isSealed/getOxygenMb` da BE no cliente (`:51-56`), que nunca recebe esses dados (B-22) → mostra sempre "VAZAMENTO DETECTADO / O₂: 2000 mB" no selador e 0 no eletrolisador. Textos PT com `§`.
- **Direção:** `IServerDataProvider` para enviar os dados; textos traduzíveis; comportamento de esconder configurável e, no mínimo, restrito à Lua (D4).

### B-11 — Internacionalização quebrada (textos hardcoded)
- **Evidência (todos visíveis ao jogador):**
  - HUD inteira (`EvaVisorHudOverlay`): ~60 textos com `pt ? "..." : "..."`; sistema de idioma próprio (`ModClientConfig.isPortuguese`, tecla K).
  - Tela de título (`LastTitleScreen`): botões e rodapé PT/EN fixos.
  - Telas: `MachineScreen` (status "VAZAMENTO", "SEM PRESSAO/FE", "CEU BLOQUEADO", "AGUARDANDO CRISTAL", tooltips), `FabricationBenchScreen` ("FABRICAR", "MATERIAIS:", título), `EvaSuitScreen` ("O2", "PWR", "MODS"), `EmergencyLockerScreen` ("EMERGENCY LOCKER // 02-BAY").
  - Títulos de máquina `MachineKind` (PT) usados como `getDisplayName`; categorias de blueprint (PT).
  - Status de clique: `SimpleMachineBlock.sendStatus` (PT), `LunarPanelBlock`/`GeothermalSiphonBlock` (EN).
  - Mensagens de vácuo em `LunarPhysicsEvents` (PT com `§`).
  - Comandos em `ModCommands` (PT).
  - Jade (PT); mensagens de escala/idioma da HUD em `ClientEvents` (EN).
  - Falta a chave `entity.lastonthemoon.spore_projectile` e a chave de config do plugin Jade.
- **Direção:** tudo em `Component.translatable`; `en_us` como fonte; `pt_br` completo; o seletor de idioma da HUD pode continuar existindo implementado com `ClientLanguage.loadFrom(...)` para o locale escolhido (preserva a função sem hardcode); teste de completude de chaves.

### B-12 — Tela de título substituída à força
- **Evidência:** `ClientEvents.java:294` troca qualquer `TitleScreen` por `LastTitleScreen`.
- **Impacto:** conflita com FancyMenu, Drippy Loading Screen e mods que adicionam botões ao menu principal; remove botões vanilla (idioma, acessibilidade, Realms); textos fixos.
- **Direção:** config (padrão = comportamento atual, D3), preservar botões vanilla, traduzir.

### B-13 — Nether e End do preset sem biomas vanilla
- **Evidência:** `ModWorldGen.java:554` e `:561` usam `FixedBiomeSource(lunar_surface)` com noise de Nether/End.
- **Impacto:** fortalezas, bastions, cidades do End e conteúdo de outros mods nessas dimensões não geram.
- **Direção:** usar as definições vanilla do Nether e do End no preset. Afeta só mundos novos (os existentes guardam as dimensões no `level.dat`) — sem regressão para saves.

### B-14 — Conflito de receitas da ilmenita crua — **resolvido no upstream (`3d68366`)**
- **Estado no `d45fdaf`:** `titanium_ingot` foi removido; ilmenita crua e minério de ilmenita dão só `titanium_iron_alloy_ingot`. Resta a remoção do ID sem alias (B-51).
- **Evidência:** `ModRecipeProvider.java:32` e `:47` (e equivalentes de alto-forno) dão `raw_ilmenite` → `titanium_ingot` **e** `raw_ilmenite` → `titanium_iron_alloy_ingot`.
- **Impacto:** a fornalha escolhe uma delas de forma não controlada; a outra fica inacessível pela fornalha.
- **Direção:** decidir qual vale (a liga também sai do separador e da sucata) e documentar.

### B-15 — Painel lunar sempre a 16 FE/t
- **Evidência:** `LunarPanelBlockEntity.java:54` usa `getTimeOfDay`; o dimension type tem `fixed_time 18000` (`ModWorldGen.java:391`) → sempre "noite".
- **Impacto:** o README promete 24–64 FE/t de dia. Na Lua isso nunca acontece.
- **Direção:** decisão D5 (manter 16 e corrigir docs, ou ciclo lunar próprio).

### B-16 — Bateria do traje sem recarga
- **Evidência:** ninguém chama `DroneBatteryItem.setEnergy` além da criação da nave; o item não expõe capability de energia.
- **Impacto:** aquecimento, lâmpada, ping e amortecedor param quando a bateria acaba; a única saída é fabricar outra (exige `crimson_shard`, zona endgame).
- **Direção:** capability `Capabilities.EnergyStorage.ITEM` na bateria (qualquer carregador de outro mod funciona) + forma nativa de recarga (D10).

### B-17 — Sincronização de attachments a cada tick
- **Evidência:** `PlayerOxygenHandler` chama `setData` em attachments com `.sync(...)` praticamente todo tick (linhas 53, 66, 74, 78, 93, 106, 110, 131, 135, 147, 180, 188, 398). Fora da Lua grava `in_pressurized_area=false` todo tick.
- **Impacto:** ✔ confirmado no bytecode do NeoForge 21.1.268: `AttachmentHolder.setData` → `syncData` → `AttachmentSync.syncEntityUpdate` monta um `SyncAttachmentsPayload` e envia **na hora**, sem agrupar e sem comparar com o valor anterior, para o próprio jogador **e para todos os jogadores que o rastreiam**. São ~13 `setData` por tick → até ~260 pacotes/s por jogador, multiplicados pelos jogadores por perto. Custo de rede real em servidores.
- **Direção:** só gravar quando o valor muda; agrupar em um único estado sincronizado com cadência (5–10 ticks) e interpolação na HUD.

### B-18 — Produtos descartados quando o slot está cheio
- **Evidência:** H₂ do eletrolisador (`ElectrolyzerBlockEntity.java:103`) e He-3 do separador (`ElectrostaticSeparatorBlockEntity.java:91`) só são inseridos se couberem; senão somem.
- **Direção:** decisão D7 (manter descarte configurável ou travar). Mudar o padrão altera ritmo de produção.

### B-19 — Automação e menus sem regras de slot
- **Evidência:** `ModCapabilities.java:37` expõe o `ItemStackHandler` cru em todos os lados; o handler não valida itens; `MachineMenu` usa `SlotItemHandler` sem filtro e `quickMoveStack` move para qualquer slot.
- **Impacto:** funis/canos podem inserir em saídas, puxar entradas e combustível, encher o slot de H₂ com lixo; jogadores colocam qualquer item em qualquer slot.
- **Direção:** handler com papéis de slot (entrada/saída/combustível/tanque), wrapper de capability que só insere em entradas e só extrai de saídas; validação por receita/tag. Preservar o que funciona hoje (inserir entradas e extrair saídas de qualquer lado).

### B-20 — Corrupção se espalha sem limite
- **Evidência:** `CorruptedRegolithBlock.randomTick` (`:20`) converte `lunar_regolith` exposto vizinho, sem limite, sem config, sem gamerule.
- **Impacto:** com o tempo, a corrupção avança sobre o mundo e sobre bases com piso de regolito. O ROADMAP previa um Emissor de Contenção que nunca foi feito.
- **Direção:** config de taxa/on-off + gamerule; contenção (D14).

### B-21 — Geração da nave síncrona e com efeitos colaterais
- **Evidência:** `LunarSpawnEvents.onLevelLoad` (`:31`) faz a busca de local (até raio 3.200) e constrói ~20 mil blocos no carregamento do nível, gerando chunks de forma síncrona; `CrashedSurveyVesselBuilder.java:74` grava `config/lastonthemoon/crashed_vessel.nbt` em todo mundo novo; exceções engolidas sem log (`:91`, `:116`); se o NBT de config existir, **todos** os mundos novos usam aquela nave editada.
- **Direção:** nave como `StructureTemplate` dentro do jar (`data/lastonthemoon/structure/crashed_vessel.nbt`, exportado uma vez da versão atual para preservar o visual), colocação com log de erro, sem exportar automaticamente; override de config continua opcional para builders.

### B-22 — Nenhuma block entity sincroniza estado com o cliente
- **Evidência:** nenhuma classe sobrescreve `getUpdateTag`/`getUpdatePacket`.
- **Impacto:** qualquer coisa no cliente que leia estado da BE (Jade, renderers futuros, tooltips) vê valores padrão.
- **Direção:** sync dos campos visíveis (estado, O₂, progresso) com `sendBlockUpdated` controlado.

---

## 3. P2

- **B-23 — HUD cara e frágil.** `EvaVisorHudOverlay` desenha cada polígono/segmento com `Tesselator` + `BufferUploader.drawWithShader` (`:855`, `:898`) → centenas de draw calls imediatos por frame, fora do batching do `GuiGraphics` (risco de ordem de desenho e conflito com shaders). Busca entidades num raio de 48 **a cada frame** (`:528`) e varre blocos a cada 10 ticks (`:113`). Código de geometria duplicado em `SciFiGuiShapes`. Cancela vida/fome vanilla sem config (conflita com AppleSkin, Overflowing Bars etc.). Direção: sprites/nine-slice no atlas de GUI ou um único buffer por frame; scans no tick com cache; configs de layout, opacidade, piscar (acessibilidade).
- **B-24 — Flood-fill caro.** Até 1.500 posições a cada 20 ticks por selador, com `HashSet<BlockPos>`; `getBlockState` pode carregar chunks; O₂ consumido independe do volume. Direção: `LongOpenHashSet`, só blocos carregados, re-scan por invalidação (eventos de bloco) além do timer, índice posição→sala.
- **B-25 — Reflexão em classes internas do FramedBlocks** (`CrashedSurveyVesselBuilder.java:469-475`). Quebra silenciosamente em qualquer atualização do FramedBlocks. Direção: remover (nave em NBT) ou usar a API pública num módulo de compat isolado.
- **B-26 — Listas hardcoded em vez de tags/data maps.** Blocos de corrupção (3 listas diferentes em `PlayerOxygenHandler`, `CorruptionHazardEvents`, `CrimsonCorruptionFeature`), solos de plantas, minérios do ping, combustíveis, entradas do eletrolisador/separador/hidropônico, bônus de armadura contra corrupção. "Está na Lua" repetido em 5 lugares (`LunarEnvironmentHelper.java:16`, `PlayerOxygenHandler.java:64`, `LunarGravityHandler.java:46`, `VacuumAcousticsHandler.java:38`, `LunarSpawnEvents`). Mobs corrompidos detectados por `getClass().getSimpleName()` (`PlayerOxygenHandler.java:374`).
- **B-27 — Sem config COMMON/SERVER.** Todo número de balanceamento é constante, várias duplicadas (`MAX_LUNG_OXYGEN = 6000` em `PlayerOxygenHandler.java:38`, `SeleneMothEntity`, default do attachment e `6000` literal na HUD).
- **B-28 — Estrutura de código.** Ticker único com `switch` por tipo em `SimpleMachineBlock` (sem checar `BlockEntityType`); `SimpleMachineBlock.CODEC` errado (`:47`); `pushEnergyToNeighbors` copiado 3 vezes (`AbstractMachineBlockEntity.java:101`, `LunarPanelBlockEntity.java:69`, `GeothermalSiphonBlockEntity.java:49`); nomes de classe totalmente qualificados no meio do código; nomes legados (`LunaDesolate`, `LOST_ON_THE_MOON_TAB`); comentários misturando PT/EN; ordinal de enum trafegando na rede (`MachineKind`).
- **B-29 — Receitas sem tags e em namespace errado.** Nenhum ingrediente usa tag (zero compat com titânio/ferro/silício de outros mods); tags `c:` só genéricas (`c:ingots`, sem `c:ingots/titanium`; nada de `c:ores/*`, `c:storage_blocks/*`, `c:raw_materials/*`); `helium3_crystal` e `raw_lunar_quartz` classificados como `c:gems`. 22 receitas de forno/cortador (24 no `fbca41a`) gravadas em `data/minecraft/recipe/` (namespace `minecraft`).
- **B-30 — Receitas da fundidora.** `getRecipeFor` a cada tick sem cache (`AlloySmelterBlockEntity.java:78`); `AlloySmeltingRecipe.matches` retorna `false` no cliente (`:33`), atrapalhando JEI/EMI.
- **B-31 — `POWERED` pode piscar todo tick** em máquinas que consomem a mesma taxa que recebem (energia vai a 0 no fim do tick) → `setBlock` + recálculo de luz por tick (`SimpleMachineBlock.java:208`). **A confirmar com profiler.** Direção: estado "ativo" com histerese.
- **B-32 — Peso morto.** Modelos vanilla não usados (`LunarCrawlerModel`, `ResonanceCystModel`, `CorruptedDrillDroneModel`, ~640 linhas). ~15 MB de texturas não referenciadas (`textures/gui/bg.jpeg`, `textures/gui/seletores.png`, `textures/models/armor/Gemini_Generated_Image_q1qquhq1qquhq1qq.png` — este com maiúsculas, caminho inválido para ResourceLocation). `title_bg.png` 3,2 MB. Direção: mover arte-fonte para uma pasta fora de `resources` (ex.: `art/`), otimizar PNGs.
- **B-33 — Tipos de dano vanilla.** Asfixia no vácuo usa `drown`, hipotermia `freeze`, corrupção `magic`/`wither`, espinhos `cactus` → mensagens de morte erradas ("se afogou"). Direção: damage types próprios com as **mesmas tags** dos originais (ex.: `bypasses_armor`) para não mudar o dano efetivo; atualizar as imunidades da tartaruga.
- **B-34 — Sem sons próprios.** Mobs e máquinas usam sons vanilla (aranha, tartaruga, abelha, beacon). Sem `sounds.json`, sem legendas.
- **B-35 — `EmergencyLockerMenu.fromNetwork` lança exceção** se a BE não existir no cliente (`:30`) → crash em dessync. Direção: fallback com handler vazio.
- **B-36 — Drone ignora o tanque do traje.** `drainOxygenBurst` (`CorruptedDrillDroneEntity.java:240`) só olha o inventário, não o slot de O₂ do peitoral (que é o principal). Desde o `ed5624a` os tanques do inventário nem servem para respirar, então o ataque de O₂ do drone praticamente não tem efeito.
- **B-37 — Config de cliente registrada pela classe comum.** `LunaDesolate.java:33` referencia `client.ModClientConfig`, que importa `net.minecraft.client.Minecraft`. Provavelmente não quebra o servidor dedicado, mas precisa de teste; o certo é registrar em um entrypoint só do cliente.
- **B-38 — Sem testes e runtime de dev pesado.** Nenhum teste; o `runClient` carrega Sodium, Iris, Distant Horizons etc., dificultando isolar bugs. Direção: flag Gradle para os companions.
- **B-39 — Datagen de idioma num único provider com `if (locale)`.** Difícil de manter/estender para outros idiomas.
- **B-40 — `@EventBusSubscriber` sem `bus`** em classes com eventos de mod bus. Ver §6. **Revisão (build do `d45fdaf`):** não é bug. No NeoForge 21.1.268 `EventBusSubscriber.bus()` está `@Deprecated(forRemoval = true)` (aviso do compilador em `LunarPhysicsEvents.java:45` e `ModFuelEvents.java:12`); o barramento é escolhido pelo tipo do evento (`IModBusEvent` → mod bus). A direção certa é **remover** o `bus = ...` explícito, não acrescentar.

## 4. P3
- **B-41** — Partícula criada no servidor (`CrimsonPlantBlock.java:96`), sem efeito.
- **B-42** — Traduções faltando (`entity.lastonthemoon.spore_projectile`, config do Jade).
- **B-43** — A nave tem fogueira acesa (`CrashedSurveyVesselBuilder.java:394`) e o baú inicial tem 16 tochas (`:430`), mas tochas/fogo não funcionam no vácuo. Decisão de design (D12).
- **B-44** — Outpost usa loot vanilla `simple_dungeon` (`LunarOutpostPiece.java:114`): selas, discos, armaduras de cavalo. Sem tema (D13).
- **B-45** — Tela do armário 256×280 não cabe em escala de GUI 4 em 1080p.
- **B-46** — Resoluções de textura misturadas (16/32/64/128). Decisão de arte.
- **B-47** — `mod_version=1.0.0` num protótipo; licença "All Rights Reserved" impede inclusão em muitos modpacks sem permissão (D1).
- **B-48** — Slot do selador sem função; selador novo já vem com 2.000 mB de O₂ (`OxygenSealerBlockEntity.java:36`).
- **B-49** — O bioma "floresta escondida" aparece também na superfície (clima sem profundidade), apesar da intenção subterrânea.
- **B-50** — O README fala em limite de 512 blocos do selador; o código usa 1.500 (`OxygenSealerBlockEntity.java:30`).

## 4.1 Problemas introduzidos no upstream entre `fbca41a` e `05ef2ae`
- **B-51 (P1) — IDs removidos sem alias.** ✔ **Resolvido na Fase 1** (aliases em `ModBlocks`/`ModItems`, teste `RemovedIdAliasTest` que lê os IDs antigos pelos codecs de item e de blockstate). `ancient_scrap_block` (bloco + item, `f557971`), `titanium_ingot` (`3d68366`) e `circuit_board_t1` (`dc36684`) saíram do registro sem `addAlias`. Mundos criados antes perdem esses itens (inventários, baús, máquinas) e o bloco vira ar. **Direção:** `ITEMS.addAlias(circuit_board_t1 → circuit_tier_1)`, `ITEMS.addAlias(titanium_ingot → titanium_iron_alloy_ingot)`, `BLOCKS.addAlias(ancient_scrap_block → scrap_block)` + alias do item do bloco; teste que carrega os IDs antigos. Custo zero para mundos novos.
- **B-52 (P1) — Menu de pausa substituído à força.** `ClientEvents.onScreenOpen` troca todo `PauseScreen` completo por `LastPauseScreen` (`d45fdaf`). Mesmo problema da tela de título (B-12): some com botões que outros mods acrescentam ao menu de pausa (FancyMenu, mods que abrem configs ou relatórios a partir dali), e os textos são PT fixos (`Component.literal("VOLTAR AO JOGO")` etc.). **Direção:** config de cliente (padrão = comportamento atual, como D3), preservar botões adicionados por outros mods (ou decorar o `PauseScreen` vanilla via `ScreenEvent.Init.Post` em vez de trocar a tela), chaves de tradução.
- **B-53 (P1, design) — Tanques T2, T3, T4 e eterno sem função.** Com o slot do traje aceitando só `oxygen_tank_basic` e o inventário fora do consumo (`ed5624a`), os outros 4 tanques não servem para respirar (só o eletrolisador ainda os recarrega). Provavelmente intencional ("Tier 1 suit accepts Tier 1 Oxygen Tank only", à espera de um traje T2), mas hoje são itens sem uso e o tanque eterno do criativo também não funciona no traje. **Direção:** decisão do usuário (D19 no guia).
- **B-54 (P2) — Texto fixo novo.** `CircuitItem` escreve `Component.literal("Tech Tier " + roman)`; `LastPauseScreen` e `FabricationBenchScreen` ("ESTAÇÃO DE FABRICAÇÃO // EVA FAB") com PT fixo. Parte de B-11.
- **B-55 (P3) — Combustível por evento em vez de data map.** `ModFuelEvents` define 32.000 ticks para `helium3_crystal` via `FurnaceFuelBurnTimeEvent`. Funciona, mas pack makers não conseguem mudar; o NeoForge 21.1 tem o data map `neoforge:furnace_fuels`. Parte de B-26.
- **B-59 (P1) — Item `icicle` removido sem alias.** ✔ **Resolvido na Fase 1** (`ITEMS.addAlias(icicle → lunar_ice_shard)`, coberto por `RemovedIdAliasTest`). `df5c7ac` passou o sincelo para `BLOCKS.register` (sem `BlockItem`) e trocou o drop por `lunar_ice_shard`. O item existiu do `eb0f5bc` ao `df5c7ac` (cerca de 2 horas no mesmo dia), então o impacto real é pequeno, mas mundos desse intervalo perdem os sincelos que estavam em inventários. **Direção:** `ITEMS.addAlias(icicle → lunar_ice_shard)`, o mesmo item que o bloco dropa agora. Fica em `RegistryBaselineTest.KNOWN_REMOVED` até o alias entrar.
- **B-61 (P1) — Costela fossilizada e item do cluster removidos sem alias.** `05ef2ae` removeu o bloco e o item `corrupted_fossilized_rib` (gerado em arcos de 6 blocos no `crimson_corruption`) e o item `crystalline_crimson_cluster` (o bloco ficou, dropando só cristais carmesim). Mundos antigos perderiam os arcos (viram ar) e esses itens. ✔ **Resolvido na Fase 1:** aliases bloco+item `corrupted_fossilized_rib` → `minecraft:bone_block` (preserva o eixo e o som, sem efeito de corrupção) e item `crystalline_crimson_cluster` → `crimson_shard`; `RemovedIdAliasTest`.
- **B-60 (P3) — Atalho do Windows commitado.** `Área de Trabalho.lnk` (733 bytes) entrou na raiz do repositório no `5e0a107`, junto com texturas. Não afeta o jogo; é lixo do ambiente local. **Direção:** remover e pôr `*.lnk` no `.gitignore` (decisão do dono).
- **B-57 (P3) — Mochila aberta pela mão secundária fecha na hora.** `BasicEvaChestplateItem.use` passa `EquipmentSlot.OFFHAND.getIndex()` (= 1) como índice de inventário; o `EvaSuitMenu` compara a stack com `getInventory().getItem(1)` (slot 1 da hotbar, não a mão secundária, que é o 40) → `stillValid` falso e o menu fecha no tick seguinte; a trava de slot também cai no slot 1 da hotbar. **Direção:** usar `Inventory.SLOT_OFFHAND` (40) ou guardar a `InteractionHand`.
- **B-56 (P2) — Sincelo com block entity ticando e disparado por qualquer mob.** Todo `icicle` tem block entity com ticker (`IcicleBlock.getTicker`); a ponta faz `getEntitiesOfClass` numa caixa de 3,2 × 10 × 3,2 a cada 8 ticks (`IcicleBlockEntity.serverTick`). O `lunar_tree` tenta pendurar sincelos em 81 colunas com 12% cada (~10 por árvore), então as cavernas da floresta acumulam dezenas de BEs ticando por chunk. Qualquer `LivingEntity` dispara a queda (mariposas, tecelãs e iscas nascem justamente na floresta), então os sincelos tendem a cair sozinhos, sem jogador por perto. O bloco não está em `mineable/pickaxe` (o gelo vanilla está). **A confirmar com profiler.** **Direção:** medir com Spark; trocar o ticker por algo mais barato com a mesma sensação (ex.: checagem só com jogador perto, ou scan agendado) e decidir se só jogadores disparam (mudança de comportamento: precisa de aprovação). A BE continua registrada (contrato de ID), mesmo que fique sem ticker.

## 5. Documentação × código (o código vale)
| README/ROADMAP diz | Código tem |
| :--- | :--- |
| `lunar_graphite_ore`, `raw_lunar_graphite`, `graphite_ingot` | `lunar_carbon_ore`, `raw_lunar_carbon`, `refined_carbon_ingot` (nome PT "Grafite") |
| `ilmenite_ingot`, `titanium_alloy_ingot` | não existem (há `titanium_ingot` e `titanium_iron_alloy_ingot`) |
| `lunar_helium3_ore` | `helium3_ore` |
| `spore_vent` | não existe |
| README (desde `c5a262a`/`047c52e`): boss "grande robô" e estrutura de transmissão que revela o sinal para a Terra | não existem no `d45fdaf` |
| Painel 24–64 FE/t de dia | sempre 16 FE/t na Lua (B-15) |
| Selador até 512 blocos | 1.500 |
| Porta com sensor de proximidade | só clique e redstone |
| Sifão alimentado por vents em tubos de lava | vents não geram (B-02) |
| ROADMAP: Etapa 2 é worldgen **e** oxigênio (duas "ETAPA 2") | numeração duplicada; quase todas as etapas já foram implementadas de outro jeito |
| ROADMAP: `LUNAR_SILICON_ORE`, `REINFORCED_HULL_PLATING`, `life_support_cell`, `stranded_astronaut`, `containment_emitter`, `purifier_torch`, `reinforced_eva_suit` | não existem |

## 6. Verificações pendentes (não foi possível executar o projeto)
1. **O projeto compila?** ✔ **Sim** (`d45fdaf`, `./gradlew build` com JDK 25 no host e toolchain 21; 4 avisos de `bus()` depreciado). `./gradlew runData` também passa, **sem diff** em `src/generated`.
2. **`@EventBusSubscriber` sem `bus`** (`ModCapabilities`, `ModEntityEvents`, `ModNetwork`, `DataGenerators`, `ClientEvents`): ✔ parcialmente confirmado — no 21.1.268 o atributo `bus` está depreciado para remoção, o que indica detecção automática pelo tipo do evento; o `runData` (que depende do `GatherDataEvent` de `DataGenerators`, sem `bus`) funcionou. ✔ **Confirmado no servidor dedicado** (`runGameTestServer`, log de debug): o FML 4.0.45 (`AutomaticEventSubscriber`) escolhe o barramento por método conforme o evento implementa `IModBusEvent` e separa classes mistas; `ModCapabilities`, `ModEntityEvents`, `ModNetwork`, `DataGenerators` vão para o mod bus e os demais para o game bus. Falta só ver o `ClientEvents` (misto) no `runClient`. Sinais em jogo: Sinais de que funciona: entidades spawnam sem crash (atributos registrados), máquinas aceitam cabos (capabilities), tecla C abre a mochila (payload).
3. **`AttachmentType.Builder#sync`**: ✔ existe e envia um pacote por `setData`, imediatamente, para o jogador e quem o rastreia (sem agrupar, sem checar mudança). Ver B-17.
4. **Servidor dedicado sobe** sem `NoClassDefFoundError` de classes de cliente (B-37). ✔ **Sim** pelo `runGameTestServer` (dist `DEDICATED_SERVER`, carrega o mod, registra a config de cliente e roda 4 GameTests com máquinas). O `runServer` normal exige aceitar a EULA (decisão do usuário).
5. **B-31** (piscar de `POWERED`) e custo real da HUD (B-23): medir com o profiler Spark.
6. **CTM com Sodium/Embeddium**: confirmar que o `HullPlatingBakedModel` (via `ModelData`) renderiza conectado.
7. **Céu e HUD com Iris + shaders e Distant Horizons.**

## 7. Compatibilidade com modpacks — estado atual
| Ponto | Estado |
| :--- | :--- |
| A Lua só existe criando mundo com o preset | Em modpack, quem não escolher o preset não vê a Lua. Não há dimensão própria nem forma de viajar (D2). |
| Nether/End | quebrados no preset (B-13) |
| Spawns de outros mods na Lua | todos cancelados, inclusive ovos/invocações (B-08) |
| Jade | escondido globalmente (B-10) |
| Tela de título | substituída (B-12) |
| Menu de pausa | substituído (B-52) |
| JEI/EMI/REI | sem plugin: máquinas, blueprints e mecânicas invisíveis |
| Tags `c:` | genéricas, sem subtags de material; receitas sem tags (B-29) |
| Capabilities | FE e itens OK (Pipez/Mekanism/AE2/Create conseguem conectar), mas sem regras de slot (B-19); sem fluidos (O₂/H₂ não são fluidos) |
| Patchouli | no runtime de dev, sem livro |
| FramedBlocks | reflexão interna (B-25) |
| Sound Physics Remastered | acústica de vácuo própria pode empilhar com a dele (testar) |
| Biomas | lunares não estão em `#minecraft:is_overworld` (bom: mods de minério não poluem a Lua), mas não há tags próprias (`lastonthemoon:is_lunar`) para pack makers |
| Configs | só cliente; nada para pack makers ajustarem |
| Licença | All Rights Reserved (B-47) |

## 8. Revisões

### 8.1 Upstream `fbca41a` → `d45fdaf` (24 commits do dono do repositório, 13/12/2026)
| Commit | Mudança | Efeito nesta base |
| :--- | :--- | :--- |
| `007d36c`, `5817474` | `.agent/rules/git-sync.md`: commitar e dar push direto na `main`, títulos de commit e textos do GitHub em português | conflita com o fluxo do guia (branch + PR, Conventional Commits em inglês) → decisão pendente em `docs/STATUS.md` |
| `c5a262a`, `047c52e` | lore do README reescrita (cientista brasileiro sem nome, boss robô, sinal para a Terra) | §5; `ARQUITETURA_E_CODIGO.md` §1.3 |
| `fe339ac`, `dc36684` | circuitos `circuit_tier_1..5` (`CircuitItem`, receitas, tag `lastonthemoon:circuits`); `circuit_board_t1` removido | B-02, B-51, B-54 |
| `f557971` | `ancient_scrap_block` removido (nave, outpost e ping sísmico passam a usar `scrap_block`) | B-51 |
| `8ac906e` | `helium3_crystal`: textura, 2 tooltips, combustível de fornalha 32.000 ticks (`ModFuelEvents`), `helium3_dust` → cristal na fornalha | B-55 |
| `d9652cc` | bancada de fabricação com `FACING`, modelo emissivo, nome "Estação de Fabricação" | `SISTEMAS_E_NUMEROS.md` §3 |
| `487a150` | raridade dos módulos, tag `lastonthemoon:equipment_modules` (`ModItemTagProvider`) | `SISTEMAS_E_NUMEROS.md` §5 |
| `ed5624a` | slot de O₂ do traje só aceita `oxygen_tank_basic`; tanques do inventário deixam de ser consumidos; HUD soma só pulmão + traje | B-36, B-53; `SISTEMAS_E_NUMEROS.md` §2.1 |
| `3d68366` | `titanium_ingot` removido; tudo usa `titanium_iron_alloy_ingot`; bloco de titânio = 9 ligas | B-14 resolvido, B-51 |
| `3bf4d04` | HUD: termômetro com `fillGradient`, `disableCull` nas primitivas | — |
| `d45fdaf` | `LastPauseScreen` substitui o menu de pausa | B-52 |
| demais | texturas novas (sem mudança de ID) | — |

### 8.1.1 Upstream `d45fdaf` → `a287531`
| Commit | Mudança | Efeito nesta base |
| :--- | :--- | :--- |
| `886b277` | README com logo, banner e ícones | — |
| `b4dc45c`, `1821c7e`, `82d5cb9` | plantas `spore_lantern_mushroom`, `glowing_selenite_vines` (+ `_plant`), `thermal_berry_bush` geradas pelo `lunar_tree`; samambaia de O₂ ao redor das árvores cai de 25% para 20% | `SISTEMAS_E_NUMEROS.md` §1.5, §5, §8; só adições de ID |
| `a287531` | arbusto de bagas com idade, colheita e osso de farinha; item comestível `thermal_berry`; modelo/textura do painel lunar | `SISTEMAS_E_NUMEROS.md` §5; só adições de ID; o `BlockState` ganhou `age` (arbustos de mundos anteriores carregam com 3) |
| `eb0f5bc`, `573df6a` | bloco `icicle` (sincelo de gelo com block entity `icicle`, queda e dano, gerado pelo `lunar_tree`); modelo da tartaruga refeito; textura da baga | só adições de ID (61 blocos, 13 block entities); documentado em `SISTEMAS_E_NUMEROS.md` §1.5, §5, §8, §9; B-56 |

### 8.1.2 Upstream `573df6a` → `5961af2`
| Commit | Mudança | Efeito nesta base |
| :--- | :--- | :--- |
| `df5c7ac` | sincelo sem `BlockItem` (`BLOCKS.register`), drop trocado por `lunar_ice_shard`, fora da aba criativa | **item `icicle` removido sem alias (B-59)**; `SISTEMAS_E_NUMEROS.md` §5, §8 |
| `5e0a107` | frames da baga térmica; junto entrou `Área de Trabalho.lnk` na raiz | B-60 |
| `1775731`, `2ce2953`, `6ddb5a3`, `5961af2` | texturas (baga, células de água destilada, hidrogênio e hélio-3) | — |

### 8.1.3 Upstream `5961af2` → `05ef2ae`
| Commit | Mudança | Efeito nesta base |
| :--- | :--- | :--- |
| `05ef2ae` | costela fossilizada removida (bloco, item, geração no `crimson_corruption`, tags); `crystalline_crimson_cluster` sem item (dropa 2–4 cristais carmesim + Fortuna, sem Toque Suave) e fora da aba criativa; carregar o cluster deixa de dar +2 de corrupção; espinhos cristalinos com modelo 3D | **IDs removidos sem alias (B-61)**, resolvidos na Fase 1; `SISTEMAS_E_NUMEROS.md` §1.5, §2.4, §8 |

### 8.2 Verificações feitas na Fase 0
- `./gradlew build` e `./gradlew runData` passam no `d45fdaf`; `runData` não gera diff (o `src/generated` commitado está em dia).
- Reachability refeita com as listas atualizadas para o `d45fdaf` e o `82d5cb9`: 17 itens inalcançáveis (B-02).
- `RegistryBaselineTest` confirma que do `d45fdaf` para o `a287531` só houve adições de ID.
- B-40 revisado (não é bug; `bus` depreciado) e os dois `bus = Bus.GAME` removidos sem mudança de registro (conferido no log).
- B-37: servidor dedicado (GameTest server) sobe sem erro de classe de cliente.
- GameTests de baseline: selador sela sala fechada (volume 26) e não sela sala vazando; eletrolisador transforma 1 gelo + 6.000 FE em 1 `hydrogen_cell`; as 10 máquinas de bloco único rodam sem erro.
