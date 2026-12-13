# Sistemas de jogo e números (comportamento atual — upstream `05ef2ae` + Fase 1)

> Histórico: auditado no `fbca41a`; atualizado para o `d45fdaf`, o `82d5cb9`, o `a287531`, o `573df6a`, o `5961af2` e o `05ef2ae` (mudanças do dono do repositório em 13/12/2026, listadas em `DIAGNOSTICO.md` §8). Onde o comportamento mudou entre os dois, o texto diz "antes:".

> Este arquivo é a **especificação do comportamento atual**. Qualquer refatoração deve reproduzir estes números, a menos que a mudança esteja registrada como correção de bug no CHANGELOG ou tenha sido aprovada pelo usuário.
> "Tick" = 1/20 s. "Na Lua" = dimension type com efeitos `lastonthemoon:lunar_sky`.

## 1. Mundo

### 1.1 World preset `lastonthemoon:lunar_world`
- Aparece em "Tipo de mundo" (tag `#minecraft:normal`), nome traduzido em `generator.lastonthemoon.lunar_world`.
- **Overworld** substituído: dimension type `lastonthemoon:lunar_dimension_type`, gerador noise com `lastonthemoon:lunar_noise_settings` e bioma multi_noise.
- **Nether** e **End** do preset: geradores com noise vanilla do Nether/End, mas `FixedBiomeSource(lunar_surface)` (`ModWorldGen.java:554`, `:561`) → sem biomas vanilla nessas dimensões (bug, ver diagnóstico).

### 1.2 Dimension type `lunar_dimension_type`
`fixed_time 18000` (meia-noite eterna) · `has_skylight true` · `has_ceiling false` · `ultrawarm false` · `natural true` · `coordinate_scale 1.0` · `bed_works true` · `respawn_anchor_works false` · `min_y -64` · `height 384` · `logical_height 384` · `infiniburn #minecraft:infiniburn_overworld` · `effects lastonthemoon:lunar_sky` · `ambient_light 0.04` · `piglin_safe false` · `has_raids false` · `monster_spawn_light_level uniform 0–7` · `monster_spawn_block_light_limit 0`.

### 1.3 Terreno (`lunar_noise_settings`)
- Baseado no noise do Overworld, mas `final_density`/`initial_density` substituídos por: gradiente Y (−64→192, 1,6→−1,6) + 0,32·continentalness + 0,18·erosion + 0,50·max(0, ridge) + 0,06·surface (interpolado).
- Bloco padrão `lunar_basalt`, fluido padrão **ar** (sem água/lava), nível do mar −64, sem aquíferos, sem veios de minério, sem mobs na geração de chunk pelo noise (flags todas false).
- Regras de superfície: bedrock no fundo (gradiente até 5 blocos); no bioma corrompido: encosta íngreme → `corrupted_lunar_basalt`, noise de superfície alto → `crimson_biomass_block`, baixo → `infested_anorthosite`, senão `corrupted_regolith`; logo abaixo `corrupted_lunar_basalt`. Demais biomas: chão e sub-chão `lunar_regolith`.

### 1.4 Biomas (todos: sem precipitação, temperatura 0,5, céu preto, água 0x1E3A5F)
| Bioma | Clima (multi_noise) | Features extras | Névoa |
| :--- | :--- | :--- | :--- |
| `lunar_surface` | temp −0,22..0,22 e umidade −1..0,18 | — | 0x030306 |
| `lunar_ice_fields` | temp −1..−0,22 | estalagmites de gelo (superfície) | 0x050C17 |
| `lunar_corrupted_wastes` | temp 0,22..1 | bolsões de gelo corrompido, feature de corrupção | 0x170408 |
| `lunar_hidden_forest` | temp −0,22..0,22 e umidade 0,18..1 | árvores lunares (só em cavernas abaixo de Y≈46); solo de selenita e vents geotérmicos (desde a Fase 1) | 0x041414 |

Todos recebem: carvers `cave`, `cave_extra_underground`, `canyon`; minérios; bolsões de gelo; crateras.
O bioma "floresta escondida" existe **também na superfície** (o clima não usa profundidade), embora a ideia seja floresta subterrânea.

### 1.5 Features (por chunk)
| Feature | Configuração | Posicionamento |
| :--- | :--- | :--- |
| `ore_lunar_quartz` | tamanho 7 em basalto | 8×, Y −20..52 uniforme |
| `ore_lunar_carbon` | 8 em basalto | 9×, Y −32..30 |
| `ore_lunar_ilmenite` | 6 em basalto | 7×, Y −20..40 triangular |
| `ore_lunar_iron` | 8 em basalto | 9×, Y −48..52 |
| `ore_helium3` | 4 em basalto | 4×, Y −60..12 triangular |
| `pocket_lunar_ice` | 12 em regolito/basalto | 8×, Y 10..45 |
| `pocket_corrupted_ice` | 10 em `corrupted_lunar_regolith`/`corrupted_lunar_basalt` | 6×, Y 40..115 (só bioma corrompido) |
| `ice_stalagmite_surface` | estalagmite 5–9 de altura + base + estilhaço | raridade 1/3, 2×, heightmap |
| `lunar_tree` | tronco 4–7, copa luminosa, mancha de musgo; em cada posição do musgo (exceto o centro): 20% `oxygen_fern`, 10% `spore_lantern_mushroom`, 10% `thermal_berry_bush` (antes do `b4dc45c`: 25% samambaia e nada mais); sob o anel inferior das folhas, 30% de chance de `glowing_selenite_vines` de 1–3 blocos; em cada coluna de um quadrado 9×9 em volta do topo do tronco, 12% de chance de pendurar um `icicle` no primeiro teto com face de baixo sólida entre 4 e 14 blocos acima (precisa de 2 blocos de ar embaixo; 45% de chance de ter 2 blocos, se houver 3 de ar) — desde `eb0f5bc` | 16×, Y −32..48 (só floresta) |
| `lunar_crater` | raio 8–18, borda elevada, fundo com basalto/pedregulho e 4,5% de minério | raridade 1/4, heightmap, só se Y ≥ 50 |
| `ore_selenite_soil` (desde a Fase 1, B-02/D8) | 16 de `selenite_soil` em basalto/regolito | 6×, Y −32..46 uniforme (só floresta) |
| `ore_geothermal_vent` (desde a Fase 1, B-02/D8) | 3 de `geothermal_vent` em basalto | 3×, Y −48..40 uniforme (só floresta) |
| `crimson_corruption` | 22 plantas, 14 veias, 45% cluster, 28% pilar (3–6), 22% gêiser (a costela, 14%, saiu no `05ef2ae`) | 2×, heightmap (só bioma corrompido) |

