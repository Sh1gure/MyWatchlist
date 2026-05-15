# My Watchlist

Native Android movie browser built with Kotlin, Jetpack Compose, Material 3, Hilt,
Navigation Compose, Retrofit, Room, Coroutines, and Flow.

## Screenshots

<p>
  <img src="docs/screenshots/home.png" alt="Home screen" width="180" />
  <img src="docs/screenshots/detail.png" alt="Movie detail screen" width="180" />
  <img src="docs/screenshots/search.png" alt="Search screen" width="180" />
  <img src="docs/screenshots/lists.png" alt="Lists screen" width="180" />
  <img src="docs/screenshots/list_detail.png" alt="List detail screen" width="180" />
</p>

## Features

- Popular movies from TMDB v3.
- Search with debounce.
- Movie details with saved-data offline fallback.
- Custom watchlists with create, rename, delete, and movie membership actions.
- Type-safe Compose navigation with lifecycle-bound navigation command collection.
- Room persistence for saved movies, watchlists, and memberships.

## Setup

Create `local.properties` in the project root and add a TMDB v3 bearer token:

```properties
TMDB_ACCESS_TOKEN=<your_tmdb_access_token>
```

## Build

```bash
./gradlew :app:assembleDebug
```

## Test

```bash
./gradlew test
./gradlew detekt
```

Useful targeted checks:

```bash
./gradlew :core:data:testDebugUnitTest
./gradlew :core:database:testDebugUnitTest
./gradlew :feature:home:testDebugUnitTest
./gradlew :feature:search:testDebugUnitTest
./gradlew :feature:detail:testDebugUnitTest
./gradlew :feature:lists:testDebugUnitTest
```

## Structure

- `app` - activity, app shell, navigation graph, bottom tabs.
- `core:model` - shared models, typed routes, navigator contract.
- `core:network` - TMDB Retrofit API and DTOs.
- `core:database` - Room database, DAO, entities, converters.
- `core:data` - repositories and mappers.
- `core:domain` - use cases and flow helpers.
- `core:testing` - shared fakes, dispatcher rule, test data.
- `core:ui` - theme and reusable Compose components.
- `feature:*` - home, detail, search, and watchlist screens.

## Notes

- Build logic uses convention plugins, KSP, and centralized Detekt configuration.
- The app currently uses the first TMDB popular/search result page; pagination is future work.
- Offline support is focused on saved movie/watchlist data; broader cache policy is future work.
