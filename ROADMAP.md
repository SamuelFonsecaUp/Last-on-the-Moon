# 🚀 PROJETO: LOST ON THE MOON (Mod Principal + Modpack Base)
**Engine:** Minecraft 1.21.1 | **Mod Loader:** NeoForge (Java 21) | **Mod ID:** `lastonthemoon`
**Inspiração:** Desolate Planet + Agmata (Sobrevivência Lunar Futurista, Pressurização, Processamento de Recursos, Corrupção Alienígena e Missão de Resgate em Mapa Único Fixo).

---

## 🧠 DIRETRIZES ESTRITAS PARA O AGENTE (ANTIGRAVITY)

1. **Execução Sequencial Obrigatória:** Você está terminantemente proibido de implementar código de etapas futuras. Trabalhe **exclusivamente** na etapa marcada como `[EM ANDAMENTO]`.
2. **Portão de Validação (Gatekeeper):** Ao terminar a implementação técnica de uma etapa, pare imediatamente, liste os arquivos criados/alterados, explique exatamente o que eu devo testar dentro do jogo (`./gradlew runClient`) e mude o status da etapa para `[AGUARDANDO VALIDAÇÃO]`.
3. **Regra de Avanço:** Só mude a etapa atual para `[CONCLUÍDA]` e a próxima para `[EM ANDAMENTO]` quando eu responder explicitamente com a palavra **`APROVADO`**. Se eu reportar bugs ou pedir ajustes, corrija dentro da mesma etapa antes de avançar.
4. **Padrão Técnico NeoForge 1.21.1:**
   - Utilize `DeferredRegister` para todos os registros (Blocos, Itens, BlockEntities, Menus, CreativeTabs, DataAttachments).
   - Utilize **Data Attachments** (`AttachmentType`) para dados persistentes no jogador (como Oxigênio e Radiação/Corrupção), nunca NBT legado de jogador.
   - Utilize **Capabilities** (`Capabilities.ItemHandler`, `Capabilities.EnergyStorage`, `Capabilities.FluidHandler`) em todas as máquinas para garantir compatibilidade nativa com mods externos (Pipez, LaserIO, Mekanism, AE2, Create).
   - Gere DataGen (Modelos de bloco/item, Blockstates, Loot Tables, Receitas e Tags) via código sempre que possível para evitar erros de JSON manual.
5. **Memória de Arquitetura:** Ao final de cada etapa concluída, atualize a seção **"Registro de Classes Criadas"** no final deste arquivo para manter o contexto técnico atualizado.

---

## 📋 CRONOGRAMA DE ETAPAS (FATIAS VERTICAIS)

### ✅ ETAPA 0: Setup e Validação do Ambiente `[CONCLUÍDA]`
**Objetivo:** Garantir que o MDK do NeoForge 1.21.1 compila e abre o cliente sem erros.
- **Tarefas:**
  - Verificar `gradle.properties` (configurar `mod_id=lastonthemoon`, `mod_name=Luna Desolate`, `mod_group_id=com.samtche.lastonthemoon`).
  - Limpar classes de exemplo desnecessárias do MDK, mantendo apenas a classe principal `@Mod("lastonthemoon")` limpa e funcional.
  - Criar uma `CreativeModeTab` exclusiva do mod ("Luna Desolate").
- **Critério de Aceite (Teste In-Game):** O comando `./gradlew runClient` abre o jogo, o mod aparece ativo no menu "Mods" e a aba criativa existe sem crashes no log.

---

### ✅ ETAPA 1: Terreno Lunar Básico (Blocos e Itens) `[CONCLUÍDA]`
**Objetivo:** Criar os primeiros elementos físicos da Lua e validar o pipeline de texturas/modelos (DataGen -> NeoForge).
- **Tarefas:**
  - Criar os blocos:
    1. `lunar_regolith` (Regolito Lunar - bloco base da superfície, quebrável com pá).
    2. `lunar_basalt` (Basalto Lunar - subsolo profundo, quebrável com picareta).
    3. `lunar_ice` (Gelo Lunar - crateras, fonte primária de água/oxigênio).
    4. `ancient_scrap_block` (Sucata Espacial Compactada - coletável nas ruínas do mapa fixo).
  - Criar os itens:
    1. `oxygen_tank_basic` (Tanque de Oxigênio Básico - item com durabilidade/data component armazenando carga de O2).
    2. `raw_silicon` e `lunar_dust` (materiais intermediários).
  - Configurar DataGen básico para `blockstates`, `models`, `loot_tables`, `tags` e `en_us` / `pt_br` lang files.