### 1.6 Estrutura `lunar_outpost`
Ruína 9×7×9 (basalto polido, tijolos, chapas reforçadas, vidro, titânio, `scrap_block` — antes: `ancient_scrap_block`), entrada ao sul, teto parcial, mastro de titânio, baú com loot vanilla `chests/simple_dungeon`. Structure set: spread 10 / separation 4 / linear / salt 142857. Biomas: os 4 lunares. Terrain adjustment `beard_thin`.

### 1.7 Nave S.V. Brasílis (spawn)
- No primeiro carregamento do Overworld lunar (`LevelEvent.Load`): busca em anéis (passo 48, raio até 3.200) um ponto em `lunar_surface` com altura 56–78 e desnível ≤ 5 entre cantos (±20, ±10), longe ≥ 1.000 blocos de `lunar_corrupted_wastes` (amostragem a cada 128). Sem candidato longe da corrupção, usa o primeiro plano encontrado; sem nada, (0, 64, 0).
- Constrói a nave (ou coloca `config/lastonthemoon/crashed_vessel.nbt` se existir); spawn em `origem + (−2, 1, 10)` (rampa) com ângulo 180; grava em `LunarSpawnSavedData`. Se o NBT de config não existir, **exporta** a nave para lá (46×19×27 a partir de `origem − (23, 4, 13)`).
- Primeiro login de cada jogador: teleporta para o spawn salvo e define respawn ali.
- Baú inicial em `origem + (−4, 1, 2)` (`CrashedSurveyVesselBuilder.starterKit()`): capacete, peitoral, calças e botas EVA, `oxygen_tank_basic` cheio, `drone_battery` cheia, 12 bifes cozidos, 16 tochas e, desde a Fase 1, **1 picareta de pedra** (B-58, decisão D21). Quando a nave vem de um NBT exportado por uma versão anterior, o baú recebe a picareta se não tiver nenhuma.
- Piso da cratera: 28% das posições perto do centro viram 50% `scrap_block` / 50% deepslate polido (antes: 25% `scrap_block`, 25% `ancient_scrap_block`, 50% deepslate).
- A nave usa blocos vanilla (deepslate polido, quartzo, bloco de redstone, magma, cobre, sensores de luz, lâmpadas, alto-forno, ferro, grades, para-raios, **fogueira acesa**) e, se o FramedBlocks estiver instalado, `framedblocks:framed_slope/slab/stairs` com camuflagem.

## 2. Sobrevivência do jogador (servidor, `PlayerOxygenHandler`, a cada tick)

Criativo/espectador: ignoram O₂, hipotermia e corrupção (mas a interferência decai e os módulos alimentados funcionam).

### 2.1 Oxigênio
| Regra | Valor |
| :--- | :--- |
| Reserva pulmonar (attachment `player_oxygen`) | máx. e padrão **6.000** ticks (5 min); reseta ao morrer |
| Consumo base (na Lua, fora de sala) | **1/tick** |
| Esforço (correndo, braço balançando `swinging`, ou fora do chão) | **2/tick** |
| Interferência sônica ativa | **+1/tick** |
| Poeira eletrostática ≥ 400 | **+1** a cada 10 ticks |
| Módulo rebreather | **−1** a cada 5 ticks (≈ −20%) |
| Ordem de consumo | tanque no slot de O₂ do peitoral → pulmão. Tanques soltos no inventário **não** são usados (antes do `ed5624a` eram, depois do peitoral) |
| Tanques aceitos no slot de O₂ do peitoral | só `oxygen_tank_basic` (filtro do `EvaSuitMenu`, desde `ed5624a`). Um tanque de outro tier que já estivesse no slot continua sendo drenado |
| Se tanques cobriram todo o consumo do tick | pulmão **+2 a cada 2 ticks** |
| Pulmão = 0 | **2 de dano** (tipo `drown`) a cada 20 ticks |
| Samambaia de O₂ num raio 9×5×9 (checado a cada 10 ticks, fora de sala) | pulmão **+12** |
| Mariposa terminando polinização (60 ticks pairando) | pulmão **+40** para jogadores num raio de 5 |
| Dentro de sala pressurizada | pulmão **+10/tick**; tanque do peitoral **+10/tick**; poeira zera; hipotermia **−5/tick** |
| Checagem de sala | a cada **10 ticks** (`player.tickCount % 10`), resultado em `in_pressurized_area` |
| Fora da Lua | `in_pressurized_area=false`, nada de O₂ é consumido |

