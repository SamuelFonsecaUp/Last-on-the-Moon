# Modelos Editáveis no Blockbench (`blockbench/`)

Esta pasta organiza os arquivos editáveis (`.bbmodel`, texturas e exports) separados por item/bloco para facilitar edições no **Blockbench** sem mexer diretamente na estrutura interna do Minecraft até a hora de exportar.

## Estrutura das pastas
- `blockbench/alloy_smelter/` — Forno de Arco / Ligas (`alloy_smelter.bbmodel`, `alloy_smelter_off.bbmodel`, `.geo.json`, `.animation.json`, texturas e glowmasks)
- `blockbench/basic_eva_suit/` — Traje Espacial EVA Tier 1 MK-IV (`basic_eva_layer_1.bbmodel`, `.geo.json`, `.png`, `_glowmask.png`)
- `blockbench/cosmic_collector/` — Coletor Cósmico (`cosmic_collector.bbmodel`, `cosmic_collector_off.bbmodel`, `.geo.json`, `.animation.json`, texturas e glowmasks)
- `blockbench/crimson_rtg_generator/` — Reator RTG de Cristal Carmesim (`crimson_rtg.bbmodel`, `crimson_rtg_off.bbmodel`, `.geo.json`, `.animation.json`, texturas e glowmasks)
- `blockbench/electrolyzer/` — Eletrolisador (`electrolyzer.bbmodel`, `.geo.json`, `.animation.json`, texturas e glowmasks)
- `blockbench/electrostatic_separator/` — Separador Eletrostático (`electrostatic_separator.bbmodel`, `electrostatic_separator_off.bbmodel`, `.geo.json`, `.animation.json`, texturas e glowmasks)
- `blockbench/emergency_locker/` — Armário de Emergência (`emergency_cabinet.bbmodel`, `.geo.json`, `.animation.json`, texturas e glowmask)
- `blockbench/extraction_claw/` — Garra Extratora Tiers 1 a 6 (`extraction_claw_tier1..6.bbmodel`, `.json`, `.png` e `_glowmask.png`)
- `blockbench/fabrication_bench/` — Estação de Fabricação 3x2x1 (`fabrication_bench.bbmodel`, `.geo.json`, `.animation.json`, texturas)
- `blockbench/hydrogen_generator/` — Gerador a Hidrogênio (`hydrogen_generator.bbmodel`, `hydrogen_generator_off.bbmodel`, `.geo.json`, `.animation.json`, texturas e glowmasks)
- `blockbench/lunar_light_panel/` — Painel de Luz LED Lunar (`industrial_lamp.bbmodel`, `industrial_lamp_off.bbmodel`, `.json`, `.geo.json`, `.png` e `_glowmask.png`)
- `blockbench/oxygen_sealer/` — Selador de Oxigênio (`oxygen_sealer.bbmodel`, `oxygen_sealer_pressurizing.bbmodel`, `oxygen_sealer_unsealed.bbmodel`, `.geo.json`, `.animation.json`, texturas e glowmasks)
- `blockbench/plasma_pistol/` — Pistola de Plasma (`plasma_pistol.bbmodel`, `.json`, `.png`)
- `blockbench/plasma_rifle/` — Rifle de Plasma (`plasma_rifle.bbmodel`, `.json`, `.png`)
- `blockbench/spaceship_airlock_door/` — Porta Automática da Nave (`spaceship_airlock_door.bbmodel`, `.geo.json`, `.animation.json`, `.png`, `_glowmask.png`)
- `blockbench/upgrade_bench/` — Bancada de Melhoria (`upgrade_bench.bbmodel`, `upgrade_bench_off.bbmodel`, `.geo.json`, `.animation.json`, texturas e glowmasks)

## Como abrir e editar no Blockbench
1. Abra o **Blockbench** e vá em **File -> Open Model** (ou arraste o arquivo para a janela).
2. Se a pasta tiver **`.bbmodel`** (ex.: `plasma_rifle.bbmodel`, `fabrication_bench.bbmodel`), abra o **`.bbmodel`** — ele já vem com os grupos, pivôs, texturas e animações completos.
3. Para itens/blocos sem `.bbmodel` (ex.: `extraction_claw_tier1.json`), abra o `.json` normalmente e carregue a textura `.png` da mesma pasta se o Blockbench pedir.
4. Para modelos **GeckoLib** (`alloy_smelter`, `fabrication_bench`, `hydrogen_generator`, `upgrade_bench`, `emergency_locker`, `spaceship_airlock_door`, `electrolyzer`, `electrostatic_separator`, `oxygen_sealer`, `cosmic_collector`, `crimson_rtg_generator`), certifique-se de ter o plugin **GeckoLib Animation Utils** instalado no Blockbench (**File -> Plugins**).

## Onde exportar para o mod
O Minecraft/NeoForge lê apenas os arquivos exportados em `src/main/resources/assets/lastonthemoon/`:
- **Modelos de item 3D (`.json`):** `src/main/resources/assets/lastonthemoon/models/item/`
- **Geometria GeckoLib (`.geo.json`):** `src/main/resources/assets/lastonthemoon/geo/` (ou `geo/block/`)
- **Animações GeckoLib (`.animation.json`):** `src/main/resources/assets/lastonthemoon/animations/` (ou `animations/block/`)
- **Texturas (`.png`):** `src/main/resources/assets/lastonthemoon/textures/item/` ou `textures/block/`