- **Critério de Aceite (Teste In-Game):** Todos os blocos e itens aparecem na aba criativa, podem ser colocados/minerados e possuem nomes traduzidos corretamente.

---

### 🟢 ETAPA 2: Geração de Mundo Lunar, Céu Espacial e Gravidade `[AGUARDANDO VALIDAÇÃO]`
**Objetivo:** Fazer o mundo gerar como uma superfície lunar estéril, com gravidade reduzida e céu negro estrelado, pronto para receber o mapa fixo.
- **Tarefas:**
  - Configurar Worldgen Data-Driven (JSON/DataGen): Bioma único `lunar_surface`, removendo árvores, rios, oceanos, grama, estruturas vanilla e spawn de animais.
  - Configurar `NoiseGeneratorSettings` para gerar terreno cinza com `lunar_regolith` na camada superior e `lunar_basalt` abaixo.
  - Registrar `DimensionSpecialEffects` no cliente: remover nuvens e neblina azul, forçar céu negro espacial estrelado.
  - Ajustar `Attributes.GRAVITY` e `Attributes.SAFE_FALL_DISTANCE` do jogador na superfície lunar para simular a baixa gravidade da Lua (~1/6 da Terra).
- **Critério de Aceite (Teste In-Game):** Ao criar um novo mundo, você nasce em um deserto lunar cinza sem árvores ou animais, sob um céu preto estrelado e com pulo de baixa gravidade funcionando suavemente.

---

### ⚪ ETAPA 2: Sistema de Sobrevivência — Oxigênio e Vácuo `[BLOQUEADA]`
**Objetivo:** Implementar o relógio de tensão principal: o jogador precisa de oxigênio fora de áreas seguras e o esforço físico acelera o consumo.
- **Tarefas:**
  - Registrar `DataAttachment` `PLAYER_OXYGEN` (inteiro, padrão `6000` ticks = 5 minutos base).
  - Criar evento `PlayerTickEvent.Post` (Server-side):
    - Verificar se o jogador está no modo Survival/Adventure.
    - Taxa de consumo base: `-1` de O2 por tick ao ar livre.
    - Multiplicador de esforço: `-2` por tick se estiver correndo (`isSprinting()`), pulando ou minerando.
    - Se o jogador estiver segurando ou equipando um `oxygen_tank_basic` com carga, drenar do tanque antes de drenar o pulmão do jogador.
    - Quando O2 chegar a `0`, aplicar dano periódico de sufocamento (`DamageTypes.DROWN` ou dano customizado de vácuo).
  - Criar HUD simples na tela (`RegisterGuiLayersEvent`) mostrando uma barra azul de Oxigênio e o tempo restante estimado em `MM:SS`.
- **Critério de Aceite (Teste In-Game):** Ao entrar no Survival, a barra de O2 desce em tempo real, desce mais rápido ao correr, recarrega se tiver tanque carregado e causa dano quando zera.

---

### ⚪ ETAPA 3: Pressurização de Ambientes (Selador / Airlock) `[BLOQUEADA]`
**Objetivo:** Permitir que o jogador crie bases seguras e salas pressurizadas no mapa lunar.
- **Tarefas:**
  - Criar o bloco `oxygen_sealer` (Selador de Ambiente) com `BlockEntity`.
  - Implementar algoritmo de busca espacial (*Flood Fill* / BFS limitado a um máximo de `512` blocos conectados de ar) que verifica se o recinto está completamente fechado por blocos sólidos ou portas herméticas.
  - Se o recinto for válido e o Selador tiver energia/oxigênio interno, registrar o volume como **Área Pressurizada**.
  - Atualizar o `PlayerTickEvent` da Etapa 2: se as coordenadas do jogador estiverem dentro de uma Área Pressurizada ativa, interromper o gasto de O2 e recarregar gradualmente o pulmão e o tanque do jogador.
  - Adicionar feedback visual (partículas sutis ou status no bloco: "AMBIENTE SELADO" vs "VAZAMENTO DETECTADO").
- **Critério de Aceite (Teste In-Game):** Fechar uma sala de 5x5x3 com o Selador ligado para o consumo de O2 e recarrega o tanque; quebrar 1 bloco da parede causa despressurização imediata e o consumo volta.

---