### 2.2 Hipotermia (attachment `hypothermia_ticks`, 0–200), fora de sala
- Aquecido = peitoral EVA com `drone_battery` com carga > 0 no slot de energia: **−2/tick** e consome **1 FE a cada 40 ticks**.
- Sem aquecimento: **+1/tick** até 200; com ≥ 160 → **1 de dano** (`freeze`) a cada 40 ticks.
- Pisar em `geothermal_vent`: **−10**.
- A HUD mostra geada nas bordas acima de 40.

### 2.3 Poeira eletrostática (attachment `electrostatic_dust`, 0–1000)
- **+2 a cada 20 ticks** se no chão, em movimento (velocidade horizontal² > 0,002) e o bloco abaixo for `lunar_regolith` ou `corrupted_lunar_regolith` (não inclui `corrupted_regolith`).
- Zera em sala pressurizada. ≥ 400 aumenta o consumo de O₂.

### 2.4 Corrupção (attachment `player_corruption`, 0–1000 = 0–100%)
A cada 10 ticks calcula `delta`:
- Exposição a blocos num cubo 7×5×7 (vale o maior): `spore_geyser` **18**; `crimson_biomass_block`, `corrupted_hive_pillar`, `crystalline_crimson_cluster`, `crimson_spore_pod`, `pulsing_spore_cap` **10**; `corrupted_regolith`, `corrupted_lunar_regolith`, `corrupted_lunar_basalt`, `infested_anorthosite`, `corrupted_lunar_ice`, `crimson_vein_mesh` **6**.
- `+8` se houver `LunarCrawlerEntity`, `ResonanceCystEntity` ou `CorruptedDrillDroneEntity` a ≤ 5 blocos (detecção por nome de classe).
- `+2` se carregar `crimson_shard` ou `crimson_biomass_block` (antes do `05ef2ae` também o item `crystalline_crimson_cluster`, que deixou de existir).
- Sem exposição: **−6**; em sala pressurizada: **−18**.
- **Limite tolerado** = 200 + capacete (EVA 150 / outra armadura 50) + peitoral (EVA 250 / 70) + calças (EVA 150 / 50) + botas (EVA 150 / 40) + rebreather no peitoral EVA 50; teto 1000 (máximo alcançável 950).
- Acima do limite: **1 de dano** (`magic`) a cada 80 ticks + filtro vermelho pulsante na tela.

### 2.5 Interferência sônica (attachment `sonic_interference`)
- Decai 1/tick. Cisto de Ressonância pulsa a cada **40 ticks**, raio **12**: aplica **60 ticks** a jogadores sem proteção (proteção = capacete **e** peitoral na tag `lastonthemoon:interference_shield_armor`, que **não existe** em nenhum arquivo).
- Efeitos: +1 de consumo de O₂, HUD embaralhada ("??:??", vermelho), cisto alerta crawlers num raio de 24.

### 2.6 Dano de contato com corrupção (`CorruptionHazardEvents`, todo `LivingEntity`)
A cada 20 ticks: **1,5 de dano** (`wither`) se o bloco na posição ou abaixo for `corrupted_regolith`, `corrupted_lunar_regolith`, `crimson_biomass_block`, `corrupted_lunar_basalt`, `corrupted_lunar_ice`, `spore_geyser`, `crystalline_crimson_cluster`, `crimson_crystalline_spikes` ou `crimson_spore_pod`. Imunes: crawler, cisto, drone, tartaruga, criativo/espectador, quem tiver qualquer peça na tag `interference_shield_armor`.
Espinhos (`crimson_crystalline_spikes`): +1 de dano tipo `cactus` ao encostar, exceto com botas EVA.

### 2.7 Gravidade (`LunarGravityHandler`)
Na Lua: modificador `lastonthemoon:lunar_gravity` em `GRAVITY` = **−0,65 ADD_MULTIPLIED_TOTAL** (gravidade ×0,35) e `lastonthemoon:lunar_safe_fall` em `SAFE_FALL_DISTANCE` = **+5**. Transientes, removidos ao sair. Só jogadores.

### 2.8 Módulos do traje (no peitoral EVA)
| Módulo | Efeito | Custo |
| :--- | :--- | :--- |
| `rebreather_module` | −20% O₂; +50 de tolerância à corrupção | — |
| `visor_lamp_module` | Visão Noturna (240 ticks, sem partículas) | 1 FE a cada 10 ticks |
| `seismic_ping_module` | a cada 100 ticks conta gelo, `scrap_block` (antes: `ancient_scrap_block`) e 4 minérios num cubo 17×9×17 e mostra mensagem + som | 10 FE por ping |
| `grav_damper_module` | dano de queda ×0,4 | 5 FE por queda |
| `grav_damper_module` | knockback ×0,5 | grátis |
| `scanner_module` | libera o HUD do Jade (que fica escondido sem ele) | — |

