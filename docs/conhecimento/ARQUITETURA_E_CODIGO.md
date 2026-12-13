# Arquitetura e Código — referência completa (snapshot `fbca41a`, atualizado para `05ef2ae`)

> Linhas citadas como `Arquivo.java:N` são do commit `fbca41a`. Se o arquivo mudou, procure pelo nome do método. Mudanças do upstream até o `05ef2ae`: `DIAGNOSTICO.md` §8.

## 1. Build, ambiente e repositório

### 1.1 Arquivos de build
- `build.gradle`: plugin `net.neoforged.moddev` 2.0.150 (ModDevGradle), `java-library`, `maven-publish`, `idea`. Toolchain Java 21. Parchment (`parchment_mappings_version=2024.11.17`).
  - `sourceSets.main.resources` inclui `src/generated/resources` (saída do datagen) e exclui `*.bbmodel` e `.cache`.
  - Runs: `client`, `server` (`--nogui`), `gameTestServer`, `data` (`--mod lastonthemoon --all --output src/generated/resources --existing src/main/resources`). Todos com `neoforge.enabledGameTestNamespaces=lastonthemoon`, marker `REGISTRIES`, log DEBUG.
  - Repositórios: GeckoLib (cloudsmith), BlameJared, Modrinth (exclusiveContent `maven.modrinth`).
  - Dependências:
    - `implementation software.bernie.geckolib:geckolib-neoforge-1.21.1:4.9.6` (obrigatória).
    - `compileOnly` + `localRuntime` Jade `15.11.0+neoforge` (integração opcional).
    - `localRuntime` só para testar no `runClient` (não vão no jar): Sound Physics Remastered, Pipez, MezzConfig(?) `20M07wi0`, JEI `Eynzc0hl`, Sodium 0.6.13, Iris 1.8.12, Patchouli 93, Effortless Building `YxnBXtLv`, Distant Horizons 3.4.1, Not Enough Animations `wu7rqD9A`, First-Person Model `UnFqHSAN`.
    - Configuração `localRuntime` criada no fim do arquivo (`runtimeClasspath.extendsFrom localRuntime`).
  - `generateModMetadata` expande `src/main/templates/META-INF/neoforge.mods.toml` com as propriedades do `gradle.properties`.
  - `publishing` aponta para `file://.../repo` (template do MDK, sem uso real).
- `gradle.properties`: `org.gradle.configuration-cache=true`, `caching`, `parallel`, `-Xmx2G`. `mod_version=1.0.0`, `mod_license=All Rights Reserved`, `neo_version=21.1.268`, `minecraft_version_range=[1.21.1]`, `loader_version_range=[1,)`.
- `settings.gradle`: foojay-resolver 1.0.0 (baixa JDK 21 automaticamente se faltar).
- `gradle/wrapper/gradle-wrapper.properties`: Gradle **9.2.1**.
- `src/main/templates/META-INF/neoforge.mods.toml`: dependências `neoforge` (>= neo_version), `minecraft`, `geckolib [4.9.6,)` obrigatórias. **Sem** authors, credits, logoFile, displayURL, issueTrackerURL, updateJSONURL; descrição em inglês curta; Jade/JEI/Patchouli/FramedBlocks não declarados como opcionais.

### 1.2 Repositório e CI
- `.github/workflows/build.yml`: em push/PR, Ubuntu, Temurin 21, `gradle/actions/setup-gradle@v4`, roda `./gradlew build`. **Quebrado:** `gradlew` está no git com modo `100644` (sem bit de execução) → "Permission denied". Corrigir com `git update-index --chmod=+x gradlew`.
- `.gitattributes`: só força LF em `src/generated/**`. Sem regra para `gradlew` (deveria ser `eol=lf`) e `*.bat` (`eol=crlf`).
- `.gitignore`: padrão MDK (build, .gradle, .idea, run, repo, .cache do datagen).
- `TEMPLATE_LICENSE.txt`: licença MIT do template do MDK NeoForged (não é a licença do mod).
- Histórico: `fbca41a feat: initial Last on the Moon mod, lore README, and wiki` (autor SamuelFonsecaUp) + 24 commits do mesmo autor em 13/12/2026 até `d45fdaf` (títulos em português com prefixo Conventional Commits, push direto na `main`).
- Não há `src/test`, GameTests, CHANGELOG, CONTRIBUTING, AGENTS/CLAUDE.md (antes desta base).