### ⚪ ETAPA 4: Máquina de Processamento #1 — Eletrolisador Lunar `[BLOQUEADA]`
**Objetivo:** Criar o loop inicial de recursos sustentáveis (Gelo Lunar -> Oxigênio + Hidrogênio) usando Capabilities padrão.
- **Tarefas:**
  - Criar bloco `electrolyzer` com `BlockEntity`, `AbstractContainerMenu` (GUI) e `Screen`.
  - Expor Capabilities padrão do NeoForge: `IItemHandler` (entrada de Gelo Lunar), `IEnergyStorage` (RF/FE) e `IFluidHandler` (tanque interno de Oxigênio).
  - Adicionar slot de recarga rápida na GUI para inserir o `oxygen_tank_basic` e enchê-lo.
  - Implementar receita de processamento com barra de progresso na interface.
- **Critério de Aceite (Teste In-Game):** Inserir Gelo Lunar e energia (pode ser via creative energy cell de teste ou gerador simples) processa o gelo, enche o tanque interno e recarrega o Tanque de Oxigênio do jogador; funis/canos conseguem inserir itens automaticamente.

---

### ⚪ ETAPA 5: Máquina de Processamento #2 — Separador Eletrostático `[BLOQUEADA]`
**Objetivo:** Processar o Regolito Lunar e Sucata Espacial em materiais para progressão tecnológica e integração com outros mods.
- **Tarefas:**
  - Criar bloco `electrostatic_separator` com `BlockEntity`, GUI e `RecipeType` customizado (data-driven via JSON para suportar integração futura com JEI).
  - Configurar chances de subprodutos (ex.: 1 Regolito Lunar -> 60% Poeira Lunar, 30% Silício Bruto, 10% Fragmento de Gelo).
  - Garantir extração automática de itens pelos lados configurados via `IItemHandler`.
- **Critério de Aceite (Teste In-Game):** Processar regolito gera múltiplos recursos conforme probabilidades e funciona com automação externa.

---

### ⚪ ETAPA 6: A Ameaça — Corrupção Alienígena e Contenção `[BLOQUEADA]`
**Objetivo:** Criar a mecânica narrativa inspirada em Agmata: uma biomassa que se espalha lentamente pelo mapa e exige barreiras de contenção.
- **Tarefas:**
  - Criar bloco `alien_corruption` (textura escura/pulsante) com `RandomTick` controlado.
  - Lógica de propagação: verifica blocos adjacentes (`lunar_regolith`); se não houver um **Emissor de Contenção** num raio de `16` blocos, tem uma baixa chance configurável de converter o bloco vizinho.
  - Efeito no jogador: estar pisando ou num raio de 3 blocos da corrupção dobra o consumo de O2 e aplica interferência visual leve na HUD.
  - Criar o bloco `containment_emitter` (Emissor Sônico) que consome energia contínua para bloquear a propagação no seu raio e permitir que uma ferramenta (`purifier_torch` ou módulo do traje) limpe os blocos corrompidos.
- **Critério de Aceite (Teste In-Game):** A corrupção se espalha naturalmente em testes acelerados, para exatamente na borda do raio do Emissor Sônico e pode ser purificada pelo jogador.

---

### ⚪ ETAPA 7: Trajes Avançados e Objetivo de Resgate (NPC) `[BLOQUEADA]`
**Objetivo:** Fechar o arco de progressão até o resgate do sobrevivente no mapa fixo.
- **Tarefas:**
  - Criar conjunto de Armadura/Traje Espacial Tier 2 (`reinforced_eva_suit`) que reduz o consumo base de O2 em 50% e anula a interferência da Corrupção.
  - Criar Entidade NPC `stranded_astronaut` (Sobrevivente Preso):
    - Inicia em estado `TRAPPED / DORMANT` dentro de uma cápsula sem energia.
    - Ao receber um item específico de ativação (`life_support_cell`) ou ser conectado a uma sala pressurizada, muda para o estado `FOLLOWING` (segue o jogador até a nave/base de extração).
- **Critério de Aceite (Teste In-Game):** O NPC permanece aguardando até receber a célula de suporte de vida, passa a seguir o jogador desviando de obstáculos e conclui o objetivo ao entrar na zona segura da base principal.

---

## 🗂️ REGISTRO DE CLASSES CRIADAS (ATUALIZADO PELO AGENTE)
*Esta seção será preenchida automaticamente pelo AntiGravity ao final de cada etapa concluída.*

