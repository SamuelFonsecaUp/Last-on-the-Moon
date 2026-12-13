# Changelog

Formato: [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/). Versionamento: [SemVer](https://semver.org/lang/pt-BR/).

## [Unreleased]

### Added
- Testes JUnit no runtime de testes do ModDevGradle: `RegistryBaselineTest` (nenhum ID registrado pode sumir; baseline em `docs/baseline/registry-ids.json`) e `LanguageCompletenessTest` (`en_us` = `pt_br`, todo bloco/item/entidade com nome).
- Propriedade Gradle `companion_mods` (padrão `true`) para rodar o jogo de desenvolvimento sem Sodium, Iris, JEI etc.
- Base de conhecimento (`docs/conhecimento/`), guia de reestruturação (`docs/agentes/`) e `AGENTS.md`.

### Fixed
- CI: `gradlew` sem bit de execução fazia todo build do GitHub Actions falhar (B-01). O workflow agora roda testes, confere se `src/generated` está em dia e publica o jar.

### Changed
- Nenhuma mudança de jogabilidade.