### 1.3 Documentos na raiz
- `README.md` (PT-BR): lore (desde `c5a262a`/`047c52e`: cientista brasileiro sem nome que vai sozinho na nave experimental S.V. Brasílis, queda a mais de mil blocos da zona infectada, boss "grande robô" que guarda a anomalia e estrutura de transmissão para avisar a Terra — boss e estrutura ainda não existem no código; antes: 2089, engenheiro Lucas Tavares), regras de sobrevivência, progressão, tabelas de máquinas. **Desatualizado** em vários IDs e números (ver `DIAGNOSTICO.md` §5).
- `ROADMAP.md`: cronograma de "fatias verticais" escrito para o agente Antigravity, com portão "APROVADO". Etapas 0 e 1 concluídas, Etapa 2 "aguardando validação"; numeração duplicada (duas "ETAPA 2"); várias etapas descrevem coisas já implementadas de outro jeito e outras nunca feitas (Emissor de Contenção, purificador, traje T2 `reinforced_eva_suit`, NPC `stranded_astronaut`, `life_support_cell`). A seção "Registro de Classes Criadas" lista nomes que não batem com o código (ex.: `LUNAR_SILICON_ORE`, `REINFORCED_HULL_PLATING`).
- `.agent/rules/workflow.md`: regra do Antigravity (ler ROADMAP, executar só a etapa em andamento, parar até "APROVADO").
- `.agent/rules/git-sync.md` (`007d36c`, `5817474`): regra do dono do repositório para o agente dele — manter `main` local e remota sincronizadas, `git add -A`, commit com título em português, `git push origin main` ao fim de cada tarefa.
- `wiki/`: wiki estática HTML/CSS/JS em PT-BR (`index.html`, `app.js`, `styles.css`, `data.js` com 54 entradas mantidas à mão; imagens em `wiki/assets/img`, 4,3 MB). Os dados da wiki são copiados à mão do jogo e podem divergir.

### 1.4 Nomes legados
O projeto já se chamou "Luna Desolate" e "Lost on the Moon". Sobras: classe `LunaDesolate`, campo `ModCreativeTabs.LOST_ON_THE_MOON_TAB`, título "LOST ON THE MOON" no ROADMAP. O nome oficial é **Last on the Moon**; o mod ID `lastonthemoon` nunca mudou.

## 2. Mapa de pacotes

```
com.samtche.lastonthemoon
├── LunaDesolate                  @Mod: registra config CLIENT e todos os DeferredRegisters
├── registry/                     DeferredRegisters (ModBlocks, ModItems, ModEntities, ModBlockEntities, ModMenuTypes,
│                                 ModAttachments, ModDataComponents, ModRecipes, ModParticles, ModFeatures,
│                                 ModStructures, ModArmorMaterials, ModCreativeTabs)
├── block/                        24 classes de bloco + state/OxygenSealerState
│   └── entity/                   13 block entities (base AbstractMachineBlockEntity)
├── item/                         OxygenTankItem, DroneBatteryItem, BasicEvaChestplateItem, SuitModuleItem,
│                                 Helium3CrystalItem, Helium3DustItem, CircuitItem
├── entity/                       7 mobs + SporeProjectileEntity
├── menu/                         MachineMenu (+MachineKind), EvaSuitMenu, EmergencyLockerMenu,
│                                 FabricationBenchMenu (+FabricationBlueprints)
├── recipe/                       AlloySmeltingRecipe (único recipe type)
├── network/                      ModNetwork (2 payloads C2S)
├── event/                        handlers de jogo: oxigênio, gravidade, física do vácuo, corrupção,
│                                 spawn da nave, capabilities, comandos, atributos/spawn placements, combustível
├── world/atmosphere/             LunarEnvironmentHelper (isMoon / isPressurized)
├── worldgen/                     ModWorldGen (bootstrap de worldgen p/ datagen), CrashedSurveyVesselBuilder,
│                                 LunarSpawnSavedData, feature/ (4), structure/ (outpost)
├── compat/                       LunaJadePlugin
├── client/                       ClientEvents, EvaVisorHudOverlay, LunarSkyEffects, VacuumAcousticsHandler,
│                                 ModClientConfig, gui/ (tela de título, menu de pausa), screen/ (5), model/ (11),
│                                 renderer/ (11), particle/ (3)
└── datagen/                      DataGenerators + 9 providers
```

## 3. Ciclo de vida e barramentos

- `LunaDesolate(IEventBus, ModContainer)`: `registerConfig(CLIENT, ModClientConfig.SPEC)` e `register(modEventBus)` de cada registry, nesta ordem: DataComponents, Attachments, ArmorMaterials, Blocks, BlockEntities, Items, Recipes, Entities, MenuTypes, CreativeTabs, Features, Structures, Particles.
  - Atenção: `ModClientConfig` fica no pacote `client` e importa `net.minecraft.client.Minecraft`; é referenciado pela classe principal comum. Provavelmente funciona no servidor dedicado (o método que usa `Minecraft` não é chamado), mas precisa de teste com `runServer`.
