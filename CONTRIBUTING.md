# Contributing to Quiet Launcher

Thanks for your interest in contributing! This document explains the branch model, commit conventions, and pull request process.

## Branch model

- **`main`** — stable releases. Never commit directly to `main`.
- **`milestone/*`** — integration branches for each milestone (e.g. `milestone/0-foundation`, `milestone/1-mvp`). These branches collect work from feature branches and represent the state of the project at the end of a milestone.
- **`feat/*`** — feature branches for individual tasks (e.g. `feat/launcher-home`, `feat/app-drawer-search`). Branch from the current milestone branch, not from `main`.

## Workflow

1. **Pick a task** from the current milestone's roadmap (see [docs/ROADMAP.md](docs/ROADMAP.md)).
2. **Create a feature branch** from the current milestone branch:
   ```sh
   git checkout milestone/1-mvp
   git checkout -b feat/my-feature
   ```
3. **Make focused commits** with clear messages (see commit conventions below).
4. **Push your branch** and open a **pull request** into the current milestone branch (e.g. `milestone/1-mvp`), not into `main`.
5. **Address review feedback** and push updates to the same branch.
6. **Squash and merge** (or rebase and merge) into the milestone branch once approved.

## Commit conventions

Use conventional commit messages:

- `feat:` — a new feature for the user, not a fix to a bug.
- `fix:` — a bug fix.
- `docs:` — documentation only changes.
- `style:` — changes that do not affect the meaning of the code (white-space, formatting, missing semi-colons, etc).
- `refactor:` — a code change that neither fixes a bug nor adds a feature.
- `perf:` — a code change that improves performance.
- `test:` — adding missing tests or correcting existing tests.
- `chore:` — changes to the build process or auxiliary tools and libraries.

Example:
```
feat: add essentials list to home screen

- User can pick up to 6 apps to show on the home screen.
- Persisted locally using SharedPreferences.
- Added EssentialsRepository and EssentialsViewModel.
```

## Code style

- Follow the [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html).
- Use [ktlint](https://github.com/pinterest/ktlint) for formatting (future milestone).
- Write clear, self-documenting code. Add comments only when the "why" is not obvious.

## Testing

- Write unit tests for repositories and view models (future milestone).
- Write UI tests for critical flows (future milestone).
- Run `./gradlew test` before opening a PR.

## Questions?

Open an issue or reach out to the maintainers. Thanks for contributing!