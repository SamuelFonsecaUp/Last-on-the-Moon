# Changelog

Formato: [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/). Versionamento: [SemVer](https://semver.org/lang/pt-BR/).

## [Unreleased]

### Added
- Primeira ferramenta do mod: `extraction_claw_tier1` (*Garra Extratora Tier 1*) com modelo 3D próprio, nível de mineração Tier 1 (ferro lunar, grafite/carbono lunar, quartzo lunar e sucata), receita na bancada e feixe laser fraco emitindo partículas `selenite_spore`.
- Novas receitas de reciclagem e aproveitamento (Fase 9, D8): `mineral_slag` (alto-forno → pepita de ferro), `damaged_thruster` (→ 6x `scrap_metal`) e `luminescent_selenite_dust` (→ 4x `lunar_light_panel`).
- Opção de acessibilidade `disableHudBlink` em `ModClientConfig` e comandos administrativos `/lotm_admin oxygen|corruption|atmosphere` (`AdminCommands`).
- Tags comuns `c:` por material geradas via DataGen (`c:ores/*`, `c:ingots/*`, `c:raw_materials/*`, `c:dusts/*`, `c:gems`, `c:storage_blocks/*`) para compatibilidade com modpacks (B-29).
- Opção `requireScannerForJade` em `ModClientConfig` e chaves de tradução `jade.lastonthemoon.*` para o plugin do Jade (B-10).
- Tag de bioma `lastonthemoon:is_lunar` gerada via `ModBiomeTagProvider` reunindo os 4 biomas lunares.
- Novas opções em `ModClientConfig`: `customTitleScreen`, `customPauseScreen`, `vacuumAcoustics`, `blueHotbarOverlay` e `hideVanillaVitals` (todas `true` por padrão para compatibilidade e personalização).
- Árvore de advancements de progressão via datagen (`story/root`, `sealed_room`, `lunar_power`, `alloy_smelter`, `crimson_wastes` em `ModAdvancementProvider`), traduzida em `pt_br` e `en_us`.
- Capability `Capabilities.EnergyStorage.ITEM` (`ComponentEnergyStorage`) para `drone_battery`, permitindo recarga e integração nativa com outros mods (B-16).
- Configuração `ventExcessByproducts` (padrão `true`) em `ModServerConfig` para controlar se Eletrolisador e Separador pausam quando o slot secundário (H₂ / raro) está cheio (B-18).
- `AtmosphereManager` centralizado por dimensão e configuração `maxSealedRoomVolume` (1500 por padrão, B-05, B-24).
- `LifeSupportService` com lógica pura de consumo de oxigênio, hipotermia e exposição à corrupção, coberto por testes unitários (`LifeSupportServiceTest`).
- Configs `COMMON` (`ModCommonConfig`) e `SERVER` (`ModServerConfig`) com todos os números de balanceamento atuais como padrão (oxigênio máximo, gravidade lunar, taxas de geração de FE e intervalo de sync, B-27).
- `ModTags` (`corruption_sources`, `blue_energy_sources`, `oxygen_tanks`, `corrupted_items`, `corrupted_mobs`, `vacuum`) e geração via datagen (`ModBlockTagProvider`, `ModItemTagProvider`, `ModEntityTypeTagProvider`, B-26).
- Receitas novas (B-02, decisão D8): estufa hidropônica com musgo lunar no lugar da terra (a receita com terra continua) e 8 regolito lunar + 1 cristal carmesim → 8 regolito lunar corrompido. Com elas, todo item do mod pode ser obtido em sobrevivência. Impacto na economia: a estufa passa a ser craftável na Lua; o regolito corrompido é decorativo e perigoso (contato com corrupção).
- Separador eletrostático aceita poeira lunar (→ silício bruto, 25% de chance de pó de quartzo lunar no slot raro, +125 mB de O₂ para a sala) e cristal de hélio-3 (→ pó de hélio-3) (B-02, decisão D8). Impacto na economia: `raw_silicon`, `lunar_quartz_dust` e `helium3_dust` ganham fonte, o que destrava tanques T2–T4 e eterno, os 4 módulos do traje, o capacete e o tanque básico por receita, e os circuitos T4/T5. O O₂ por regolito não muda (1 regolito = 4 poeiras × 125 mB = 500 mB); o pó de He-3 volta a cristal na fornalha 1:1, sem ganho em ciclo.
- Solo de selenita e vents geotérmicos passam a gerar nas cavernas da floresta escondida (B-02, decisão D8): manchas de até 16 blocos de solo (6 por chunk, Y −32 a 46) e veios de até 3 vents (3 por chunk, Y −48 a 40), só em chunks novos. Impacto na economia: o sifão geotérmico (100 FE/t) deixa de ser inútil e vira a primeira fonte de energia sem circuito, o que destrava a fundidora, o silício e os circuitos.
- Teste `SurvivalReachabilityTest` (roda no `build` e no CI): calcula o que dá para obter em sobrevivência na Lua, modelando bancadas, fornalhas, máquinas com energia e o nível de ferramenta de cada bloco. Substitui o script `docs/conhecimento/scripts/reachability.py`. Revelou o B-58.
- Testes JUnit no runtime de testes do ModDevGradle: `RegistryBaselineTest` (nenhum ID registrado pode sumir; baseline em `docs/baseline/registry-ids.json`) e `LanguageCompletenessTest` (`en_us` = `pt_br`, todo bloco/item/entidade com nome).
- GameTests em `src/gametest` (não vão para o jar), rodados no CI: selador sela sala fechada e detecta vazamento, eletrolisador converte gelo em hidrogênio, máquinas rodam no servidor dedicado.
- Propriedade Gradle `companion_mods` (padrão `true`) para rodar o jogo de desenvolvimento sem Sodium, Iris, JEI etc.
- Base de conhecimento (`docs/conhecimento/`), guia de reestruturação (`docs/agentes/`) e `AGENTS.md`.

### Fixed
- Preset `lastonthemoon:lunar_world` agora gera Nether e The End com seus biomas vanilla nativos em vez do bioma da superfície lunar (B-13).
- `CrashedSurveyVesselBuilder` não exporta mais NBT automático para `config/` em toda criação de mundo, registra erros no log em vez de silenciá-los e removeu a reflexão morta do FramedBlocks (B-21, B-25).
- `EmergencyLockerMenu.fromNetwork` agora usa um `ItemStackHandler` vazio de fallback se o `BlockEntity` ainda não estiver presente no cliente, evitando crash em dessincronização (B-35).
- Abrir a mochila do traje EVA pela mão secundária agora usa `Inventory.SLOT_OFFHAND` em vez de `EquipmentSlot.OFFHAND.getIndex()`, evitando o fechamento imediato do menu (B-57).
- `AlloySmelterBlockEntity` agora faz cache da receita resolvida por entrada (evitando `getRecipeFor` todo tick) e aplica histerese no estado `LIT`, enquanto `AlloySmeltingRecipe.matches` passa a funcionar também no cliente (JEI/EMI, B-30, B-31).
- `CorruptedDrillDroneEntity` agora drena oxigênio primeiro do tanque ativo equipado no slot do traje EVA antes de checar tanques soltos no inventário (B-36).
- Espalhamento de `corrupted_regolith` respeita `ModCommonConfig.enableCrimsonSpread` (B-20).
- Mundos com costelas fossilizadas ou com o item do cluster cristalino carmesim (removidos no upstream `05ef2ae`) não perdem nada ao abrir: as costelas viram blocos de osso com o mesmo eixo (os arcos continuam de pé) e os clusters em inventário viram cristais carmesim, o mesmo que o bloco dropa agora (B-61). Impacto na economia: nenhum; o bloco de osso não tem efeito de corrupção, como a costela.
- Dá para começar a sobrevivência na Lua (B-58, decisão D21): 4 troncos lunares fazem uma bancada de trabalho (cabe no inventário), 1 tronco lunar dá 4 gravetos, o pedregulho lunar serve para a fornalha e para ferramentas de pedra vanilla, e o baú inicial da nave traz uma picareta de pedra (também em naves vindas de um NBT exportado antes). Antes não havia como fazer bancada, fornalha nem picareta, o que travava 71 dos 103 itens do mod. Impacto na economia: só destrava o começo do jogo; as receitas do mod não mudam.
- Sincelos que estavam em inventários de mundos salvos entre o `eb0f5bc` e o `df5c7ac` (quando o sincelo ainda tinha item) viram estilhaços de gelo em vez de sumir (alias `icicle` → `lunar_ice_shard`, B-59). Impacto na economia: nenhum; é o mesmo item que o bloco dropa hoje.
- Salas pressurizadas não vazam mais de um mundo para outro na mesma sessão do singleplayer nem ficam registradas depois que o selador sai do mundo (quebrado ou com o chunk descarregado); o selador reescaneia a sala no primeiro tick depois de carregar (B-05, correção mínima). No cliente, as regras do vácuo (elytra, cama, âncora, balde, isqueiro, foguete, tochas) passam a prever com o estado de sala do jogador sincronizado pelo servidor, em vez de ler a memória do servidor: em servidor dedicado o cliente deixa de achar que tudo é vácuo (elytra travando, camas canceladas dentro de salas). Impacto na economia: nenhum; a regra continua decidida pelo servidor.
- A estufa hidropônica agora liga dentro de uma sala selada (antes nunca ligava, porque o teste de sala usava a posição da própria máquina, que é um bloco sólido e nunca faz parte do volume de ar; B-04). Uma máquina conta como "dentro da sala" quando um dos 6 vizinhos faz parte do volume. A mesma regra vale para o O₂ que a estufa, o eletrolisador e o separador mandam para a sala: antes só chegava se o selador estivesse a até 8 blocos. Impacto na economia: a estufa passa a existir como fonte de comida e de O₂ (+5 mB/tick, como documentado); eletrolisador e separador dentro de salas grandes, longe do selador, passam a entregar o O₂ que antes se perdia.
- Abrir e fechar a mochila do traje não restaura mais o O₂ do tanque nem a energia da bateria gastos enquanto ela estava aberta (exploit de O₂ e energia infinitos, B-03). O menu agora mostra a carga real ao vivo. Impacto na economia: só some o exploit; quem não o usava não nota diferença.
- Mundos criados antes da remoção de `ancient_scrap_block`, `titanium_ingot` e `circuit_board_t1` voltam a carregar esses itens e blocos: os IDs antigos agora são aliases de `scrap_block`, `titanium_iron_alloy_ingot` e `circuit_tier_1` (B-51). Impacto na economia: nenhum para mundos novos; em mundos antigos o jogador recupera o que já tinha, convertido no item que substituiu o antigo no upstream (a liga Ti-Fe já ocupa o lugar do lingote de titânio em todas as receitas).
- CI: `gradlew` sem bit de execução fazia todo build do GitHub Actions falhar (B-01). O workflow agora roda testes, confere se `src/generated` está em dia e publica o jar.

### Changed
- Centralizada a detecção de ambiente lunar em `LunarEnvironmentHelper.isMoon` (com suporte à tag `lastonthemoon:vacuum`, B-26).
- Unificada a distribuição de energia para vizinhos em `EnergyHelper.pushEnergyToNeighbors` (B-28) e substituído `MachineKind.ordinal()` por nome na rede (`MachineMenu` / `SimpleMachineBlock`).
- Otimizada a sincronização de attachments em `PlayerOxygenHandler` (`setIfChanged`, evitando pacotes redundantes por tick, B-17).
- Internacionalizados os títulos de `MachineKind` (`container.lastonthemoon.*`) e mensagens de vácuo em `LunarPhysicsEvents` (`message.lastonthemoon.vacuum.*`, B-11 parte 1).
- Removido o atributo depreciado `bus` de dois `@EventBusSubscriber` (mesmo registro de eventos; some o aviso de compilação).
- Nenhuma mudança de jogabilidade.
