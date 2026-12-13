"""Análise de alcançabilidade de itens em sobrevivência (Last on the Moon).

Uso (na raiz do repositório):  python docs/conhecimento/scripts/reachability.py

Calcula quais itens/blocos do mod podem ser obtidos num mundo com o preset lunar, partindo de:
  - blocos gerados naturalmente (worldgen, nave, outpost) e suas loot tables;
  - loot de mobs que spawnam naturalmente e o "escovar" da tartaruga;
  - baú inicial da nave e blocos/loot vanilla disponíveis na Lua;
  - saídas hardcoded das máquinas e dos blueprints da bancada de fabricação;
  - fechamento por receitas (crafting, fornalha, alto-forno, cortador, alloy_smelting).

Premissas (revisar quando o design mudar): não há terra, água, lava, mobs vanilla nem Nether
acessível na Lua. As listas NATURAL_BLOCKS, MACHINES e BLUEPRINTS refletem o commit a287531 e
PRECISAM ser atualizadas quando o código mudar (ou o script deve ser substituído por um teste
automatizado que leia os registros reais).
"""
import glob
import json
import os
import re
import sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "..", ".."))
GEN = os.path.join(ROOT, "src", "generated", "resources")
MAIN = os.path.join(ROOT, "src", "main", "resources")
JAVA = os.path.join(ROOT, "src", "main", "java", "com", "samtche", "lastonthemoon")
M = "lastonthemoon:"

NATURAL_BLOCKS = (
    "lunar_regolith lunar_basalt lunar_ice corrupted_lunar_basalt corrupted_lunar_ice lunar_quartz_ore "
    "lunar_carbon_ore lunar_ilmenite_ore lunar_iron_ore helium3_ore lunar_cobblestone corrupted_regolith "
    "crimson_biomass_block infested_anorthosite spore_tendril crimson_spore_pod pulsing_spore_cap "
    "crimson_vein_mesh crimson_crystalline_spikes crystalline_crimson_cluster corrupted_hive_pillar spore_geyser "
    "corrupted_fossilized_rib lunar_log lunar_leaves lunar_moss oxygen_fern polished_lunar_basalt "
    "lunar_basalt_bricks cracked_lunar_basalt_bricks reinforced_hull_cladding titanium_block "
    "lunar_glass hull_plating_white hull_plating_dark hazard_stripe_block industrial_grating "
    "bulkhead_ribbed_pillar lunar_light_panel fabrication_bench scrap_block "
    "spore_lantern_mushroom glowing_selenite_vines thermal_berry_bush"
).split()
NATURAL_MOBS = ["lunar_crawler", "resonance_cyst", "corrupted_drill_drone", "anorthosite_tortoise",
                "selene_moth", "selenite_weaver", "spore_lure"]
STARTER = [M + x for x in ("basic_eva_helmet basic_eva_chestplate basic_eva_leggings basic_eva_boots "
                           "oxygen_tank_basic drone_battery raw_lunar_quartz lunar_quartz_crystal").split()]
VANILLA = ("cooked_beef torch polished_deepslate quartz_stairs quartz_slab redstone_block magma_block copper_block "
           "daylight_detector redstone_lamp blast_furnace iron_block iron_bars polished_deepslate_slab campfire "
           "lightning_rod chest iron_ingot gold_ingot bread wheat bucket redstone coal string gunpowder bone "
           "rotten_flesh raw_iron copper_ingot quartz glass gold_nugget").split()  # gold_nugget: receita vanilla a partir de gold_ingot
MACHINES = [  # (entradas, saídas) hardcoded em Java
    (["lunar_ice"], ["hydrogen_cell"]), (["lunar_ice_shard"], ["hydrogen_cell"]),
    (["distilled_water_cell"], ["hydrogen_cell"]), (["raw_ilmenite"], ["titanium_iron_alloy_ingot"]),
    (["lunar_regolith"], ["raw_lunar_quartz", "helium_3_cell"]),
]
BLUEPRINTS = [
    (["titanium_iron_alloy_ingot", "refined_carbon_ingot"], ["hull_plating_white"]),
    (["titanium_iron_alloy_ingot", "lunar_basalt"], ["hull_plating_dark"]),
    (["titanium_iron_alloy_ingot", "scrap_metal"], ["reinforced_hull_cladding"]),
    (["scrap_metal", "raw_ilmenite", "refined_carbon_ingot"], ["hazard_stripe_block"]),
    (["scrap_metal", "titanium_iron_alloy_ingot"], ["industrial_grating"]),
    (["reinforced_hull_cladding", "scrap_metal"], ["bulkhead_ribbed_pillar"]),
    (["lunar_quartz_crystal", "silicon_ingot", "scrap_metal"], ["lunar_light_panel"]),
    (["lunar_quartz_crystal", "silicon_ingot"], ["lunar_glass"]),
    (["titanium_iron_alloy_ingot"], ["titanium_block"]),
    (["silicon_ingot", "scrap_metal", "crimson_shard"], ["circuit_tier_1"]),
    (["silicon_ingot", "lunar_quartz_crystal", "scrap_metal"], ["cosmic_wafer"]),
    (["circuit_tier_1", "refined_carbon_ingot", "crimson_shard"], ["drone_battery"]),
]


