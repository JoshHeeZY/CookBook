# CookBook

Android app (single module `:app`), built with Gradle.

## Git workflow

- Every new feature goes on its own branch named `feature/<short-name>`, created from an up-to-date `main`:
  ```powershell
  git checkout main
  git pull
  git checkout -b feature/<short-name>
  ```

## Commits and PRs

- Never add `Co-Authored-By: Claude` or any other Claude/AI attribution to commit messages, PR titles, or PR descriptions. Commits are authored only by the user (the configured `user.name` / `user.email`).
- All commits must be signed so they show as **Verified** on GitHub (SSH signing is configured globally via `gpg.format=ssh` and `commit.gpgsign=true`).
  - Never use `--no-gpg-sign`, `-c commit.gpgsign=false`, or any other way of bypassing signing.
  - If signing fails, stop and tell the user. Do not retry unsigned or change the signing config.

## Before committing

Build the app and run the unit tests. Both must pass before you commit:

```powershell
./gradlew.bat assembleDebug
./gradlew.bat testDebugUnitTest
```

If either fails, fix the problem or report it. Do not commit.
