window.WIKI_DATA = [
  // ==================== TRAJE EVA & TANQUES ====================
  {
    id: "lastonthemoon:basic_eva_helmet",
    name: "Capacete EVA Tier 1",
    cat: "eva",
    badge: "Traje EVA Tier 1",
    img: "assets/img/items/basic_eva_helmet.png",
    desc: "Ativa o Visor Tático EVA em primeira pessoa: exibe barras segmentadas de O2, energia, gravidade (0.16G), bússola de sinal e termômetro de corrupção.",
    specs: { "Slot": "Capacete", "HUD": "Visor EVA Ativo", "Proteção": "Nível Ferro Leve" }
  },
  {
    id: "lastonthemoon:basic_eva_chestplate",
    name: "Peitoral Modular EVA Tier 1",
    cat: "eva",
    badge: "Mochila Modular",
    img: "assets/img/items/basic_eva_chestplate.png",
    desc: "Funciona como mochila de suporte de vida. Pressione [C] equipado ou Shift + Clique Direito para abrir os slots de Oxigênio, Bateria e 2 Módulos.",
    specs: { "Slot O2": "1 Cilindro", "Slot Energia": "1 Bateria", "Módulos": "2 Encaixes" }
  },
  {
    id: "lastonthemoon:basic_eva_leggings",
    name: "Calças EVA Tier 1",
    cat: "eva",
    badge: "Traje EVA Tier 1",
    img: "assets/img/items/basic_eva_leggings.png",
    desc: "Calças pressurizadas com vedação contra poeira lunar eletrostática e proteção térmica básica.",
    specs: { "Slot": "Pernas", "Vedação": "Vácuo Lunar" }
  },
  {
    id: "lastonthemoon:basic_eva_boots",
    name: "Botas EVA Tier 1",
    cat: "eva",
    badge: "Traje EVA Tier 1",
    img: "assets/img/items/basic_eva_boots.png",
    desc: "Botas lunares isoladas para caminhar sobre o regolito em baixa gravidade.",
    specs: { "Slot": "Pés", "Estabilidade": "Regolito Lunar" }
  },
  {
    id: "lastonthemoon:oxygen_tank_basic",
    name: "Tanque de Oxigênio Básico (Tier 1)",
    cat: "eva",
    badge: "Oxigênio Tier 1",
    img: "assets/img/items/oxygen_tank_basic.png",
    desc: "Cilindro inicial de O2 para inserir no Peitoral EVA. Recarregável no Eletrolisador ou Separador Eletrostático.",
    specs: { "Capacidade": "6.000 O2", "Tier": "1" }
  },
  {
    id: "lastonthemoon:oxygen_tank_tier2",
    name: "Tanque de Oxigênio Reforçado (Tier 2)",
    cat: "eva",
    badge: "Oxigênio Tier 2",
    img: "assets/img/items/oxygen_tank_tier2.png",
    desc: "Cilindro com o dobro da autonomia do tanque básico para expedições em crateras.",
    specs: { "Capacidade": "12.000 O2", "Tier": "2" }
  },
  {
    id: "lastonthemoon:oxygen_tank_tier3",
    name: "Tanque de Oxigênio Pressurizado (Tier 3)",
    cat: "eva",
    badge: "Oxigênio Tier 3",
    img: "assets/img/items/oxygen_tank_tier3.png",
    desc: "Tanque de alta pressão para longas incursões em cavernas subterrâneas.",
    specs: { "Capacidade": "24.000 O2", "Tier": "3" }
  },
  {
    id: "lastonthemoon:oxygen_tank_tier4",
    name: "Tanque de Oxigênio Criogênico (Tier 4)",
    cat: "eva",
    badge: "Oxigênio Tier 4",
    img: "assets/img/items/oxygen_tank_tier4.png",
    desc: "Armazenamento criogênico de altíssima densidade para exploração profunda.",
    specs: { "Capacidade": "48.000 O2", "Tier": "4" }
  },
  {
    id: "lastonthemoon:oxygen_tank_eternal",
    name: "Tanque de Oxigênio Eterno (Tier 5)",
    cat: "eva",
    badge: "Oxigênio Infinito",
    img: "assets/img/items/oxygen_tank_eternal.png",
    desc: "Tanque supremo equipado com filtro de Filamento Lunar que regenera O2 continuamente, garantindo respiração eterna.",
    specs: { "Capacidade": "∞ (Eterno)", "Tier": "5", "Filtro": "lunar_filament" }
  },
  {
    id: "lastonthemoon:drone_battery",
    name: "Célula de Bateria de Sonda",
    cat: "eva",
    badge: "Energia Portátil",
    img: "assets/img/items/drone_battery.png",
    desc: "Bateria recarregável dropada por Sondas de Mineração Corrompidas (15%) ou craftada. Alimenta módulos do Traje EVA.",
    specs: { "Capacidade": "10.000 FE", "Uso": "Slot de Bateria EVA" }
  },
  {
    id: "lastonthemoon:rebreather_module",
    name: "Módulo de Reciclagem Respiratória",
    cat: "eva",
    badge: "Módulo EVA",
    img: "assets/img/items/rebreather_module.png",
    desc: "Recircula parte do gás exalado no capacete, reduzindo em 20% o consumo base de oxigênio.",
    specs: { "Bônus": "-20% Consumo O2", "Slot": "Módulo EVA" }
  },
  {
    id: "lastonthemoon:visor_lamp_module",
    name: "Módulo Lanterna de Visor Tático",
    cat: "eva",
    badge: "Módulo EVA",
    img: "assets/img/items/visor_lamp_module.png",
    desc: "Ativa Visão Noturna integrada ao visor EVA enquanto houver carga na bateria do traje.",
    specs: { "Efeito": "Visão Noturna", "Custo": "Consome Bateria" }
  },
  {
    id: "lastonthemoon:grav_damper_module",
    name: "Módulo Estabilizador de Impacto",
    cat: "eva",
    badge: "Módulo EVA",
    img: "assets/img/items/grav_damper_module.png",
    desc: "Amortece quedas em crateras profundas e reduz recuo de ataques.",
    specs: { "Queda": "-60% Dano", "Recuo": "-50%" }
  },
  {
    id: "lastonthemoon:seismic_ping_module",
    name: "Módulo Sensor Sísmico",
    cat: "eva",
    badge: "Módulo EVA",
    img: "assets/img/items/seismic_ping_module.png",
    desc: "Emite pulso sísmico para localizar depósitos de gelo lunar e minérios próximos.",
    specs: { "Função": "Radar de Depósitos", "Slot": "Módulo EVA" }
  },
  {
    id: "lastonthemoon:scanner_module",
    name: "Módulo Scanner Tático",
    cat: "eva",
    badge: "Módulo EVA",
    img: "assets/img/items/scanner_module.png",
    desc: "Habilita a leitura tática de blocos (integração Jade) diretamente abaixo do radar na HUD EVA.",
    specs: { "Integração": "Jade HUD", "Slot": "Módulo EVA" }
  },

  // ==================== MÁQUINAS & ENERGIA ====================
  {
    id: "lastonthemoon:oxygen_sealer",
    name: "Selador de Oxigênio",
    cat: "maquinas",
    badge: "Pressurização",
    img: "assets/img/blocks/oxygen_sealer_front.png",
    desc: "Calcula o volume fechado via Flood-Fill 3D e pressuriza bases lunares, tornando o ambiente respirável e seguro para fogo, água e camas.",
    specs: { "Estados": "unsealed / pressurizing / sealed", "Função": "Pressurização de Base" }
  },
  {
    id: "lastonthemoon:alloy_smelter",
    name: "Forno de Arco (Fundidor de Ligas)",
    cat: "maquinas",
    badge: "Metalurgia",
    img: "assets/img/blocks/alloy_smelter_front_on.png",
    desc: "Funde dois materiais em ligas avançadas usando energia elétrica (FE). Essencial para produzir Lingote de Silício a partir de Quartzo + Carbono.",
    specs: { "Consumo": "40 FE/t", "Slots": "2 Entradas + Saída + Subproduto", "Luz (LIT)": "12" }
  },
  {
    id: "lastonthemoon:electrolyzer",
    name: "Eletrolisador Lunar",
    cat: "maquinas",
    badge: "Produção O2",
    img: "assets/img/blocks/electrolyzer_front.png",
    desc: "Estágio 1 de Oxigênio: converte Gelo Lunar, Estilhaços de Gelo ou Água Destilada em Oxigênio (O2) e Células de Hidrogênio (H2).",
    specs: { "Consumo": "60 FE/t", "Saída": "O2 + hydrogen_cell" }
  },
  {
    id: "lastonthemoon:electrostatic_separator",
    name: "Separador Eletrostático",
    cat: "maquinas",
    badge: "Refino Avançado",
    img: "assets/img/blocks/electrostatic_separator_front.png",
    desc: "Estágio 2: processa Regolito Lunar ou Ilmenita Bruta para extrair O2, metais, Hélio-3 e reciclar Núcleos de Propulsão.",
    specs: { "Consumo": "90 FE/t", "Entradas": "Regolito / Ilmenita" }
  },
  {
    id: "lastonthemoon:cosmic_collector",
    name: "Coletor de Radiação Cósmica",
    cat: "maquinas",
    badge: "Gerador Passivo",
    img: "assets/img/blocks/cosmic_collector_front.png",
    desc: "Capta radiação cósmica e vento solar na superfície escura da Lua para gerar energia elétrica contínua sem combustível.",
    specs: { "Requisito": "Acesso ao Céu", "Tipo": "Gerador Passivo FE" }
  },
  {
    id: "lastonthemoon:hydrogen_generator",
    name: "Gerador a Hidrogênio",
    cat: "maquinas",
    badge: "Gerador Ativo",
    img: "assets/img/blocks/hydrogen_generator_front_on.png",
    desc: "Queima Células de Hidrogênio produzidas pelo Eletrolisador para gerar energia elétrica de alta potência para sua base.",
    specs: { "Geração": "80 FE/t", "Buffer": "40.000 FE", "Combustível": "hydrogen_cell" }
  },
  {
    id: "lastonthemoon:crimson_rtg_generator",
    name: "Reator RTG de Cristal Carmesim",
    cat: "maquinas",
    badge: "Gerador Tier 3",
    img: "assets/img/blocks/crimson_rtg_front_on.png",
    desc: "Converte o decaimento térmico de Cristais Vermelhos Instáveis em energia constante mesmo em cavernas profundas sem acesso ao céu.",
    specs: { "Geração": "160 FE/t", "Buffer": "100.000 FE", "Combustível": "crimson_shard" }
  },
  {
    id: "lastonthemoon:hydroponic_planter",
    name: "Estufa Hidropônica UV",
    cat: "maquinas",
    badge: "Cultivo Lunar",
    img: "assets/img/blocks/hydroponic_planter.png",
    desc: "Unidade fechada com iluminação UV para cultivo de plantas e produção biológica em bases lunares.",
    specs: { "Função": "Cultivo em Vácuo", "Iluminação": "UV Integrada" }
  },

  // ==================== RECURSOS, MINÉRIOS & LIGAS ====================
  {
    id: "lastonthemoon:lunar_quartz_ore",
    name: "Minério de Quartzo Lunar",
    cat: "recursos",
    badge: "Minério (Y: 20–80)",
    img: "assets/img/blocks/lunar_quartz_ore.png",
    desc: "Encontrado nas paredes das crateras e terras altas. Dropa Quartzo Lunar Bruto.",
    specs: { "Drop": "raw_lunar_quartz", "Camada": "Y: 20 a 80" }
  },
  {
    id: "lastonthemoon:lunar_carbon_ore",
    name: "Minério de Grafite Lunar",
    cat: "recursos",
    badge: "Minério (Y: -32–30)",
    img: "assets/img/blocks/lunar_carbon_ore.png",
    desc: "Veios profundos no basalto lunar. Dropa Grafite Lunar Bruto.",
    specs: { "Drop": "raw_lunar_carbon", "Camada": "Y: -32 a 30" }
  },
  {
    id: "lastonthemoon:lunar_ilmenite_ore",
    name: "Minério de Ilmenita Lunar",
    cat: "recursos",
    badge: "Minério (Y: -20–40)",
    img: "assets/img/blocks/lunar_ilmenite_ore.png",
    desc: "Óxido de ferro e titânio. Dropa Ilmenita Bruta para ligas avançadas.",
    specs: { "Drop": "raw_ilmenite", "Camada": "Y: -20 a 40" }
  },
  {
    id: "lastonthemoon:helium3_ore",
    name: "Minério de Hélio-3",
    cat: "recursos",
    badge: "Minério Raro",
    img: "assets/img/blocks/helium3_ore.png",
    desc: "Isótopo raro aprisionado no solo lunar para tecnologias avançadas.",
    specs: { "Drop": "helium3_crystal", "Uso": "Energia / Late-game" }
  },
  {
    id: "lastonthemoon:lunar_ice",
    name: "Gelo Lunar",
    cat: "recursos",
    badge: "Fonte de O2",
    img: "assets/img/blocks/lunar_ice.png",
    desc: "Bolsões congelados no fundo escuro de crateras. Dropa Estilhaços de Gelo Lunar (ou o bloco com Toque Suave).",
    specs: { "Drop": "lunar_ice_shard (2–4)", "Camada": "Y: 10 a 45" }
  },
  {
    id: "lastonthemoon:silicon_ingot",
    name: "Lingote de Silício",
    cat: "recursos",
    badge: "Liga Composta",
    img: "assets/img/items/silicon_ingot.png",
    desc: "Produzido exclusivamente no Forno de Arco combinando Cristal de Quartzo Lunar + Barra de Carbono Refinado.",
    specs: { "Receita": "1x Quartzo + 1x Carbono", "Subproduto": "slag" }
  },
  {
    id: "lastonthemoon:titanium_iron_alloy_ingot",
    name: "Barra de Liga Ferro-Titânio",
    cat: "recursos",
    badge: "Liga Estrutural",
    img: "assets/img/items/titanium_iron_alloy_ingot.png",
    desc: "Liga metálica resistente obtida da Ilmenita, usada em máquinas avançadas e blindagem.",
    specs: { "Origem": "raw_ilmenite", "Uso": "Máquinas & Trajes" }
  },
  {
    id: "lastonthemoon:cosmic_wafer",
    name: "Célula de Captação Cósmica",
    cat: "recursos",
    badge: "Componente",
    img: "assets/img/items/cosmic_wafer.png",
    desc: "Placa fotovoltaica/cósmica à base de silício usada na construção do Coletor Cósmico.",
    specs: { "Base": "2x silicon_ingot + Quartzo + Sucata" }
  },
  {
    id: "lastonthemoon:circuit_board_t1",
    name: "Placa de Circuito Tier 1",
    cat: "recursos",
    badge: "Componente",
    img: "assets/img/items/circuit_board_t1.png",
    desc: "Circuito eletrônico integrado com Cristal Vermelho Instável para máquinas Tier 1 e módulos EVA.",
    specs: { "Base": "Silício + Sucata + crimson_shard" }
  },
  {
    id: "lastonthemoon:hydrogen_cell",
    name: "Célula de Hidrogênio",
    cat: "recursos",
    badge: "Combustível",
    img: "assets/img/items/hydrogen_cell.png",
    desc: "Cápsula pressurizada de H2 gerada como subproduto no Eletrolisador e queimada no Gerador a Hidrogênio.",
    specs: { "Energia": "80 FE/t por 200 ticks" }
  },
  {
    id: "lastonthemoon:crimson_shard",
    name: "Cristal Vermelho Instável",
    cat: "recursos",
    badge: "Energia Carmesim",
    img: "assets/img/items/crimson_shard.png",
    desc: "Coletado de Clusters de Cristal Carmesim ou dropado por Sondas Corrompidas (65%). Alimenta o Reator RTG.",
    specs: { "RTG": "160 FE/t por 300 ticks", "Uso": "Circuitos & RTG" }
  },
  {
    id: "lastonthemoon:scrap_metal",
    name: "Sucata Metálica",
    cat: "recursos",
    badge: "Reciclagem",
    img: "assets/img/items/scrap_metal.png",
    desc: "Restos industriais de sondas e destroços lunares, base para chapas estruturais e circuitos.",
    specs: { "Drop": "Sonda (100%, 1–3)", "Uso": "Crafting & Refino" }
  },
  {
    id: "lastonthemoon:lunar_filament",
    name: "Filamento Lunar",
    cat: "recursos",
    badge: "Raro",
    img: "assets/img/items/lunar_filament.png",
    desc: "Material raro ligado à Tartaruga de Anortosito e receitas de altíssimo nível, como o Tanque de Oxigênio Eterno.",
    specs: { "Uso Principal": "Tanque Eterno (Tier 5)" }
  },

  // ==================== TERRENO & SUBTERRÂNEO ====================
  {
    id: "lastonthemoon:lunar_regolith",
    name: "Regolito Lunar",
    cat: "terreno",
    badge: "Superfície",
    img: "assets/img/blocks/lunar_regolith.png",
    desc: "Solo cinza-prateado da superfície lunar com 4 variações visuais e partículas de poeira ao correr ou cair.",
    specs: { "Dureza": "0.6F", "Som": "Areia Compactada" }
  },
  {
    id: "lastonthemoon:lunar_basalt",
    name: "Basalto Lunar",
    cat: "terreno",
    badge: "Rocha Profunda",
    img: "assets/img/blocks/lunar_basalt.png",
    desc: "Rocha vulcânica escura que forma o subsolo e as bordas das crateras lunares.",
    specs: { "Dureza": "1.8F", "Camada": "Subsolo Lunar" }
  },
  {
    id: "lastonthemoon:lunar_moss",
    name: "Musgo Lunar Bioluminescente",
    cat: "terreno",
    badge: "Floresta Subterrânea",
    img: "assets/img/blocks/bioluminescent_lunar_moss_top.png",
    desc: "Tapete orgânico turquesa das florestas subterrâneas (abaixo de Y: 50) que emite luz ciano suave.",
    specs: { "Luz": "7", "Bioma": "Floresta Lunar Escondida" }
  },
  {
    id: "lastonthemoon:selenite_soil",
    name: "Solo de Selenita",
    cat: "terreno",
    badge: "Solo Fértil",
    img: "assets/img/blocks/selenite_soil_top.png",
    desc: "Solo mineralizado com cristais de selenita ciano nas cavernas subterrâneas.",
    specs: { "Luz": "4", "Uso": "Base de Flora Subterrânea" }
  },
  {
    id: "lastonthemoon:geothermal_vent",
    name: "Fumarola Geotérmica",
    cat: "terreno",
    badge: "Fonte Térmica",
    img: "assets/img/blocks/geothermal_vent_top.png",
    desc: "Chaminé vulcânica de cavernas profundas com núcleo ciano incandescente e pluma contínua de vapor.",
    specs: { "Luz": "12", "Efeito": "Vapor & Calor" }
  },
  {
    id: "lastonthemoon:lunar_glass",
    name: "Vidro Lunar Reforçado",
    cat: "terreno",
    badge: "Construção Selada",
    img: "assets/img/blocks/lunar_glass.png",
    desc: "Vidro transparente conectado ideal para observatórios e cúpulas pressurizadas pelo Selador de Oxigênio.",
    specs: { "Transparência": "Conectada", "Uso": "Bases Pressurizadas" }
  },

  // ==================== BIOMA CORROMPIDO ====================
  {
    id: "lastonthemoon:corrupted_regolith",
    name: "Regolito Corrompido Carmesim",
    cat: "corrupcao",
    badge: "Terreno Hostil",
    img: "assets/img/blocks/corrupted_regolith_top.png",
    desc: "Crosta carmesim que se espalha lentamente para o regolito lunar exposto e reverte se coberta por blocos sólidos.",
    specs: { "Comportamento": "Espalhamento / Decaimento", "Perigo": "Radiação Local" }
  },
  {
    id: "lastonthemoon:corrupted_lunar_basalt",
    name: "Basalto Lunar Corrompido",
    cat: "corrupcao",
    badge: "Rocha Infectada",
    img: "assets/img/blocks/corrupted_lunar_basalt_side.png",
    desc: "Coluna de basalto escuro rasgada por veios carmesins brilhantes nas cavernas e encostas corrompidas.",
    specs: { "Orientação": "Pilar (X/Y/Z)", "Luz": "2" }
  },
  {
    id: "lastonthemoon:crimson_vein_mesh",
    name: "Malha de Veias Carmesim",
    cat: "corrupcao",
    badge: "Cobertura Orgânica",
    img: "assets/img/blocks/crimson_vein_mesh.png",
    desc: "Malha multiface que adere a qualquer face sólida (chão, paredes e teto) criando transição orgânica nas bordas do bioma.",
    specs: { "Tipo": "MultifaceBlock", "Luz": "3" }
  },
  {
    id: "lastonthemoon:crimson_spore_pod",
    name: "Bulbo de Esporos Carmesim",
    cat: "corrupcao",
    badge: "Flora Emissiva",
    img: "assets/img/blocks/crimson_spore_pod.png",
    desc: "Bulbo pulsante bioluminescente que libera nuvens de esporos carmesins no escuro lunar.",
    specs: { "Luz": "7", "Partículas": "spore_smoke" }
  },
  {
    id: "lastonthemoon:pulsing_spore_cap",
    name: "Cogumelo de Esporos Pulsante",
    cat: "corrupcao",
    badge: "Fungo Alienígena",
    img: "assets/img/blocks/pulsing_spore_cap.png",
    desc: "Fungo carmesim de brilho vermelho-claro que goteja esporos lentamente sobre o solo corrompido.",
    specs: { "Luz": "6", "Partículas": "Esporos Lentos" }
  },
  {
    id: "lastonthemoon:spore_geyser",
    name: "Gêiser / Chaminé de Esporos",
    cat: "corrupcao",
    badge: "Perigo Ambiental",
    img: "assets/img/blocks/spore_geyser.png",
    desc: "Abertura porosa que expele jatos pressurizados de vapor e esporos corrompidos, elevando o nível de corrupção na HUD.",
    specs: { "Raio": "6 Blocos", "Partículas": "corrupted_geyser_steam" }
  },
  {
    id: "lastonthemoon:crystalline_crimson_cluster",
    name: "Cluster de Cristal Carmesim",
    cat: "corrupcao",
    badge: "Fonte de Cristal",
    img: "assets/img/blocks/crystalline_crimson_cluster.png",
    desc: "Aglomerado cristalino altamente luminoso encontrado nas zonas densas da corrupção. Dropa Cristais Vermelhos Instáveis.",
    specs: { "Luz": "10", "Drop": "crimson_shard (2–4)" }
  },

  // ==================== CRIATURAS & BIOMAS ====================
  {
    id: "lastonthemoon:lunar_crawler",
    name: "Aranha Lunar Corrompida",
    cat: "criaturas",
    badge: "Mob Hostil",
    img: null,
    symbol: "ALC",
    desc: "Aranha lunar infectada por veias carmesins. Surge em pedras corrompidas e pode causar vazamento de oxigênio no traje.",
    specs: { "Habitat": "Terras Corrompidas", "Ameaça": "Corpo a corpo + Vazamento O2" }
  },
  {
    id: "lastonthemoon:resonance_cyst",
    name: "Nódulo Sônico (Sentinela)",
    cat: "criaturas",
    badge: "Mob Raro",
    img: null,
    symbol: "NOD",
    desc: "Entidade lenta presa ao solo corrompido que emite pulsos de interferência, embaralhando o HUD de O2 sem proteção Tier 2 e atraindo mobs.",
    specs: { "Spawn": "Raro (nível Enderman)", "Efeito": "Interferência HUD & Alerta" }
  },
  {
    id: "lastonthemoon:corrupted_drill_drone",
    name: "Sonda de Mineração Corrompida",
    cat: "criaturas",
    badge: "Drone Voador",
    img: null,
    symbol: "DRN",
    desc: "Flutua usando propulsores, realiza investidas rápidas com sua broca giratória e causa Despressurização Rápida por 5s.",
    specs: { "HP": "18.0 (9 corações)", "Armadura": "4.0", "Drops": "Sucata, Cristal, Bateria, Propulsor" }
  },
  {
    id: "lastonthemoon:anorthosite_tortoise",
    name: "Tartaruga de Anortosito",
    cat: "criaturas",
    badge: "Criatura Rara",
    img: null,
    symbol: "TRT",
    desc: "Criatura lunar rara e pacífica com casco em degradê claro e cristais azuis que repelem monstros da corrupção.",
    specs: { "Comportamento": "Pacífica / Repelente", "Drop/Sinal": "Material raro (Filamento Lunar)" }
  },
  {
    id: "lastonthemoon:lunar_surface",
    name: "Superfície Lunar & Terras Corrompidas",
    cat: "criaturas",
    badge: "Biomas Lunares",
    img: null,
    symbol: "BIO",
    desc: "A Lua conta com Superfície Lunar (planícies e crateras), Campos de Gelo Lunar, Floresta Lunar Escondida (< Y: 50) e Terras Corrompidas Lunares.",
    specs: { "Gravidade": "0.16G", "Ciclo": "Noite Eterna (Terra no Horizonte)" }
  }
];
