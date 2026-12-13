# Mundo baseline — como criar e como conferir

Objetivo: provar que um mundo salvo **antes** da reestruturação abre **depois** dela sem perder nada (guia, §2.1). O mundo precisa ser criado com o código atual (`82d5cb9` ou o commit da `main` em que a Fase 0 for mesclada) e guardado fora do repositório (ex.: release asset `baseline-world.zip`), porque mundos não vão para o git.

> Status: **ainda não criado** (precisa do jogo aberto). Ver `docs/STATUS.md`.

## 1. Criar (uma vez, com o código atual)
1. `./gradlew runClient -Pcompanion_mods=false` (só o mod, para o mundo não depender de outros mods).
2. Novo mundo **"LOTM Baseline"**, tipo `Last on the Moon` (preset `lastonthemoon:lunar_world`), modo Sobrevivência, cheats ligados. Anote a semente.
3. Na nave, sem mexer no baú inicial ainda, anote: posição do spawn (F3) e conteúdo do baú.
4. Monte, perto da nave, e anote as coordenadas de cada item:
   - **Sala selada:** caixa 5×5×5 de `lunar_basalt` com `oxygen_sealer` dentro, energizado por um `hydrogen_generator` com `hydrogen_cell`. Confirme o estado `sealed` (F3 no bloco).
   - **Uma de cada máquina** com itens, energia e progresso no meio: fundidora (quartzo + carbono), eletrolisador (`lunar_ice` + tanque no slot 1), separador (`raw_ilmenite`), hidropônico (sementes), coletor, gerador H₂ (queimando), RTG (`crimson_shard`), painel lunar, sifão geotérmico.
   - **Armário de emergência** com os 108 slots ocupados (itens variados, inclusive com componentes: tanques com carga parcial, bateria parcial).
   - **Porta airlock** fechada numa parede da sala selada.
   - **Bancada de fabricação** virada para o sul (testa o `FACING`).
5. No jogador (use `/data get entity @s` antes de salvar e guarde a saída):
   - traje EVA completo vestido, mochila com `oxygen_tank_basic` pela metade, `drone_battery` pela metade, `rebreather_module` e `visor_lamp_module`;
   - O₂ do pulmão, corrupção e hipotermia diferentes do padrão (fique fora da sala e perto de blocos corrompidos por alguns segundos);
   - inventário com pelo menos um de cada item do mod (inclusive os 5 circuitos e as plantas novas).
6. Uma **tartaruga** já escovada (sem cristais) presa num cercado.
7. Salve e saia. Compacte a pasta `run/saves/LOTM Baseline` e guarde como `baseline-world-<commit>.zip`.
8. Opcional, mas recomendado: crie também um mundo no `fbca41a` com `titanium_ingot`, `circuit_board_t1` e `ancient_scrap_block` (bloco colocado e itens no inventário) para testar as aliases de B-51.

## 2. Conferir (ao fim de cada fase que mexe em salvamento)
Abra uma **cópia** do zip com o código novo e marque:

- [ ] O mundo abre sem erro no log (`run/logs/latest.log`: nada de `Unknown registry key`, `Failed to load`, exceção do mod).
- [ ] Spawn e nave no mesmo lugar; o baú inicial com o mesmo conteúdo anotado.
- [ ] Sala continua selada no primeiro scan (até 1 s); dá para respirar dentro.
- [ ] Cada máquina com os mesmos itens, energia e progresso (±1 tick); voltam a processar.
- [ ] Armário com os 108 slots iguais, inclusive cargas dos tanques/baterias.
- [ ] Porta airlock e bancada de fabricação com a mesma orientação/estado.
- [ ] Jogador: mesmos itens, traje e mochila; O₂, corrupção e hipotermia iguais à saída do `/data get entity @s`.
- [ ] Tartaruga ainda sem cristais e com o mesmo tempo de recrescimento.
- [ ] (Mundo `fbca41a`) itens/blocos removidos no upstream aparecem como o substituto (`circuit_tier_1`, `titanium_iron_alloy_ingot`, `scrap_block`).

Registre o resultado no PR da fase e em `docs/STATUS.md`.
