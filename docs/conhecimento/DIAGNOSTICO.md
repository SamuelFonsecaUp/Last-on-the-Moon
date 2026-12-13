# Diagnóstico completo (snapshot `fbca41a`)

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

### B-02 — Progressão bloqueada: 15 itens impossíveis de obter em sobrevivência
- **Evidência:** análise de alcançabilidade (`scripts/reachability.py`) sobre todas as receitas, loot tables, saídas de máquina, blueprints, baú inicial, blocos da nave/outpost e loot vanilla `simple_dungeon`, considerando que no preset lunar não há terra, água, lava, mobs vanilla nem Nether acessível.

| Item | Por que não dá para obter |
| :--- | :--- |
| `raw_silicon` | nenhuma receita, loot ou máquina produz. É ingrediente de 9 receitas. |
| `oxygen_tank_tier2` | receita exige `raw_silicon` |
| `oxygen_tank_tier3`, `oxygen_tank_tier4`, `oxygen_tank_eternal` | cada um exige o tier anterior |
| `rebreather_module`, `visor_lamp_module`, `grav_damper_module`, `seismic_ping_module` | receitas exigem `raw_silicon` |
| `hydroponic_planter` | receita exige `minecraft:dirt`, que não existe na Lua |
| `geothermal_vent` | não gera no mundo e não tem receita → o `geothermal_siphon` (craftável) é inútil |
| `selenite_soil` | não gera e não tem receita |
| `corrupted_lunar_regolith` | não gera (as regras de superfície usam `corrupted_regolith`) e não tem receita |
| `lunar_quartz_dust`, `helium3_dust` | sem fonte e sem uso |

  Além disso: `basic_eva_helmet` e `oxygen_tank_basic` só existem **uma vez** (baú inicial). As receitas deles exigem `raw_silicon`; se o capacete quebrar por durabilidade, o jogador perde a HUD para sempre. A receita de `lunar_glass` na bancada de trabalho também exige `raw_silicon` (a bancada de fabricação tem caminho alternativo). `luminescent_selenite_dust` (drop de 3 mobs), `damaged_thruster` (drop do drone) e `slag` (subproduto) não têm uso em nenhuma receita.
- **Direção:** adicionar fontes, nunca remover itens. Sugestão alinhada ao design original do ROADMAP (Etapa 5: "1 Regolito → 60% Poeira, 30% Silício Bruto, 10% Fragmento de Gelo"): separador gera `raw_silicon` por chance; gerar `geothermal_vent` e `selenite_soil` nas cavernas da floresta escondida (README os descreve lá); receita alternativa do hidropônico sem terra; decidir função/fonte dos pós. **Decisão do usuário (D8 no guia).** Depois, um teste automatizado de alcançabilidade no CI.

### B-03 — Exploit: O₂ e energia infinitos pelo menu do traje
- **Evidência:** `EvaSuitMenu` copia o conteúdo do peitoral para um `SimpleContainer` ao abrir e grava essa cópia de volta em todo `setChanged()` e em `removed()` (`EvaSuitMenu.java:50`, `:107`). Enquanto o menu está aberto, o servidor continua drenando o tanque/bateria **no peitoral real** (`PlayerOxygenHandler`).
- **Impacto:** abrir a mochila (tecla C) no vácuo, esperar e fechar restaura o tanque e a bateria ao valor do momento da abertura. Repetível → oxigênio e energia infinitos.
- **Direção:** o menu deve operar diretamente sobre o componente do item vivo (ex.: `ComponentItemHandler` do NeoForge ligado à stack equipada) ou o servidor deve drenar através do mesmo handler do menu aberto. Teste: abrir menu, simular N ticks de dreno, fechar, conferir que o O₂ não voltou.

### B-04 — Estufa hidropônica nunca liga
- **Evidência:** `HydroponicPlanterBlockEntity.java:63` chama `isPositionPressurized(level, pos)` com a posição **da própria máquina**. O conjunto da sala só contém posições sem colisão cheia (`OxygenSealerBlockEntity.java:158`, `:184`); a máquina é bloco cheio → nunca está no conjunto.
- **Impacto:** a etapa 3 de produção de O₂ não funciona (e, por B-02, a máquina nem é craftável).
- **Direção:** "máquina dentro da sala" = algum dos 6 vizinhos pertence ao volume. Mesma regra deve valer para qualquer bloco funcional consultando a atmosfera.

---

## 2. P1

### B-05 — Estado global estático das salas pressurizadas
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