### 2.9 Regras do vácuo (`LunarPhysicsEvents`, só na Lua e fora de sala pressurizada)
- Cancela colocação de tochas, fogueiras, velas, fogo (`BaseFireBlock`, `#fire`, `#campfires`) com som e fumaça.
- Cancela isqueiro e carga de fogo (clique em bloco).
- Cancela balde de água (som + nuvem); água que aparecer (NeighborNotify) vira ar.
- Interrompe voo de elytra a cada tick; cancela foguete (clique com item).
- Cancela clique em cama e âncora de respawn.
- Spawns (`FinalizeSpawnEvent`, **todos os tipos de spawn**): mobs de outros namespaces nas categorias MONSTER, CREATURE, AMBIENT, WATER_CREATURE, UNDERGROUND_WATER_CREATURE são cancelados; mobs do próprio mod com spawn NATURAL/CHUNK_GENERATION têm 2/3 de chance de cancelamento.
- Mensagens na action bar em PT hardcoded.
- Quem decide é o servidor (só ele conhece as salas). No cliente, as previsões dessas regras usam o `in_pressurized_area` sincronizado do jogador que age (desde a Fase 1; antes o cliente lia o mapa de salas do servidor, o que só funcionava no singleplayer, B-05). Sem jogador, o cliente supõe sala e deixa o servidor decidir.

### 2.10 Acústica do vácuo (cliente)
Na Lua fora de sala: sons de categorias que não sejam MASTER/MUSIC/VOICE/PLAYERS tocam com volume ×0,18 e pitch ×0,72.

## 3. Máquinas e energia (FE)

Todas expõem `IEnergyStorage` e (as 8 máquinas + armário) `IItemHandler` em **todos os lados**, sem restrição de slot. Geradores empurram energia para vizinhos com capability por conta própria.

| Bloco | Buffer FE | Entrada / Saída máx. | Slots | Funcionamento |
| :--- | :--- | :--- | :--- | :--- |
| `oxygen_sealer` | 20.000 | 500 / 0 | 1 (sem uso) | O₂ interno inicial **2.000 mB**, máx. **10.000**. A cada 20 ticks (e no primeiro tick depois de colocado ou de o chunk carregar, desde a Fase 1): se FE ≥ 10 e O₂ > 0, flood-fill a partir das 6 faces por blocos sem colisão cheia (`isCollisionShapeFullBlock`), limite **1.500** blocos (acima = vazamento). Selado: **10 FE/tick** e **−10 mB/s**; sem FE ou O₂ desfaz. Estado visual `unsealed`/`pressurizing`/`sealed`. O consumo de O₂ independe do volume da sala. |
| `electrolyzer` | 30.000 | 600 / 0 | entrada, tanque, H₂ | **60 FE/tick × 100 ticks**: `lunar_ice` +1.000 mB, `lunar_ice_shard` +400, `distilled_water_cell` +1.200 (para se não couber em 10.000). Cada operação gera 1 `hydrogen_cell` (**perdida** se o slot estiver cheio). Recarrega tanque no slot 1 a 20 mB/tick. A cada 10 ticks tenta mandar 20 mB a uma sala (a máquina está na sala, ou seja, um dos 6 vizinhos faz parte do volume; ou há um selador selado a ≤ 8 blocos) e **desconta os 20 mB mesmo sem destino**. |
| `electrostatic_separator` | 40.000 | 800 / 0 | entrada, principal, raro | **90 FE/tick × 120 ticks** (tabela `ElectrostaticSeparatorBlockEntity.separations()`): `raw_ilmenite` → `titanium_iron_alloy_ingot` (+500 mB); `lunar_regolith` → `raw_lunar_quartz` + 15% `helium_3_cell` (+500 mB); desde a Fase 1 (B-02, D8): `lunar_dust` → `raw_silicon` + 25% `lunar_quartz_dust` (+125 mB, um quarto do regolito, que vira 4 poeiras) e `helium3_crystal` → `helium3_dust` (sem O₂). O subproduto raro se perde se o slot raro estiver cheio ou com outro item. O O₂ vai para a sala (mesma regra do eletrolisador). Saída principal cheia trava. |
| `alloy_smelter` | 20.000 | 400 / 0 | A, B, saída, subproduto | Por receita JSON (padrão 40 FE/tick, 160 ticks). Única receita: `lunar_quartz_crystal` + `refined_carbon_ingot` → `silicon_ingot` + `slag`. Ordem dos slots indiferente. Procura receita todo tick. `LIT` enquanto processa. |
| `hydroponic_planter` | 20.000 | 400 / 0 | semente, colheita | Só **dentro de uma sala selada** (um dos 6 vizinhos faz parte do volume; antes da Fase 1 nunca ligava, B-04) e FE ≥ 20: **20 FE/tick**, +5 mB/tick de O₂ para a sala, a cada **200 ticks**: sementes de trigo → 2 trigo, cenoura → 2, batata → 2, `lunar_moss` → 1 (sem consumir a semente). |
| `cosmic_collector` | 20.000 | 0 / 200 | — | **15 FE/tick** se `canSeeSky(acima)`; empurra até 100/face. |
| `hydrogen_generator` | 40.000 | 0 / 400 | combustível | `hydrogen_cell` = **200 ticks × 80 FE/tick** (16.000 FE); só queima se não estiver cheio; empurra 250/face. `LIT` queimando. |
| `crimson_rtg_generator` | 100.000 | 0 / 800 | combustível | `crimson_shard` = **300 ticks × 160 FE/tick** (48.000 FE); empurra 500/face. |
| `lunar_panel` | 32.000 | 0 / 256 | — | Sem céu: 0. Dia: max(24, 64·cos(ângulo do sol)); noite: 16. Na Lua o tempo é fixo em 18000 → **sempre 16 FE/tick**. Empurra para todos os lados exceto cima. |
| `geothermal_siphon` | 48.000 | 0 / 256 | — | **100 FE/tick** com `geothermal_vent` logo abaixo; empurra para todos os lados exceto baixo. |
| `emergency_locker` | — | — | 108 | Armazenamento; capability de item em todos os lados. |
| `fabrication_bench` | — | — | — | 12 blueprints (§6). Bloco com `FACING` horizontal (desde `d9652cc`; mundos antigos carregam com `north`), modelo com camada emissiva. |

