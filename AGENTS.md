# PROJECT KNOWLEDGE BASE

**Kotlin Multiplatform (Compose Multiplatform) Markdown Editor**

## OVERVIEW

CotEditor KMP Replica — lightweight Markdown writing environment targeting Desktop (macOS/Win/Linux) and Android. Built with Compose Multiplatform 1.10.0 + Material 3.

## STRUCTURE

```
./
├── app/                    # Single module (KMP: android + desktop)
│   └── src/
│       ├── commonMain/     # Shared code: ui, data, utils
│       ├── androidMain/    # Android entry (MainActivity)
│       └── desktopMain/    # Desktop entry (Main.kt)
├── gradle/                 # Wrapper + version catalog
├── build.gradle.kts        # Root plugin declarations
└── settings.gradle.kts     # rootProject.name="MarkdownApp", include(":app")
```

## WHERE TO LOOK

| Task | Location | Notes |
|------|----------|-------|
| App entry points | `desktopMain/` → `Main.kt`, `androidMain/` → `MainActivity.kt` | Desktop uses `application {}` block; Android uses `ComponentActivity` + Nav3 |
| ViewModel / State | `commonMain/.../ui/MarkdownViewModel.kt` | All app state, file ops, cursor tracking |
| Editor + Preview | `commonMain/.../ui/components/EditorAndPreview.kt` | 696 lines — split pane editor, markdown rendering, toolbar |
| Sidebar + Outline | `commonMain/.../ui/components/Sidebar.kt` | 613 lines — folder tree, headings outline, dialogs |
| Theme | `commonMain/.../ui/theme/` | Ocean-themed light/dark palettes, Material 3 scheme |
| File I/O | `commonMain/.../data/LocalFileManager.kt` | Workspace init, read/write CRUD |
| Markdown parsing | `commonMain/.../utils/MarkdownParser.kt` | Header extraction (ignores code blocks) |
| Document stats | `commonMain/.../utils/DocumentStatsUtility.kt` | Word/char count, line/column calc |
| Build config | `app/build.gradle.kts` | KMP targets (android + desktop/jvm), Compose deps |
| Dependencies | `gradle/libs.versions.toml` | Version catalog |

## CONVENTIONS

- **Package**: `com.funyidol.markdownapp` — single module
- **Platform split**: `commonMain/` for shared, `androidMain/` + `desktopMain/` for platform-specific
- **State management**: `MarkdownViewModel` (AndroidX Lifecycle ViewModel) with Compose `mutableStateOf`
- **File I/O**: Synchronous `java.io.File` operations (wrapped in `LocalFileManager`)
- **UI**: Compose Material 3 with custom `Ocean` color scheme, `Typography` default
- **Keyboard shortcuts**: Ctrl/Cmd+S (save), Ctrl/Cmd+N (new), Ctrl/Cmd+Tab (toggle sidebar tab)
- **Android navigation**: Jetpack Navigation 3 `ListDetailSceneStrategy` for adaptive layout

## ANTI-PATTERNS (THIS PROJECT)

None currently documented.

## COMMANDS

```bash
# Run desktop (JVM)
./gradlew run

# Package native macOS app
./gradlew packageDistributionForCurrentOS

# Build Android
./gradlew assembleDebug
```

## NOTES

- No CI/CD pipeline or test infrastructure exists yet
- Desktop entry uses JVM target 17, Android uses JVM target 11
- No dependency injection framework (manual `remember` + `viewModel()`)
- Markdown rendering done via custom `VisualTransformation` — not a full MD renderer library