- Assinantes `@EventBusSubscriber(modid = ...)` **sem** `bus` explícito: `ModCapabilities` (RegisterCapabilitiesEvent, evento de mod bus), `ModEntityEvents` (EntityAttributeCreationEvent / RegisterSpawnPlacementsEvent, mod bus), `ModNetwork` (RegisterPayloadHandlersEvent, mod bus), `DataGenerators` (GatherDataEvent, mod bus), `ClientEvents` (mistura eventos de mod bus `Register*` com eventos de game bus `RenderGuiLayerEvent`, `ClientTickEvent`, `ScreenEvent.Opening`), `PlayerOxygenHandler`, `LunarGravityHandler`, `CorruptionHazardEvents`, `LunarSpawnEvents`, `ModCommands`, `LunarPhysicsEvents`, `ModFuelEvents` (game bus).
  - ✔ Funciona: o FML 4.0.45 detecta o barramento por método pelo tipo do evento (`IModBusEvent` → mod bus) e o atributo `bus` está depreciado; os dois usos explícitos foram removidos na Fase 0. Não acrescente `bus = ...`.
- Lado cliente: `ClientEvents` e `VacuumAcousticsHandler` com `value = Dist.CLIENT`.

## 4. Referência classe por classe

### 4.1 registry/
- **ModBlocks** — `DeferredRegister.Blocks`; helper `registerBlock(name, supplier)` registra bloco **e** `BlockItem` simples via `ModItems.ITEMS.registerSimpleBlockItem`. 60 blocos (`ancient_scrap_block` removido no `f557971`, `corrupted_fossilized_rib` no `05ef2ae`; 4 plantas da floresta adicionadas em `b4dc45c`/`1821c7e`/`82d5cb9`; `icicle` em `eb0f5bc`, sem item desde `df5c7ac`; `glowing_selenite_vines_plant`, `icicle` e `crystalline_crimson_cluster` registrados direto em `BLOCKS`, sem item). `machineProps(light)` dá luz quando `POWERED`. Propriedades notáveis: `lunar_ice` e `corrupted_lunar_ice` usam a classe `LunarGlassBlock` (conectável, translúcida); `titanium_block` usa `ConnectedBlock`; as três chapas de casco usam `HullPlatingBlock` (extends `ConnectedBlock`); `helium3_ore` é emissivo (luz 11); `geothermal_siphon` acende (7) com `LIT`.
- **ModItems** — `DeferredRegister.Items`; constantes de capacidade de tanque (6.000/12.000/24.000/48.000). 51 itens (`titanium_ingot` e `circuit_board_t1` removidos; `thermal_berry` comestível adicionado em `a287531`; `circuit_tier_1..5` adicionados como `CircuitItem`, com FQCN inline). Tanque eterno usa capacidade do T4 e `infinite=true`. Bateria `drone_battery` 10.000 FE. EVA T1 com material `basic_eva` e durabilidade `Type.getDurability(16)`. 5 módulos (`SuitModuleItem` com chave de tooltip; raridade UNCOMMON, scanner RARE). 7 spawn eggs (`DeferredSpawnEggItem`).
- **ModEntities** — 8 tipos (tamanhos e categorias em `SISTEMAS_E_NUMEROS.md` §4).
- **ModBlockEntities** — 13 tipos (`icicle` desde `eb0f5bc`); usa nomes de classe totalmente qualificados em metade deles (inconsistente).
- **ModMenuTypes** — 4 menus via `IMenuTypeExtension.create(...::fromNetwork)`.
- **ModAttachments** — 6 attachments de jogador, todos com `.serialize(Codec)` e `.sync(ByteBufCodecs)`; nenhum com `copyOnDeath` (morrer reseta tudo para o padrão).
- **ModDataComponents** — `oxygen_charge` e `energy_charge` (Integer, persistente e sincronizado).
- **ModRecipes** — `alloy_smelting` (RecipeType + Serializer).
- **ModParticles** — `spore_smoke`, `corrupted_geyser_steam`, `selenite_spore` (`SimpleParticleType`).
- **ModFeatures** — `ice_stalagmite`, `lunar_tree`, `lunar_crater`, `crimson_corruption` (todas `NoneFeatureConfiguration`).
- **ModStructures** — structure type `lunar_outpost` e piece type `lunar_outpost_piece`.
- **ModArmorMaterials** — `basic_eva` (defesa 2/5/4/2, corpo 4, encantabilidade 10, reparo com ferro ou liga Ti-Fe (antes: ferro ou `titanium_ingot`), camada `lastonthemoon:basic_eva`).
- **ModCreativeTabs** — aba `lastonthemoon_tab` com lista manual de tudo (inclui tanques cheios via `createFullStack()`).

### 4.2 block/
- **SimpleMachineBlock** (`BaseEntityBlock`) — base de 8 máquinas: `FACING` + `POWERED`. Recebe uma fábrica de BE. `useItemOn`: com Shift insere o item da mão nos slots (qualquer slot) ou, de mão vazia, extrai do último slot com item; senão abre o menu escrevendo `BlockPos` + `ordinal` do `MachineKind`. `sendStatus` monta mensagem de status **em português hardcoded** por tipo (`switch` com pattern matching). `onRemove` chama `drops()` e, se for selador, `OxygenSealerBlockEntity.unregister`. `getTicker` devolve um ticker único que faz `switch` pelo tipo da BE (não valida o `BlockEntityType`) e depois sincroniza `POWERED = energia > 0` com `setBlock(..., 3)`.
  - Armadilha: `CODEC = simpleCodec(SimpleMachineBlock::new)` usa o construtor que cria `OxygenSealerBlockEntity`; subclasses herdam esse codec errado.
