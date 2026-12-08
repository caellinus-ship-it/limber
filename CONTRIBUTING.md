# Contributing to Limber

Thanks for helping. Limber is small and built for a circle of friends and teammates, so the process is light. A few rules keep it safe and consistent.

## Before you start

- **Small fix?** Open a pull request.
- **New feature or bigger change?** Open an issue first, or check the [roadmap](docs/superpowers/plans/2026-10-23-roadmap.md). Each roadmap piece gets a written plan in `docs/superpowers/plans/` before code, so it can build on what earlier pieces turned out to be.

Setup is in [docs/getting-started.md](docs/getting-started.md), and the code map is in [docs/architecture.md](docs/architecture.md).

## Workflow

1. Branch from `main`.
2. Write the test first where you can. Logic belongs in `core`, which has a coverage gate.
3. If you changed UI on purpose, re-record screenshots with `./gradlew :screenshotTests:recordPaparazziDebug` and look at every changed image.
4. Run `./gradlew spotlessApply`, then `scripts/check.sh`, which must exit 0.
5. Open a pull request. Include screenshots for UI changes and say how you tested.

### Commit messages

Use [Conventional Commits](https://www.conventionalcommits.org/):

```
feat(map): zoom to a single muscle on double tap
fix(session): keep the timer running after switching sides
docs: explain screenshot re-recording
```

Types: `feat`, `fix`, `refactor`, `docs`, `test`, `chore`, `perf`, `ci`.

## House rules

These are firm. Review will send a change back for breaking them.

- **No anatomy jargon in anything a person sees.** "Lower calf", not "soleus". "Outer hip", not "TFL". Latin names may appear only as internal IDs.
- **Never load a painful area.** Pain overrides every other routine rule.
- **Never diagnose.** Copy may suggest seeing someone. It never names a condition.
- **Pain is never shown by color alone.** Add a second cue (pattern, outline, icon or text).
- **Health data stays on the device** unless the person explicitly shares it.
- **No nagging copy.** No guilt, and no red badges for a missed day.
- **No YogaBase art or audio.** Its licensing is unclear. `check.sh` fails if any of it comes back, even renamed.
- **Credit what you use.** New third-party art or code needs its license and attribution in `NOTICE.md` and the in-app Credits screen.

## License

By contributing, you agree that your contributions are licensed under the [AGPL-3.0](LICENSE), the same as the rest of Limber.