def ingredient_ids(x):
    out = []
    if isinstance(x, dict):
        if "item" in x:
            out.append(x["item"])
        if "tag" in x:
            out.append("#" + x["tag"])
    elif isinstance(x, list):
        for e in x:
            out += ingredient_ids(e)
    return out


def load_recipes():
    recipes = []
    for f in glob.glob(os.path.join(GEN, "data", "*", "recipe", "*.json")) + \
             glob.glob(os.path.join(MAIN, "data", "*", "recipe", "*.json")):
        r = json.load(open(f, encoding="utf-8"))
        t = r["type"]
        ins = []
        if t.endswith("crafting_shaped"):
            ins = [ingredient_ids(v) for v in r["key"].values()]
        elif t.endswith("crafting_shapeless"):
            ins = [ingredient_ids(v) for v in r["ingredients"]]
        elif t == M + "alloy_smelting":
            ins = [ingredient_ids(r["input_a"]), ingredient_ids(r["input_b"])]
        elif "ingredient" in r:
            ins = [ingredient_ids(r["ingredient"])]
        res = r["result"]["id"] if isinstance(r["result"], dict) else r["result"]
        outs = [res] + ([r["byproduct"]["id"]] if "byproduct" in r else [])
        recipes.append((os.path.basename(f), ins, outs))
    return recipes


def loot_items(path):
    return set(re.findall(r'"name":\s*"([a-z0-9_:]+)"', open(path, encoding="utf-8").read()))


def main():
    block_loot = {os.path.basename(f)[:-5]: loot_items(f)
                  for f in glob.glob(os.path.join(GEN, "data", "lastonthemoon", "loot_table", "blocks", "*.json"))}
    ent_loot = {}
    for f in glob.glob(os.path.join(GEN, "data", "lastonthemoon", "loot_table", "entities", "*.json")) + \
             glob.glob(os.path.join(MAIN, "data", "lastonthemoon", "loot_table", "entities", "*.json")):
        ent_loot.setdefault(os.path.basename(f)[:-5], set()).update(loot_items(f))

    have = set(STARTER) | {"minecraft:" + v for v in VANILLA}
    for b in NATURAL_BLOCKS:
        have.add(M + b)
        have |= block_loot.get(b, set())
    for e in NATURAL_MOBS:
        have |= ent_loot.get(e, set())

    recipes = load_recipes()
    rules = [([[M + i] for i in ins], [M + o for o in outs]) for ins, outs in MACHINES + BLUEPRINTS]
    rules += [(ins, outs) for _, ins, outs in recipes]

    def ok(alts):
        return any(a.startswith("#") or a in have for a in alts)

    changed = True
    while changed:
        changed = False
        for ins, outs in rules:
            if all(ok(a) for a in ins):
                for o in outs:
                    if o not in have:
                        have.add(o)
                        changed = True

    src = open(os.path.join(JAVA, "registry", "ModItems.java"), encoding="utf-8").read() + \
        open(os.path.join(JAVA, "registry", "ModBlocks.java"), encoding="utf-8").read()
    # Só o que existe como item: registerBlock (bloco + item) e ITEMS.register*. Blocos registrados
    # direto em BLOCKS (ex.: glowing_selenite_vines_plant) não têm item e ficam de fora.
    all_ids = [M + i for i in re.findall(r'(?:registerBlock|ITEMS\.register(?:SimpleItem)?)\(\s*"([a-z0-9_]+)"', src)]
    unreachable = [i for i in all_ids if i not in have and not i.endswith("spawn_egg")]

    print(f"Itens inalcançáveis em sobrevivência (sem contar spawn eggs): {len(unreachable)}")
    for u in unreachable:
        producing = [n for n, ins, outs in recipes if u in outs]
        missing = sorted({"|".join(a) for n, ins, outs in recipes if u in outs for a in ins if not ok(a)})
        print(f" - {u.split(':')[1]:28s} receitas: {producing or 'nenhuma'}  falta: {missing or '-'}")
    return 1 if unreachable else 0


if __name__ == "__main__":
    sys.exit(main())
