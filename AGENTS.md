# Working with the M3 Expressive Starter Template as an AI agent

This is a minimal Android starter template built with Kotlin, Jetpack Compose, Hilt, and Material 3 Expressive (M3E). It follows Material 3 design guidelines closely.

## Dependency Lock

Use only libraries declared in `gradle/libs.versions.toml`. Never add a new dependency that overlaps one already on the list.

- JSON: `kotlinx.serialization` (never Gson for new code)
- Dates and times: `java.time` — **core library desugaring is enabled, minSdk 26**, so all of it is available. Never use `SimpleDateFormat`, `Calendar`, or manual millisecond arithmetic.

## Anti-Slop M3E Rules (Zero Tolerance)

The following are **STRICTLY FORBIDDEN** anywhere in this codebase:

- ❌ **No gradients** — do not use `Brush.linearGradient`/`verticalGradient`/etc. as a background or surface fill unless explicitly instructed, and never as a substitute for a real Material 3 surface color.
- ❌ **No glassmorphism** — no blurred, frosted, or semi-transparent "milky" backgrounds (`Modifier.blur` on backgrounds, translucent overlay panels).
- ❌ **No fake drop shadows / glow effects** — do not hand-roll `shadow()` glows or neon box-shadow equivalents. Use Material 3's built-in elevation/tonal-elevation system only.
- ❌ **No colored borders around cards** — card/container borders must be neutral (`MaterialTheme.colorScheme.outline`/`outlineVariant`), never a primary/accent-colored stroke used as decoration.
- ❌ **No arbitrary hex codes** — never write `Color(0xFF...)` inline. All colors must come from `MaterialTheme.colorScheme` (or the app's defined color scheme source). If a needed color doesn't exist yet, add it to the theme definition, don't inline it at the call site.

If you find yourself about to reach for any of the above because "it looks nice," stop — it is not the app's design language and it will be reverted.

## Bytecode Verification

Before using alpha M3 Expressive APIs, verify exact method signatures using `javap` against `.aar` files in `~/.gradle/caches`:

```bash
# locate the artifact (group/artifact/version are directories)
find ~/.gradle/caches/modules-2/files-2.1/androidx.compose.material3 -name '*.aar'

# does the API exist at all?
unzip -p <path>/material3.aar classes.jar > /tmp/c.jar
unzip -l /tmp/c.jar | grep -i carousel

# what is its exact signature?
javap -classpath /tmp/c.jar androidx.compose.material3.MotionScheme
```

Several versions of a library can sit in the cache at once. Confirm which one actually resolves with `./gradlew :app:dependencies` before trusting what you found. Check the official docs for the recommended pattern — an API existing is not the same as it being the right one.

## Performance Discipline

Frame discipline and battery life are non-negotiable.

### Frame Discipline — Nothing Animates That the User Cannot See

1. **The invisible-animation rule.** EVERY continuous animation MUST be gated on its own layer's visibility and pause when the layer is hidden. Gate on anchor state (e.g. `state.isExpanded`) or a `derivedStateOf` over the fraction — never read a raw animated fraction in composition.
2. **Per-frame values are read in the layout/draw phase, never in composition.** Pass animated values as lambdas consumed inside `Modifier.layout`/`graphicsLayer`/`drawBehind` so dragging never recomposes the tree. For booleans derived from a fraction, use `derivedStateOf` so recomposition happens only on the flip.
3. **Audit list for continuous work.** When adding or reviewing UI, search the affected tree for: `withFrameMillis`/`withFrameNanos` loops, `rememberInfiniteTransition`, `basicMarquee`, `animate*AsState` whose target changes on a timer, wavy/squiggly/indeterminate indicators, and polling `LaunchedEffect`s with short `delay`s. Each one needs an explicit answer to: "what stops this when its layer is hidden, when playback is paused, and when the screen is off?"

### Work Economy — Network, CPU, and ViewModel Scope

4. **One fetch per cause.** Every network call must be traceable to exactly one triggering event, deduped by id where re-triggering is possible.
5. **ViewModel scoping is a performance decision.** New ViewModels must not fire network floods from `init` at all — load lazily, cache, and refresh on staleness.
6. **Flow lifecycle:** `stateIn(WhileSubscribed(5_000))` on UI-facing flows is load-bearing — subscription count gates work to actual UI visibility. Never switch to `Eagerly`/`Lazily` for convenience, and never add hot collectors that outlive their surface.

### Proof — No Performance Claims Without Evidence

7. Never describe a change as faster, lighter, or cooler based on reasoning alone. State exactly what was measured or verified (frame counts, load times from logs, fetch counts, benchmark output) and what was not.
