# Changelog

Formato: [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/). Versionamento: [SemVer](https://semver.org/lang/pt-BR/).

## [Unreleased]

### Added
- Separador eletrostático aceita poeira lunar (→ silício bruto, 25% de chance de pó de quartzo lunar no slot raro, +125 mB de O₂ para a sala) e cristal de hélio-3 (→ pó de hélio-3) (B-02, decisão D8). Impacto na economia: `raw_silicon`, `lunar_quartz_dust` e `helium3_dust` ganham fonte, o que destrava tanques T2–T4 e eterno, os 4 módulos do traje, o capacete e o tanque básico por receita, e os circuitos T4/T5. O O₂ por regolito não muda (1 regolito = 4 poeiras × 125 mB = 500 mB); o pó de He-3 volta a cristal na fornalha 1:1, sem ganho em ciclo.
- Solo de selenita e vents geotérmicos passam a gerar nas cavernas da floresta escondida (B-02, decisão D8): manchas de até 16 blocos de solo (6 por chunk, Y −32 a 46) e veios de até 3 vents (3 por chunk, Y −48 a 40), só em chunks novos. Impacto na economia: o sifão geotérmico (100 FE/t) deixa de ser inútil e vira a primeira fonte de energia sem circuito, o que destrava a fundidora, o silício e os circuitos.
- Teste `SurvivalReachabilityTest` (roda no `build` e no CI): calcula o que dá para obter em sobrevivência na Lua, modelando bancadas, fornalhas, máquinas com energia e o nível de ferramenta de cada bloco. Substitui o script `docs/conhecimento/scripts/reachability.py`. Revelou o B-58.
- Testes JUnit no runtime de testes do ModDevGradle: `RegistryBaselineTest` (nenhum ID registrado pode sumir; baseline em `docs/baseline/registry-ids.json`) e `LanguageCompletenessTest` (`en_us` = `pt_br`, todo bloco/item/entidade com nome).
- GameTests em `src/gametest` (não vão para o jar), rodados no CI: selador sela sala fechada e detecta vazamento, eletrolisador converte gelo em hidrogênio, máquinas rodam no servidor dedicado.
- Propriedade Gradle `companion_mods` (padrão `true`) para rodar o jogo de desenvolvimento sem Sodium, Iris, JEI etc.
- Base de conhecimento (`docs/conhecimento/`), guia de reestruturação (`docs/agentes/`) e `AGENTS.md`.

### Fixed
- Dá para começar a sobrevivência na Lua (B-58, decisão D21): 4 troncos lunares fazem uma bancada de trabalho (cabe no inventário), 1 tronco lunar dá 4 gravetos, o pedregulho lunar serve para a fornalha e para ferramentas de pedra vanilla, e o baú inicial da nave traz uma picareta de pedra (também em naves vindas de um NBT exportado antes). Antes não havia como fazer bancada, fornalha nem picareta, o que travava 71 dos 103 itens do mod. Impacto na economia: só destrava o começo do jogo; as receitas do mod não mudam.
- Sincelos que estavam em inventários de mundos salvos entre o `eb0f5bc` e o `df5c7ac` (quando o sincelo ainda tinha item) viram estilhaços de gelo em vez de sumir (alias `icicle` → `lunar_ice_shard`, B-59). Impacto na economia: nenhum; é o mesmo item que o bloco dropa hoje.
- Salas pressurizadas não vazam mais de um mundo para outro na mesma sessão do singleplayer nem ficam registradas depois que o selador sai do mundo (quebrado ou com o chunk descarregado); o selador reescaneia a sala no primeiro tick depois de carregar (B-05, correção mínima). No cliente, as regras do vácuo (elytra, cama, âncora, balde, isqueiro, foguete, tochas) passam a prever com o estado de sala do jogador sincronizado pelo servidor, em vez de ler a memória do servidor: em servidor dedicado o cliente deixa de achar que tudo é vácuo (elytra travando, camas canceladas dentro de salas). Impacto na economia: nenhum; a regra continua decidida pelo servidor.
- A estufa hidropônica agora liga dentro de uma sala selada (antes nunca ligava, porque o teste de sala usava a posição da própria máquina, que é um bloco sólido e nunca faz parte do volume de ar; B-04). Uma máquina conta como "dentro da sala" quando um dos 6 vizinhos faz parte do volume. A mesma regra vale para o O₂ que a estufa, o eletrolisador e o separador mandam para a sala: antes só chegava se o selador estivesse a até 8 blocos. Impacto na economia: a estufa passa a existir como fonte de comida e de O₂ (+5 mB/tick, como documentado); eletrolisador e separador dentro de salas grandes, longe do selador, passam a entregar o O₂ que antes se perdia.
- Abrir e fechar a mochila do traje não restaura mais o O₂ do tanque nem a energia da bateria gastos enquanto ela estava aberta (exploit de O₂ e energia infinitos, B-03). O menu agora mostra a carga real ao vivo. Impacto na economia: só some o exploit; quem não o usava não nota diferença.
- Mundos criados antes da remoção de `ancient_scrap_block`, `titanium_ingot` e `circuit_board_t1` voltam a carregar esses itens e blocos: os IDs antigos agora são aliases de `scrap_block`, `titanium_iron_alloy_ingot` e `circuit_tier_1` (B-51). Impacto na economia: nenhum para mundos novos; em mundos antigos o jogador recupera o que já tinha, convertido no item que substituiu o antigo no upstream (a liga Ti-Fe já ocupa o lugar do lingote de titânio em todas as receitas).
- CI: `gradlew` sem bit de execução fazia todo build do GitHub Actions falhar (B-01). O workflow agora roda testes, confere se `src/generated` está em dia e publica o jar.

### Changed
- Removido o atributo depreciado `bus` de dois `@EventBusSubscriber` (mesmo registro de eventos; some o aviso de compilação).
- Nenhuma mudança de jogabilidade.