### B-14 — Conflito de receitas da ilmenita crua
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
- **Impacto:** vários pacotes por jogador por tick (a confirmar como o NeoForge 21.1 agrupa o sync). Custo de rede em servidores.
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
- **B-29 — Receitas sem tags e em namespace errado.** Nenhum ingrediente usa tag (zero compat com titânio/ferro/silício de outros mods); tags `c:` só genéricas (`c:ingots`, sem `c:ingots/titanium`; nada de `c:ores/*`, `c:storage_blocks/*`, `c:raw_materials/*`); `helium3_crystal` e `raw_lunar_quartz` classificados como `c:gems`. 24 receitas de forno/cortador gravadas em `data/minecraft/recipe/` (namespace `minecraft`).
- **B-30 — Receitas da fundidora.** `getRecipeFor` a cada tick sem cache (`AlloySmelterBlockEntity.java:78`); `AlloySmeltingRecipe.matches` retorna `false` no cliente (`:33`), atrapalhando JEI/EMI.
- **B-31 — `POWERED` pode piscar todo tick** em máquinas que consomem a mesma taxa que recebem (energia vai a 0 no fim do tick) → `setBlock` + recálculo de luz por tick (`SimpleMachineBlock.java:208`). **A confirmar com profiler.** Direção: estado "ativo" com histerese.
- **B-32 — Peso morto.** Modelos vanilla não usados (`LunarCrawlerModel`, `ResonanceCystModel`, `CorruptedDrillDroneModel`, ~640 linhas). ~15 MB de texturas não referenciadas (`textures/gui/bg.jpeg`, `textures/gui/seletores.png`, `textures/models/armor/Gemini_Generated_Image_q1qquhq1qquhq1qq.png` — este com maiúsculas, caminho inválido para ResourceLocation). `title_bg.png` 3,2 MB. Direção: mover arte-fonte para uma pasta fora de `resources` (ex.: `art/`), otimizar PNGs.
- **B-33 — Tipos de dano vanilla.** Asfixia no vácuo usa `drown`, hipotermia `freeze`, corrupção `magic`/`wither`, espinhos `cactus` → mensagens de morte erradas ("se afogou"). Direção: damage types próprios com as **mesmas tags** dos originais (ex.: `bypasses_armor`) para não mudar o dano efetivo; atualizar as imunidades da tartaruga.
- **B-34 — Sem sons próprios.** Mobs e máquinas usam sons vanilla (aranha, tartaruga, abelha, beacon). Sem `sounds.json`, sem legendas.
- **B-35 — `EmergencyLockerMenu.fromNetwork` lança exceção** se a BE não existir no cliente (`:30`) → crash em dessync. Direção: fallback com handler vazio.
- **B-36 — Drone ignora o tanque do traje.** `drainOxygenBurst` (`CorruptedDrillDroneEntity.java:240`) só olha o inventário, não o slot de O₂ do peitoral (que é o principal).
- **B-37 — Config de cliente registrada pela classe comum.** `LunaDesolate.java:33` referencia `client.ModClientConfig`, que importa `net.minecraft.client.Minecraft`. Provavelmente não quebra o servidor dedicado, mas precisa de teste; o certo é registrar em um entrypoint só do cliente.
- **B-38 — Sem testes e runtime de dev pesado.** Nenhum teste; o `runClient` carrega Sodium, Iris, Distant Horizons etc., dificultando isolar bugs. Direção: flag Gradle para os companions.
- **B-39 — Datagen de idioma num único provider com `if (locale)`.** Difícil de manter/estender para outros idiomas.
- **B-40 — `@EventBusSubscriber` sem `bus`** em classes com eventos de mod bus. Ver §6.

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

## 5. Documentação × código (o código vale)
| README/ROADMAP diz | Código tem |
| :--- | :--- |
| `lunar_graphite_ore`, `raw_lunar_graphite`, `graphite_ingot` | `lunar_carbon_ore`, `raw_lunar_carbon`, `refined_carbon_ingot` (nome PT "Grafite") |
| `ilmenite_ingot`, `titanium_alloy_ingot` | não existem (há `titanium_ingot` e `titanium_iron_alloy_ingot`) |
| `lunar_helium3_ore` | `helium3_ore` |
| `spore_vent` | não existe |
| Painel 24–64 FE/t de dia | sempre 16 FE/t na Lua (B-15) |
| Selador até 512 blocos | 1.500 |
| Porta com sensor de proximidade | só clique e redstone |
| Sifão alimentado por vents em tubos de lava | vents não geram (B-02) |
| ROADMAP: Etapa 2 é worldgen **e** oxigênio (duas "ETAPA 2") | numeração duplicada; quase todas as etapas já foram implementadas de outro jeito |
| ROADMAP: `LUNAR_SILICON_ORE`, `REINFORCED_HULL_PLATING`, `life_support_cell`, `stranded_astronaut`, `containment_emitter`, `purifier_torch`, `reinforced_eva_suit` | não existem |

## 6. Verificações pendentes (não foi possível executar o projeto)
1. **O projeto compila?** Não confirmado. Primeira tarefa: `./gradlew build`.
2. **`@EventBusSubscriber` sem `bus`** (`ModCapabilities`, `ModEntityEvents`, `ModNetwork`, `DataGenerators`, `ClientEvents`): confirmar que o NeoForge 21.1.268 detecta o barramento pelo tipo do evento. Sinais de que funciona: entidades spawnam sem crash (atributos registrados), máquinas aceitam cabos (capabilities), tecla C abre a mochila (payload).
3. **`AttachmentType.Builder#sync`**: confirmar existência no 21.1.268 e a política de envio (por `setData` ou agrupada).
4. **Servidor dedicado sobe** (`runServer`) sem `NoClassDefFoundError` de classes de cliente (B-37).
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
| JEI/EMI/REI | sem plugin: máquinas, blueprints e mecânicas invisíveis |
| Tags `c:` | genéricas, sem subtags de material; receitas sem tags (B-29) |
| Capabilities | FE e itens OK (Pipez/Mekanism/AE2/Create conseguem conectar), mas sem regras de slot (B-19); sem fluidos (O₂/H₂ não são fluidos) |
| Patchouli | no runtime de dev, sem livro |
| FramedBlocks | reflexão interna (B-25) |
| Sound Physics Remastered | acústica de vácuo própria pode empilhar com a dele (testar) |
| Biomas | lunares não estão em `#minecraft:is_overworld` (bom: mods de minério não poluem a Lua), mas não há tags próprias (`lastonthemoon:is_lunar`) para pack makers |
| Configs | só cliente; nada para pack makers ajustarem |
| Licença | All Rights Reserved (B-47) |
