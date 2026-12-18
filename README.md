# PokeDex
Application to simulate the usage of a Pokedex from Pokemon in a cloud environment

## Folder Structure
The code is organized **by feature** rather than by layer: each top-level package is a self-contained module
that owns its domain model, persistence, and API. Classes are package-private by default; only what other
modules need is `public`. Module boundaries are enforced with Spring Modulith.

```
src/main/java/io/github/claydcomer/pokedex
├── PokeDexApplication.java   # Spring Boot entry point
├── catalog/                  # Pokémon, moves, abilities, types + search
├── matchup/                  # Type-effectiveness rules (pure Java)
├── importer/                 # Data pack validation and import pipeline
├── trainer/                  # Trainer profiles, Dex progress, teams
├── achievement/              # Achievements awarded from trainer events
└── shared/                   # Small cross-cutting utilities only
```

| Module        | Responsibility                                                                                  | Data store       |
|---------------|-------------------------------------------------------------------------------------------------|------------------|
| `catalog`     | Reference data for all Pokémon and the read/search API  | Postgres         |
| `matchup`     | Type-effectiveness calculations and team weakness/coverage analysis; no framework dependencies  | —                |
| `importer`    | Watches an inbox (local folder, later S3 → SQS), validates data pack files, and loads them      | Postgres (audit) |
| `trainer`     | Seen/caught tracking and team building per authenticated trainer                                | DynamoDB         |
| `achievement` | Listens for trainer events (e.g. `PokemonCaught`) and awards achievements                       | DynamoDB         |
| `shared`      | Cross-cutting helpers used by several modules; kept deliberately small                          | —                |

## Testing
Tests sit next to the code they cover (same feature package under `src/test/java`). The class name suffix decides how a test runs:

| Suffix      | Kind              | Plugin   | Runs with         | Use for                                                    |
|-------------|-------------------|----------|-------------------|------------------------------------------------------------|
| `*Test`     | Unit / slice test | Surefire | `./mvnw test`     | Plain Java logic, `@WebMvcTest` / `@DataJpaTest` slices    |
| `*IT`       | Integration test  | Failsafe | `./mvnw verify`   | Full `@SpringBootTest` context, real HTTP, Testcontainers  |

`./mvnw verify` runs both and writes a single coverage report merged from unit and integration runs to
`target/site/jacoco/index.html`.