- **Etapa 0:** `com.samtche.lastonthemoon.LunaDesolate` (`@Mod("lastonthemoon")`, `CREATIVE_MODE_TABS`, `LUNA_DESOLATE_TAB`)
- **Etapa 1:** `ModDataComponents` (`OXYGEN_CHARGE`), `OxygenTankItem`, `LunarGlassBlock`, `ModItems` (`OXYGEN_TANK_BASIC`, `RAW_SILICON`, `LUNAR_DUST`, `RAW_ILMENITE`, `TITANIUM_INGOT`, `HELIUM3_CRYSTAL`), `ModBlocks` (`LUNAR_REGOLITH`, `LUNAR_BASALT`, `LUNAR_ICE`, `CORRUPTED_LUNAR_REGOLITH`, `CORRUPTED_LUNAR_BASALT`, `CORRUPTED_LUNAR_ICE`, `LUNAR_SILICON_ORE`, `LUNAR_ILMENITE_ORE`, `LUNAR_IRON_ORE`, `HELIUM3_ORE`, `LUNAR_COBBLESTONE`, `POLISHED_LUNAR_BASALT`, `LUNAR_BASALT_BRICKS`, `CRACKED_LUNAR_BASALT_BRICKS`, `ANCIENT_SCRAP_BLOCK`, `TITANIUM_BLOCK`, `REINFORCED_HULL_PLATING`, `LUNAR_GLASS`), `ModCreativeTabs`, `DataGenerators`, `ModBlockStateProvider`, `ModItemModelProvider`, `ModLanguageProvider`, `ModBlockLootTableProvider`, `ModBlockTagProvider`, `ModRecipeProvider`
- **Etapa 2:** `ModWorldGen` (4 biomas: `LUNAR_SURFACE_BIOME`, `LUNAR_ICE_FIELDS_BIOME`, `LUNAR_CORRUPTED_WASTES_BIOME`, `LUNAR_HIDDEN_FOREST_BIOME`; `Carvers.CAVE`/`CAVE_EXTRA_UNDERGROUND`/`CANYON`; `LUNAR_OUTPOST_STRUCTURE`/`LUNAR_OUTPOST_STRUCTURE_SET`; `LUNAR_DIMENSION_TYPE`, `LUNAR_NOISE_SETTINGS`, `LUNAR_WORLD_PRESET`), `ModFeatures` (`ICE_STALAGMITE`, `LUNAR_TREE`, `LUNAR_CRATER`), `IceStalagmiteFeature`, `LunarTreeFeature`, `LunarCraterFeature`, `ModStructures` (`LUNAR_OUTPOST_TYPE`, `LUNAR_OUTPOST_PIECE`), `LunarOutpostStructure`, `LunarOutpostPiece`, `ModBlocks` (`+LUNAR_LOG`, `LUNAR_LEAVES`, `LUNAR_MOSS`), `ModAttachments` (`SONIC_INTERFERENCE`, `PLAYER_OXYGEN`, `IN_PRESSURIZED_AREA`), ..., `EvaVisorHudOverlay` `ModEntities` (`LUNAR_CRAWLER`, `RESONANCE_CYST`, `CORRUPTED_DRILL_DRONE`), `LunarCrawlerEntity`, `ResonanceCystEntity`, `CorruptedDrillDroneEntity`, `ModEntityEvents`, `LunarCrawlerModel`, `LunarCrawlerRenderer`, `ResonanceCystModel`, `ResonanceCystRenderer`, `CorruptedDrillDroneModel`, `CorruptedDrillDroneRenderer`, `ModEntityLootTableProvider`, `ModItems` (`+SCRAP_METAL`, `CRIMSON_SHARD`, `DAMAGED_THRUSTER`, `DRONE_BATTERY`, `LUNAR_CRAWLER_SPAWN_EGG`, `RESONANCE_CYST_SPAWN_EGG`, `CORRUPTED_DRILL_DRONE_SPAWN_EGG`), `ModWorldPresetTagsProvider`, `LunarSkyEffects`, `ClientEvents`, `LunarGravityHandler`, `ModArmorMaterials` (`BASIC_EVA`), `ModDataComponents` (`+ENERGY_CHARGE`), `ModAttachments` (`+PLAYER_OXYGEN`), `ModMenuTypes` (`EVA_SUIT_MENU`), `DroneBatteryItem`, `SuitModuleItem`, `BasicEvaChestplateItem`, `BasicEvaArmorModel`, `EvaHelmetVisorLayer`, `EvaSuitMenu`, `EvaSuitScreen`, `ModNetwork` (`OpenSuitMenuPayload`), `PlayerOxygenHandler`, `EvaVisorHudOverlay`, `ModItems` (`+BASIC_EVA_*`, `REBREATHER_MODULE`, `VISOR_LAMP_MODULE`, `GRAV_DAMPER_MODULE`, `SEISMIC_PING_MODULE`)
- **Etapa 3:** *(Pendente)*
- **Etapa 4:** *(Pendente)*
- **Etapa 5:** *(Pendente)*
- **Etapa 6:** *(Pendente)*
- **Etapa 7:** *(Pendente)*