Interação: Shift + clique direito com item insere nos slots (qualquer slot); Shift + clique de mão vazia retira do último slot ocupado e mostra status; clique normal abre a GUI. Painel e sifão: clique mostra energia/geração.
`POWERED` (luz e textura "ligada") = energia armazenada > 0, atualizado todo tick com `setBlock(...,3)` quando muda.

## 4. Entidades

| ID | Categoria / tamanho | Atributos | Comportamento | Loot |
| :--- | :--- | :--- | :--- | :--- |
| `lunar_crawler` (GeckoLib, escala 1,4) | MONSTER 1,9×1,35 | 32 HP, vel 0,28, dano 5, armadura 4, follow 24, queda segura 8, XP 10 | corpo a corpo, foge da tartaruga, sons de aranha | `crimson_shard` |
| `resonance_cyst` (GeckoLib) | MONSTER 2,0×3,2 | 55 HP, vel 0,12, dano 4, armadura 8, KB 0,85, XP 15 | pulso sônico (§2.5), alerta crawlers | `crimson_shard` |
| `corrupted_drill_drone` (GeckoLib) | MONSTER 1,26×1,38 | 18 HP, armadura 4, voo 0,65, vel 0,30, dano 4, XP 12 | voa, investida em linha reta, recua 35 ticks após atacar, alerta drones a 16; picareta ×1,75 de dano; bola de neve/poção +6; acerto: Lentidão 40 ticks e −240 de O₂ do primeiro tanque **do inventário** com carga | sucata, shard, `damaged_thruster`, `drone_battery` |
| `anorthosite_tortoise` (GeckoLib, escala 1,15) | CREATURE 1,8×1,25 | 45 HP, vel 0,10, armadura 12, KB 0,85, XP 8 | passiva; ao levar dano recolhe por 120 ticks (dano ×0,25); imune a cacto, wither, magic, congelamento, veneno; espanador/tesoura → 1–2 `raw_lunar_quartz` + 20% `lunar_quartz_crystal`, cristais voltam em 2.400 ticks; tira o alvo de crawlers/drones num raio de 9 | quartzo |
| `selene_moth` (modelo vanilla) | AMBIENT 0,7×0,6 | 8 HP, voo 0,55 | voa, pânico, reproduz e é atraída por `lunar_quartz_crystal`, poliniza (§2.1) e aplica "osso de farinha" em flora próxima | `luminescent_selenite_dust` |
| `selenite_weaver` (vanilla) | MONSTER 1,15×0,8 | 24 HP, vel 0,31, dano 4,5, armadura 2, XP 8 | salta, 35% de Lentidão ao acertar; spawn sobre musgo/solo de selenita/basalto | pó de selenita + quartzo |
| `spore_lure` (vanilla) | MONSTER 0,95×1,15 | 20 HP, imóvel, KB 1,0, XP 7 | torreta: projétil a cada 45 ticks até 14 blocos (4,5 de dano + Veneno 60 + Náusea 50); spawn só com luz ≤ 8 | pó de selenita |
| `spore_projectile` | MISC 0,35 | — | some após 80 ticks | — |

Spawns naturais: os 4 biomas têm crawler (peso 3), cisto (1), drone (3) como MONSTER e tartaruga (1) como CREATURE (probabilidade de criaturas 0,007). A floresta escondida ganha mariposa (18, 2–4), tecelã (12, 1–2) e isca (10, 1–2) por biome modifier. Lembrar: o próprio mod cancela 2/3 desses spawns naturais.

## 5. Itens com comportamento