- **OxygenSealerBlock** — adiciona `SEALER_STATE` (`unsealed`/`pressurizing`/`sealed`).
- **AlloySmelterBlock**, **HydrogenGeneratorBlock**, **CrimsonRtgBlock** — adicionam `LIT` e `animateTick` com partículas/sons vanilla (fogo de alto-forno, beacon ambient).
- **LunarPanelBlock** / **GeothermalSiphonBlock** — `BaseEntityBlock` próprios (não usam a base de máquinas), formas voxel custom, clique mostra status em inglês hardcoded, ticker via `createTickerHelper`. O sifão fica `LIT` quando há `geothermal_vent` embaixo.
- **SpaceshipAirlockDoorBlock** — porta 1×2 (`HALF`, `FACING`, `OPEN`, `POWERED`); render `ENTITYBLOCK_ANIMATED` (GeckoLib); fechada = colisão de bloco cheio (por isso veda o selador); aberta = duas folhas laterais de 2 px. Abre por clique ou redstone (`neighborChanged`). Cria BE nas duas metades; o renderer só desenha a de baixo. Não existe "sensor de proximidade" apesar do javadoc/README.
- **EmergencyLockerBlock** — armário 1×2 (`HALF`, `FACING`, `OPEN`); BE só na metade de baixo; abre menu de 108 slots; animação de porta via `OPEN`.
- **FabricationBenchBlock** (`HorizontalDirectionalBlock`, desde `d9652cc`) — `FACING` definido pela direção do jogador ao colocar; codec próprio; abre `FabricationBenchMenu` (sem BE). Modelo gerado com uma segunda camada emissiva (`*_glow`) no topo e na frente.
- **ConnectedBlock** / **LunarGlassBlock** / **HullPlatingBlock** — 6 booleanas (`NORTH..DOWN`) = "vizinho é o mesmo bloco". Para vidro/gelo/titânio o blockstate multipart desenha moldura nas faces não conectadas. Para as chapas de casco as booleanas não são usadas pelo modelo (o CTM é feito pelo `HullPlatingBakedModel`), mas multiplicam os estados (64 por bloco).
- **CorruptedRegolithBlock** — random tick: vira `lunar_regolith` se coberto por bloco opaco; com 1/3 de chance tenta 4 alvos em 3×5×3 e converte `lunar_regolith` exposto. Espalhamento sem limite global.
- **CrimsonPlantBlock** (`BushBlock`) — flora corrompida; `mayPlaceOn` lista fixa de solos; partículas; contato com espinhos (`contactDamage`) dá 1 de dano tipo cacto exceto com botas EVA. Bug: adiciona partícula no lado servidor (`CrimsonPlantBlock.java:96`, sem efeito).
- **SporeLanternMushroomBlock**, **ThermalBerryBushBlock** (`BushBlock` decorativos com partículas), **GlowingSeleniteVinesBlock**/**GlowingSeleniteVinesPlantBlock** (`GrowingPlantHeadBlock`/`BodyBlock`, crescem para baixo) — desde `b4dc45c`…`82d5cb9`; colocados pelo `LunarTreeFeature`.
- **IcicleBlock** (`Block` + `Fallable` + `EntityBlock`, `eb0f5bc`) — sincelo de 1–2 blocos com propriedade `TIP`; `canSurvive` exige apoio em cima; cai por falta de apoio (`updateShape` agenda tick), por projétil (`onProjectileHit`) ou pela block entity; `triggerFall` cria `FallingBlockEntity` com `setHurtsEntities(4, 20)` e `dropItem = false`; dano `fallingStalactite`. Loot: 1 `lunar_ice_shard` (desde `df5c7ac`). Ver `SISTEMAS_E_NUMEROS.md` §5 e B-56.
- **CrimsonVeinMeshBlock** (`MultifaceBlock`), **CorruptedAnorthositeBlock**, **SporeGeyserBlock**, **Helium3OreBlock**, **ScrapBlock**, **GeothermalVentBlock** (pisar reduz hipotermia em 10), **LunarRegolithBlock** (partículas de poeira ao correr/cair), **BioluminescentLunarMossBlock** (osso de farinha espalha musgo em 5×5 sobre basalto/regolito), **OxygenFernBlock** (`BushBlock`, bolhas; aceita musgo, solo de selenita, regolito, basalto, `#dirt`).

### 4.3 block/entity/
- **AbstractMachineBlockEntity** — `ModEnergyStorage` (subclasse de `EnergyStorage` com `setEnergy/addInternal/extractInternal`), `ItemStackHandler` sem validação de slot, `ContainerData` com 7 índices (energia, máx, O₂, máx O₂, progresso, máx progresso, status), `createMenu` → `MachineMenu`, `getDisplayName` = `Component.literal(MachineKind.defaultTitle)` (PT hardcoded), `drops()`, `pushEnergyToNeighbors(level, maxPerFace)`, NBT `Energy`/`Inventory`. Nenhuma BE sobrescreve `getUpdateTag`/`getUpdatePacket` → o cliente nunca recebe estado das BEs.
- **OxygenSealerBlockEntity** — ver `SISTEMAS_E_NUMEROS.md` §2. Guarda as salas num **`static Map<ResourceKey<Level>, Map<BlockPos, Set<BlockPos>>> ACTIVE_ROOMS`** (`:34`), compartilhado por todo o processo. Desde a Fase 1 (B-05, mínimo): só o servidor lê e escreve; limpo por nível no `LevelEvent.Unload` e inteiro no `ServerStoppedEvent` (`world/atmosphere/SealedRoomLifecycleEvents`); a sala sai do mapa no `setRemoved` da BE (quebra e descarregamento do chunk) e o selador escaneia de novo no primeiro tick depois de carregar. Métodos estáticos `isPositionPressurized` (ar da sala), `isBlockInPressurizedRoom` (bloco com um vizinho na sala, B-04), `feedOxygenToRoom`, `unregister`, `clearRooms`, `clearAllRooms`. A reescrita completa (`AtmosphereManager` por nível) continua prevista para a Fase 3. Flood-fill em `updateSealStatus` com `HashSet<BlockPos>` + `ArrayDeque`, critério de parede `isCollisionShapeFullBlock` (`:158`, `:184`).
- **ElectrolyzerBlockEntity**, **ElectrostaticSeparatorBlockEntity**, **AlloySmelterBlockEntity**, **HydroponicPlanterBlockEntity**, **CosmicCollectorBlockEntity**, **HydrogenGeneratorBlockEntity**, **CrimsonRtgGeneratorBlockEntity** — lógica de cada máquina em `static tick(...)`; entradas/saídas hardcoded em Java (exceto a fundidora, que usa receitas JSON). Números em `SISTEMAS_E_NUMEROS.md` §3.
- **LunarPanelBlockEntity**, **GeothermalSiphonBlockEntity** — `BlockEntity` simples com `ModEnergyStorage` e cópia própria de `pushEnergyToNeighbors` (3 cópias desse código no projeto).
- **IcicleBlockEntity** (`eb0f5bc`) — só na ponta: a cada 8 ticks procura `LivingEntity` abaixo (3,2 × 10 × 3,2) e chama `IcicleBlock.triggerFall`. Nada salvo em NBT. Ticker no servidor (B-56).
- **SpaceshipAirlockDoorBlockEntity**, **EmergencyLockerBlockEntity** — `GeoBlockEntity`; o armário controla `openCount` (não persistido) para abrir/fechar a porta e tocar som.

### 4.4 item/
- **OxygenTankItem** — `stacksTo(1)`; carga em `oxygen_charge` (ticks de O₂); barra azul; tanque infinito ignora `setOxygen` e reporta sempre cheio; brilho (foil) se infinito.
- **DroneBatteryItem** — `stacksTo(1)`; `energy_charge`; **padrão = cheia** quando o componente não existe; `consumeEnergy`. Não expõe capability de energia → nenhum carregador consegue recarregar.
- **BasicEvaChestplateItem** — peitoral com 4 slots guardados em `DataComponents.CONTAINER` (0 O₂, 1 bateria, 2–3 módulos). Shift+clique direito abre o menu; tecla C (payload) abre se equipado. Helpers estáticos `getContents/saveContents/getSlotStack/setSlotStack/hasModule` (cada chamada copia a lista inteira).
- **SuitModuleItem** — item com tooltip; efeitos implementados em `PlayerOxygenHandler`/`LunaJadePlugin`.
- **Helium3CrystalItem/Helium3DustItem** — só tooltip e brilho (cristal: chaves `.desc` e `.usage`).
- **CircuitItem** (`fe339ac`) — guarda o `tier` (1–5); tooltip "Tech Tier I…V" com `Component.literal` (não traduzido) colorido por tier + `tooltip.lastonthemoon.circuit_tier_N`.

### 4.5 menu/
- **MachineKind** — enum com nº de slots, flags de barras, título **PT hardcoded** e "badge" (`MachineKind.java:7`). A ordem do enum é enviada pela rede (ordinal) → reordenar quebra menus.
- **MachineMenu** — slots por tipo (posições fixas), 36 slots do jogador, `quickMoveStack` genérico (move para qualquer slot da máquina, inclusive saídas), `stillValid` só por distância (`MachineMenu.java:166`), não verifica se o bloco ainda existe.
- **EvaSuitMenu** — slots da mochila sobre um `SuitContentsContainer` (desde a Fase 1): visão ao vivo do `minecraft:container` do peitoral, que relê o componente quando outro código o trocou (o dreno do `PlayerOxygenHandler`) e grava de volta a cada mudança feita pelo menu. Antes copiava o conteúdo para um `SimpleContainer` e gravava a cópia ao fechar, desfazendo o consumo (B-03). Slots filtrados por classe de item, máx. 1; o slot de O₂ aceita só `oxygen_tank_basic` (desde `ed5624a`). Aberto pela mão secundária, usa o índice errado de inventário (B-57).
- **EmergencyLockerMenu** — 108 slots (12×9) + 36; `fromNetwork` lança exceção se a BE não existir no cliente (`:30`).
- **FabricationBenchMenu** — menu sem slots; a tela manda `CraftBlueprintPayload`.
- **FabricationBlueprints** — 12 "blueprints" hardcoded (`:79`; `titanium_block` agora custa 8 ligas e `circuit_board_t1` virou `circuit_tier_1`): consomem itens do inventário (por `Item`, ignorando componentes) e entregam o resultado; categorias com rótulos PT hardcoded.

### 4.6 recipe/
- **AlloySmeltingRecipe** (record) — `input_a`, `input_b` (ordem indiferente), `result`, `byproduct` opcional, `energy_per_tick` (40), `process_time` (160). `matches` retorna `false` no cliente (`:33`), o que atrapalha visualizadores de receita. Única receita JSON: `data/lastonthemoon/recipe/alloy_smelting_silicon.json` (escrita à mão, fora do datagen).

### 4.7 network/
- **ModNetwork** — registrar versão `"1"`. `OpenSuitMenuPayload` (vazio; servidor abre o menu do peitoral equipado) e `CraftBlueprintPayload(String id)` (servidor confere se o menu aberto é a bancada, valida custo e fabrica). Sem pacotes S2C próprios (só sync de attachments).

### 4.8 event/
- **PlayerOxygenHandler** — o coração da sobrevivência (`PlayerTickEvent.Post`, só servidor). Também `LivingFallEvent` e `LivingKnockBackEvent` (amortecedor gravitacional) e `getArmorCorruptionLimit` (usado também pela HUD). Detecta mobs corrompidos por `getClass().getSimpleName()` (`:374`). Chama `setData` em attachments sincronizados quase todo tick.
- **LunarGravityHandler** — adiciona/remove modificadores transientes de `GRAVITY` e `SAFE_FALL_DISTANCE` ao entrar/sair da Lua.
- **LunarPhysicsEvents** — regras do vácuo (fogo, isqueiro, água, elytra, foguetes, camas/âncoras) e bloqueio de spawns (`onEntityNaturalSpawn`, `:203`). Mensagens PT hardcoded com `§`. Vários handlers rodam também no cliente e consultam o mapa estático de salas.
- **CorruptionHazardEvents** — `EntityTickEvent.Post` para todo `LivingEntity` a cada 20 ticks: dano wither 1,5 sobre blocos corrompidos.
- **LunarSpawnEvents** — `LevelEvent.Load` (constrói a nave se ainda não existir) e `PlayerLoggedInEvent` (teleporta no primeiro login; flag `lastonthemoon_spawned_at_ship` em `getPersistentData()`).
- **ModCapabilities** — FE + ItemHandler em todos os lados para as 8 máquinas; FE no painel e no sifão; ItemHandler no armário.
- **ModCommands** — `/lastonthemoon load_vessel` e `/lastonthemoon export_vessel` (permissão 2; mensagens PT hardcoded).
- **ModEntityEvents** — atributos e `SpawnPlacements` (REPLACE) de 7 mobs.
- **ModFuelEvents** (`8ac906e`) — `FurnaceFuelBurnTimeEvent`: `helium3_crystal` queima 32.000 ticks.

### 4.9 world/ e worldgen/
- **LunarEnvironmentHelper** — `isMoon(level)` (efeitos == `lastonthemoon:lunar_sky`) e `isPressurized(level,pos)` (fora da Lua sempre true). Outros 4 lugares repetem a checagem de "está na Lua" em vez de usar este helper.
- **ModWorldGen** — chaves e bootstrap (`RegistrySetBuilder`) de configured/placed features, 4 biomas, estrutura e structure set, dimension type, noise settings e world preset. Usado só pelo datagen; o resultado está em `src/generated/resources/data/lastonthemoon/worldgen` e `dimension_type`.
- **CrashedSurveyVesselBuilder** — constrói a nave bloco a bloco (cratera, casco, cockpit, propulsores, painéis, antena, baú inicial), usa blocos do FramedBlocks por nome se o mod existir (com camuflagem aplicada por **reflexão em classes internas**, `:469`), exporta/importa `StructureTemplate` em `config/lastonthemoon/crashed_vessel.nbt`, engole exceções (`:91`, `:116`). Tenta antes o template `lastonthemoon:crashed_vessel` do structure manager (não existe no mod).
- **LunarSpawnSavedData** — SavedData `lastonthemoon_spawn_ship` (`ShipSpawned`, `SpawnX/Y/Z`).
- **feature/** — `LunarCraterFeature`, `IceStalagmiteFeature`, `LunarTreeFeature` (só abaixo de Y 46–50, sem céu), `CrimsonCorruptionFeature` (flora, veias, cluster, pilar de colmeia, gêiser, costela fóssil).
- **structure/** — `LunarOutpostStructure` (um piece no centro do chunk) e `LunarOutpostPiece` (ruína 9×7×9 com baú de loot vanilla `simple_dungeon`).

### 4.10 compat/
- **LunaJadePlugin** (`@WailaPlugin`) — `addBeforeRenderCallback` que **esconde o Jade inteiro** se o jogador não tiver capacete EVA + módulo scanner no peitoral (`:35`), em qualquer dimensão. Componente de tooltip para `SimpleMachineBlock` lendo campos da BE **no cliente** (que nunca são sincronizados) com textos PT hardcoded. Tema `assets/lastonthemoon/jade_themes/eva_visor.json`.

### 4.11 client/
- **ClientEvents** — registra efeitos de dimensão, renderers, layers, extensões de armadura (modelo 3D do EVA; mostra o tanque nas costas se houver), telas, partículas, 4 keybinds, camada de HUD acima da hotbar, cancela vida/fome vanilla quando a HUD EVA está ativa, wrappers CTM em `ModelEvent.ModifyBakingResult` para as 3 chapas, **substitui qualquer `TitleScreen` por `LastTitleScreen`** (`:294`) e, desde `d45fdaf`, todo `PauseScreen` com menu completo por `LastPauseScreen`.
- **EvaVisorHudOverlay** (991 linhas) — HUD do visor (só 1ª pessoa com capacete EVA): painel de suporte de vida (O₂ total pulmão+tanques, energia, estado), bússola com "sinal" (entidade mais próxima entre tartaruga/cisto/drone/crawler em 48 blocos, buscada **a cada frame**), telemetria (gravidade, altitude, ambiente, radiação/corrupção), termômetro de corrupção, vitais (vida/fome) e diagnósticos. Sem capacete na Lua mostra só alerta de O₂ baixo. Desenho 100% procedural com `Tesselator`/`BufferUploader.drawWithShader` por primitiva (centenas de draw calls por frame). Varre blocos 13×7×13 (passo 2) a cada 10 ticks para corrupção. Textos com `pt ? "..." : "..."` (sistema de idioma próprio).
- **ModClientConfig** — `eva_hud.hudScale` (0,55–1,20, padrão 0,85) e `eva_hud.hudLanguage` (`AUTO`/`PT_BR`/`EN_US`).
- **LunarSkyEffects** — céu preto, 1.600 estrelas em VertexBuffer, sol pequeno, Terra fixa perto do horizonte com halo aditivo; sem nuvens e sem neblina.
- **VacuumAcousticsHandler** — na Lua fora de sala, embrulha sons (exceto MASTER, MUSIC, VOICE, PLAYERS) com volume ×0,18 e pitch ×0,72.
- **gui/LastTitleScreen**, **gui/LunarButton** — tela de título própria (fundo 1920×1080, logo, 5 botões PT hardcoded, rodapé), `shouldCloseOnEsc=false`.
- **gui/LastPauseScreen** (`d45fdaf`) — menu de pausa com a estética da tela de título: logo e `LunarButton`s com textos PT fixos (voltar, conquistas, estatísticas, opções, mods, LAN, sair).
- **screen/** — `MachineScreen` (desenho procedural com `SciFiGuiShapes`, status PT), `FabricationBenchScreen` (lista/categorias, botão "FABRICAR"), `EvaSuitScreen`, `EmergencyLockerScreen` (textura 256×280), `SciFiGuiShapes` (cópia das rotinas de polígono da HUD).
- **model/** — `BasicEvaArmorModel` (2 layers), `HullPlatingBakedModel` (CTM de 47 tiles por face via `ModelData`, sprites `block/<nome>/ctm_0..46`), GeoModels (`LunarGeoModel` genérico para 4 mobs; esconde o osso `crystals` da tartaruga), `EmergencyLockerModel`, `SpaceshipAirlockDoorModel`, modelos vanilla de `SeleneMoth`, `SeleniteWeaver`, `SporeLure`. **Mortos:** `LunarCrawlerModel`, `ResonanceCystModel`, `CorruptedDrillDroneModel` (~640 linhas, não registrados).
- **renderer/** — GeoEntityRenderers com camada emissiva (`LunarEmissiveGeoLayer`, textura `<id>_glow.png`, `entityTranslucentEmissive`), MobRenderers com `EyesLayer` emissiva, GeoBlockRenderers da porta (luz da frente, glowmask) e do armário, `EvaHelmetVisorLayer` (vidro do visor translúcido no jogador).
- **particle/** — 3 partículas animadas, fullbright.

### 4.12 datagen/
- **DataGenerators** — `DatapackBuiltinEntriesProvider(ModWorldGen.BUILDER)`, tag de world preset (`#minecraft:normal` → preset aparece em "Tipo de mundo"), loot (blocos + entidades), receitas, tags de bloco (ferramentas, `logs`, `leaves`), blockstates/modelos, modelos de item, lang `en_us` e `pt_br` (um único provider com `if (locale)`), tags de item (`ModItemTagProvider`, `487a150`: só `lastonthemoon:equipment_modules`).
- Não existem providers de: entity type tags, biome tags, damage types, advancements (além dos de desbloqueio de receita), sons, data maps.

## 5. Recursos

### 5.1 Escritos à mão (`src/main/resources`)
- `assets/lastonthemoon/animations` e `geo`: 6 modelos/animações GeckoLib (tortoise, drone, locker, crawler, cyst, airlock).
- `assets/lastonthemoon/models/block`: `geothermal_siphon`, `lunar_panel`, `oxygen_fern` (modelos complexos).
- `assets/lastonthemoon/particles`: 3 definições.
- `assets/lastonthemoon/jade_themes/eva_visor.json`.
- `assets/lastonthemoon/textures`: 389 de bloco (138 de 16×16, 245 de 64×64 — a maioria tiles CTM —, 6 de 128×128), 42 de item (16/32/64), 14 de entidade, 33 de partícula, 7 de GUI, 4 de armadura, 1 de ambiente (Terra 256×256). **Lixo não referenciado (~15 MB):** `textures/gui/bg.jpeg` (2,3 MB), `textures/gui/seletores.png` (7,6 MB, 2048²), `textures/models/armor/Gemini_Generated_Image_q1qquhq1qquhq1qq.png` (4,8 MB, nome com maiúsculas = caminho inválido para ResourceLocation). `textures/gui/title/title_bg.png` tem 3,2 MB (duplicado em `wiki/`).
- `data/c/tags/item`: `dusts`, `gems`, `ingots`, `raw_materials` (tags genéricas, sem subtags de material; `ingots` = carbono, liga Ti-Fe, silício).
- `data/lastonthemoon/tags/item/circuits.json` (escrita à mão, `fe339ac`): os 5 circuitos.
- `data/lastonthemoon/loot_table/entities`: moth, weaver, lure (escritos à mão; os outros 4 mobs são gerados).
- `data/lastonthemoon/neoforge/biome_modifier`: spawns de moth (18, 2–4), weaver (12, 1–2) e lure (10, 1–2) na `lunar_hidden_forest`.
- `data/lastonthemoon/recipe/alloy_smelting_silicon.json`.

### 5.2 Gerados (`src/generated/resources`, saída do `runData`; não editar à mão)
- No `05ef2ae`: 60 blockstates, modelos de bloco gerados + escritos à mão em `src/main/resources` (entre eles `icicle_base`/`icicle_tip` e `crimson_crystalline_spikes`), 108 modelos de item, lang `en_us`/`pt_br` (148 chaves cada, conjuntos idênticos).
- 60 loot tables de bloco, 4 de entidade (crawler, cyst, drone, tortoise).
- 74 receitas (52 `lastonthemoon:` + 22 `minecraft:`; no `fbca41a` eram 45 + 24 — estas últimas são receitas com ID no namespace `minecraft`, geradas por `oreSmelting`/`save(output)` sem namespace) + advancements de desbloqueio.
- Worldgen: 4 biomas, 13 configured + 13 placed features (`ore_selenite_soil` e `ore_geothermal_vent` desde a Fase 1), noise settings, estrutura + structure set, world preset, dimension type.
- Tags `minecraft`: `mineable/*`, `needs_iron_tool`, `needs_stone_tool`, `logs`, `leaves`, `worldgen/world_preset/normal`; de item, `stone_crafting_materials` e `stone_tool_materials` (pedregulho lunar, desde a Fase 1). Tag `lastonthemoon:equipment_modules`.
- Atenção: receitas com namespace `minecraft:` criadas por um mod podem colidir/sobrescrever receitas vanilla ou de outros mods com o mesmo caminho. Conferir os 22 arquivos em `src/generated/resources/data/minecraft/recipe/` e mover para o namespace do mod (com cuidado: mudar o ID de receita afeta só livros de receita/advancements, não mundos).

### 5.3 Chaves de tradução
- Todas as chaves de bloco/item existem em `en_us` e `pt_br`. Falta `entity.lastonthemoon.spore_projectile`. Falta a chave de config do plugin Jade.
- Strings visíveis **fora** do sistema de tradução: ver `DIAGNOSTICO.md` §B-11 (HUD inteira, tela de título, telas de máquina, status de máquinas, mensagens de vácuo, Jade, comandos, títulos de máquina, categorias de blueprint).