| Item | Detalhe |
| :--- | :--- |
| `oxygen_tank_basic` / `_tier2` / `_tier3` / `_tier4` | 6.000 / 12.000 / 24.000 / 48.000 ticks de O₂ (component `oxygen_charge`); empilha 1; barra azul |
| `oxygen_tank_eternal` | infinito (mostra 48.000), brilho |
| `drone_battery` | 10.000 FE (`energy_charge`), **nasce cheia**, sem forma de recarregar |
| `basic_eva_*` | armadura `basic_eva`; o capacete ativa a HUD; o peitoral é a mochila de 4 slots |
| `helium3_crystal` / `helium3_dust` | brilho + tooltip, raridade RARE. O cristal tem 2 linhas de tooltip (`tooltip.lastonthemoon.helium3_crystal.desc` e `.usage`) e queima **32.000 ticks** como combustível de fornalha (`ModFuelEvents`, `FurnaceFuelBurnTimeEvent`) |
| `circuit_tier_1` … `circuit_tier_5` (`CircuitItem`) | tooltip "Tech Tier I…V" (literal, não traduzido) + `tooltip.lastonthemoon.circuit_tier_N`; raridade COMMON, COMMON, UNCOMMON, RARE, EPIC; tag `lastonthemoon:circuits` |
| módulos do traje | raridade UNCOMMON (scanner: RARE); tag `lastonthemoon:equipment_modules` |
| Plantas da floresta subterrânea (`b4dc45c`, `1821c7e`, `82d5cb9`) | `spore_lantern_mushroom` (luz 14): `BushBlock` decorativo com partículas `selenite_spore`, quebra na hora, dropa a si mesmo. `thermal_berry_bush` (luz 10; desde `a287531`): `AGE` 0–3 (gerado com 3), cresce por random tick (1/5, `canCropGrow`) e osso de farinha (+1); clique direito com idade ≥ 2 colhe `thermal_berry` (idade 3: 2–3, idade 2: 1–2) e volta para idade 1; quebrar sem tesoura/Toque Suave dá 1–3 bagas (+ Fortuna), com tesoura/Toque Suave dá o arbusto. Ambos aceitam musgo, solo de selenita, regolito, basalto, `#dirt`. `glowing_selenite_vines` (luz 11): trepadeira que cresce para baixo (como as vinhas chorosas), escalável (`#minecraft:climbable`), osso de farinha +1–2 |
| `icicle` (`eb0f5bc`) | Sincelo pendurado de 1–2 blocos (propriedade `tip`: ponta ou base; o de cima vira base quando há outro embaixo). Força 0,6, som de vidro, luz 4, quebra se empurrado por pistão. Sobrevive se a face de baixo do bloco de cima for sólida no centro, ou se o bloco de cima for outro sincelo (máximo 2 de altura). **Cai** (a coluna inteira, até 2 blocos) quando: perde o apoio (tick agendado em 2 ticks), é atingido por projétil, ou há um `LivingEntity` vivo (exceto jogador criativo/espectador) na caixa de 3,2 × 10 × 3,2 blocos logo abaixo da ponta — checagem a cada **8 ticks** pela block entity `icicle`, só na ponta, e vale para qualquer mob. Caindo: dano **4 por bloco de queda além do primeiro, máx. 20** (cálculo do `FallingBlockEntity` vanilla), tipo `falling_stalactite`; não vira item nem bloco ao cair (som de vidro + partículas de gelo). Quebrado: dropa 1 `lunar_ice_shard` com qualquer ferramenta (não está em `mineable/*`); desde `df5c7ac` não tem item (antes dropava a si mesmo e tinha item e lugar na aba criativa; ver B-59). Partícula de gota na ponta (cliente). |
| `thermal_berry` (`a287531`) | comida: nutrição 2, saturação 0,4, sempre comestível, Regeneração I por 160 ticks (100%); raridade UNCOMMON; textura animada. Primeira comida renovável da Lua |

## 6. Receitas e bancada

- **Fornalha/alto-forno:** ilmenita (crua ou minério) → `titanium_iron_alloy_ingot` (antes: também → `titanium_ingot`, conflito B-14, resolvido no `3d68366`); `helium3_dust` → `helium3_crystal` (200/100 ticks); quartzo → `lunar_quartz_crystal`; carbono → `refined_carbon_ingot`; gelo/fragmento → `distilled_water_cell` (só fornalha); minério de ferro lunar → `iron_ingot`; minério de He-3 → `helium3_crystal`; `scrap_block` → liga titânio-ferro; pedregulho lunar → basalto; tijolos → tijolos rachados.
- **Cortador de pedra:** basalto → polido, tijolos, pedregulho; polido → tijolos.
- **Início na Lua (desde a Fase 1, B-58, decisão D21):** 4 `lunar_log` → 1 bancada de trabalho vanilla (2×2, cabe no inventário); 1 `lunar_log` → 4 gravetos; `lunar_cobblestone` está nas tags `#minecraft:stone_crafting_materials` e `#minecraft:stone_tool_materials` (fornalha vanilla e ferramentas de pedra). Antes não havia como fazer bancada, fornalha nem picareta na Lua.
- **Bancada de trabalho:** blocos de armazenamento (`titanium_block` = 9 liga Ti-Fe ↔ 1, sucata 9↔1), regolito↔poeira (4), construção, máquinas, EVA, tanques T1→T4 e eterno (cada tier usa o anterior), módulos, filamento lunar, wafer. Desde a Fase 1 (B-02, D8): estufa também com `lunar_moss` no lugar da terra (`hydroponic_planter_from_lunar_moss`) e 8 `lunar_regolith` + 1 `crimson_shard` → 8 `corrupted_lunar_regolith`. Tudo que usava `titanium_ingot` usa agora `titanium_iron_alloy_ingot`. Circuitos: T1 = 2 sucata + 1 silício + 2 redstone + 1 ferro; T2 = T1 + 4 pepita de ouro + 2 wafer + 2 cristal de quartzo; T3 = T2 + 6 liga Ti-Fe + 2 lingote de ouro; T4 = T3 + 4 `lunar_quartz_dust` + 2 `helium3_crystal` + 2 liga Ti-Fe; T5 = T4 + 4 `helium3_dust` + 2 crimson shard + 2 lingote de carbono. A receita de `ancient_scrap_block` foi removida junto com o bloco. 22 receitas de forno/cortador (24 no `fbca41a`) estão salvas no namespace `minecraft:` por engano do datagen.
- **Fundidora:** 1 receita (§3).
- **Bancada de fabricação (`FabricationBlueprints`, hardcoded):**

| Blueprint | Resultado | Custo |
| :--- | :--- | :--- |
| hull_plating_white | 4× | 2 liga Ti-Fe + 2 lingote de carbono |
| hull_plating_dark | 4× | 2 liga Ti-Fe + 2 basalto lunar |
| reinforced_hull_cladding | 4× | 2 liga Ti-Fe + 2 sucata |
| hazard_stripe_block | 4× | 2 sucata + 1 ilmenita crua + 1 lingote de carbono |
| industrial_grating | 4× | 3 sucata + 1 liga Ti-Fe |
| bulkhead_ribbed_pillar | 4× | 2 revestimento reforçado + 2 sucata |
| lunar_light_panel | 4× | 2 cristal de quartzo + 1 lingote de silício + 1 sucata |
| lunar_glass | 4× | 2 cristal de quartzo + 2 lingote de silício |
| titanium_block | 1× | 8 liga Ti-Fe (antes: 4 lingote de titânio + 4 liga) |
| circuit_tier_1 | 1× | 1 silício + 2 sucata + 1 crimson shard |
| cosmic_wafer | 1× | 2 silício + 1 cristal de quartzo + 1 sucata |
| drone_battery | 1× | 1 `circuit_tier_1` + 2 lingote de carbono + 1 crimson shard |

Criativo fabrica sem custo. Remove itens do inventário por tipo de item (ignora componentes).

## 7. Cliente (valores relevantes)
- Teclas: `C` abrir mochila EVA, `]`/`[` escala da HUD (±0,05, limite 0,55–1,20), `K` alterna idioma da HUD (AUTO → PT_BR → EN_US). Categoria `key.categories.lastonthemoon`.
- Menu de pausa vanilla substituído por `LastPauseScreen` (desde `d45fdaf`, botões com texto PT fixo) sempre que o menu de pausa completo abriria.
- HUD só em 1ª pessoa com `basic_eva_helmet`; esconde vida e fome vanilla. O O₂ mostrado = pulmão + tanque do peitoral (antes somava também os tanques do inventário). Sem capacete na Lua e fora de sala: alerta piscante quando pulmão ≤ 1.200.
- Céu: 1.600 estrelas (semente 10842), sol tamanho 4, Terra tamanho 14,5 em rotação fixa (Y 18°, X −82°).
- CTM: 47 variantes por face para `hull_plating_white`, `hull_plating_dark`, `reinforced_hull_cladding` (texturas `block/<nome>/ctm_0..46`).

## 8. Inventário completo de IDs (contrato com mundos salvos)

- **Removidos no upstream, com alias desde a Fase 1 (B-51):** bloco+item `ancient_scrap_block` (`f557971`) → `scrap_block`; item `titanium_ingot` (`3d68366`) → `titanium_iron_alloy_ingot`; item `circuit_board_t1` (`dc36684`) → `circuit_tier_1`. Aliases em `ModBlocks`/`ModItems` (`DeferredRegister#addAlias`), testados por `RemovedIdAliasTest`. Entre o `d45fdaf` e a Fase 1, mundos do `fbca41a` perdiam esses itens e blocos.
- **Removido no upstream, com alias desde a Fase 1 (B-59):** item `icicle` (`df5c7ac`; existia desde o `eb0f5bc`) → `lunar_ice_shard`, o mesmo que o bloco dropa agora. O bloco continua registrado.
- **Removidos no upstream, com alias desde a Fase 1 (B-61):** bloco+item `corrupted_fossilized_rib` (`05ef2ae`) → `minecraft:bone_block` (mesmo eixo de pilar; as costelas já geradas viram arcos de osso); item `crystalline_crimson_cluster` (`05ef2ae`) → `crimson_shard`. O bloco do cluster continua e dropa 2–4 `crimson_shard` (+ Fortuna), sem Toque Suave.
- **Blocos (60; todos com BlockItem, exceto `glowing_selenite_vines_plant`, `icicle` e `crystalline_crimson_cluster`):** lunar_regolith, lunar_basalt, lunar_ice, corrupted_lunar_regolith, corrupted_lunar_basalt, corrupted_lunar_ice, lunar_quartz_ore, lunar_carbon_ore, lunar_ilmenite_ore, lunar_iron_ore, helium3_ore, lunar_cobblestone, polished_lunar_basalt, lunar_basalt_bricks, cracked_lunar_basalt_bricks, titanium_block, hull_plating_white, hull_plating_dark, reinforced_hull_cladding, hazard_stripe_block, industrial_grating, bulkhead_ribbed_pillar, lunar_light_panel, fabrication_bench, lunar_panel, geothermal_siphon, spaceship_airlock_door, emergency_locker, scrap_block, lunar_glass, lunar_log, lunar_leaves, lunar_moss, oxygen_fern, selenite_soil, geothermal_vent, oxygen_sealer, alloy_smelter, electrolyzer, electrostatic_separator, hydroponic_planter, cosmic_collector, hydrogen_generator, crimson_rtg_generator, corrupted_regolith, crimson_biomass_block, infested_anorthosite, spore_tendril, crimson_spore_pod, pulsing_spore_cap, crimson_vein_mesh, crimson_crystalline_spikes, crystalline_crimson_cluster, corrupted_hive_pillar, spore_geyser, spore_lantern_mushroom, glowing_selenite_vines, glowing_selenite_vines_plant, thermal_berry_bush, icicle.
- **Itens (51, além dos 57 itens de bloco):** oxygen_tank_basic, oxygen_tank_tier2, oxygen_tank_tier3, oxygen_tank_tier4, oxygen_tank_eternal, lunar_filament, luminescent_selenite_dust, raw_lunar_quartz, lunar_quartz_crystal, lunar_quartz_dust, raw_lunar_carbon, refined_carbon_ingot, titanium_iron_alloy_ingot, silicon_ingot, slag, lunar_ice_shard, distilled_water_cell, cosmic_wafer, circuit_tier_1, circuit_tier_2, circuit_tier_3, circuit_tier_4, circuit_tier_5, hydrogen_cell, helium_3_cell, thermal_berry, raw_silicon, lunar_dust, raw_ilmenite, helium3_crystal, helium3_dust, scrap_metal, crimson_shard, damaged_thruster, drone_battery, basic_eva_helmet, basic_eva_chestplate, basic_eva_leggings, basic_eva_boots, rebreather_module, visor_lamp_module, grav_damper_module, seismic_ping_module, scanner_module, lunar_crawler_spawn_egg, resonance_cyst_spawn_egg, corrupted_drill_drone_spawn_egg, anorthosite_tortoise_spawn_egg, selene_moth_spawn_egg, selenite_weaver_spawn_egg, spore_lure_spawn_egg.
  - Atenção a nomes parecidos e diferentes: `helium3_crystal`/`helium3_dust`/`helium3_ore` vs. `helium_3_cell`; `corrupted_regolith` (superfície, se espalha) vs. `corrupted_lunar_regolith` (não gera no mundo).
- **Entidades (8):** lunar_crawler, resonance_cyst, corrupted_drill_drone, anorthosite_tortoise, selene_moth, selenite_weaver, spore_lure, spore_projectile.
- **Block entities (13):** oxygen_sealer, alloy_smelter, electrolyzer, electrostatic_separator, hydroponic_planter, cosmic_collector, hydrogen_generator, crimson_rtg_generator, lunar_panel, geothermal_siphon, spaceship_airlock_door, emergency_locker, icicle.
- **Menus (4):** eva_suit_menu, machine_menu, fabrication_bench_menu, emergency_locker_menu.
- **Receitas:** recipe type e serializer `alloy_smelting`.
- **Attachments (6):** sonic_interference, player_oxygen, in_pressurized_area, electrostatic_dust, hypothermia_ticks, player_corruption.
- **Data components (2):** oxygen_charge, energy_charge (+ uso de `minecraft:container` no peitoral).
- **Partículas (3):** spore_smoke, corrupted_geyser_steam, selenite_spore.
- **Features (4):** ice_stalagmite, lunar_tree, lunar_crater, crimson_corruption.
- **Estrutura:** structure type `lunar_outpost`, piece `lunar_outpost_piece`; estrutura e structure set `lunar_outpost`.
- **Worldgen:** biomas lunar_surface, lunar_ice_fields, lunar_corrupted_wastes, lunar_hidden_forest; dimension type lunar_dimension_type; noise lunar_noise_settings; preset lunar_world; efeitos de dimensão lunar_sky; configured/placed features ore_lunar_quartz, ore_lunar_carbon, ore_lunar_ilmenite, ore_lunar_iron, ore_helium3, pocket_lunar_ice, pocket_corrupted_ice, ice_stalagmite (placed: ice_stalagmite_surface), lunar_tree, lunar_crater, crimson_corruption, ore_selenite_soil, ore_geothermal_vent (as duas últimas desde a Fase 1).
- **Outros:** armor material `basic_eva`; creative tab `lastonthemoon_tab`; payloads `open_suit_menu`, `craft_blueprint` (versão "1"); modificadores de atributo `lunar_gravity`, `lunar_safe_fall`; camada de HUD `eva_visor_hud`; tags de item `lastonthemoon:equipment_modules` (datagen), `#minecraft:stone_crafting_materials` e `#minecraft:stone_tool_materials` (com `lunar_cobblestone`, datagen) e `lastonthemoon:circuits` (escrita à mão); tag (referenciada, inexistente) `lastonthemoon:interference_shield_armor`; comandos `/lastonthemoon load_vessel|export_vessel`; config cliente `eva_hud.hudScale`, `eva_hud.hudLanguage`.

## 9. Formato de salvamento (NBT)
| Dono | Chaves |
| :--- | :--- |
| Todas as máquinas (`AbstractMachineBlockEntity`) | `Energy` (int), `Inventory` (ItemStackHandler) |
| Selador | `OxygenMb`, `Sealed`, `SealedVolume` |
| Eletrolisador | `Progress`, `OxygenMb` |
| Separador | `Progress` |
| Fundidora | `Progress`, `MaxProgress` |
| Hidropônico | `Progress`, `Active` |
| Gerador H₂ / RTG | `BurnTicks` |
| Painel / Sifão | `Energy` |
| Armário | `Inventory` (108 slots) |
| Sincelo (block entity `icicle`) | nenhuma (o contador de 8 ticks não é salvo; ponta/base ficam no blockstate `tip`) |
| Tartaruga | `HasCrystals`, `CrystalRegrow`, `RetractedTicks` |
| SavedData `lastonthemoon_spawn_ship` | `ShipSpawned`, `SpawnX`, `SpawnY`, `SpawnZ` |
| Jogador (`getPersistentData`) | `lastonthemoon_spawned_at_ship` |
| Jogador (attachments) | os 6 attachments acima |
| Itens | `lastonthemoon:oxygen_charge`, `lastonthemoon:energy_charge`, `minecraft:container` (peitoral) |
| Config | `config/lastonthemoon/crashed_vessel.nbt` (template exportado da nave) |
