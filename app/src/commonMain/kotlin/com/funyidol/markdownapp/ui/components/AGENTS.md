# COMPONENTS

**app/src/commonMain/.../ui/components/** — 2 files, 1309 lines

## OVERVIEW

Core UI composables for the Markdown editor — split pane editing, sidebar navigation, and modal dialogs. This is the largest and most complex directory in the project.

## FILES

| File | Lines | Role |
|------|-------|------|
| `EditorAndPreview.kt` | 696 | Split pane: text editor (BasicTextField) + HTML preview + toolbar with stats, view mode toggle |
| `Sidebar.kt` | 613 | Collapsible sidebar with Folder Explorer (tree) + Headings Outline, file/folder CRUD dialogs |

## KEY PATTERNS

- **Editor**: `BasicTextField` with custom `MarkdownVisualTransformation` for syntax rendering; `TextFieldValue` for bidirectional sync with ViewModel
- **Preview**: `AnnotatedString` built via line-by-line analysis (`buildAnnotatedString`)
- **Sidebar state**: `NavigationRail` collapsed → `280.dp` expanded; uses `SidebarTab` enum for tab switching
- **File tree**: Recursive composable `FolderExplorer` — "load on expand" pattern via `expandedFolders` set
- **Responsive**: `isWideScreen` prop controls tab-based (mobile) vs split-pane (desktop) in EditorAndPreview
- **Dialogs**: `InputDialog` for create/rename/save — inlined in Sidebar.kt

## CONVENTIONS

- Card + Row + Column layout with Material 3 surface colors
- Dark/light theme via `MaterialTheme.colorScheme` — no hardcoded colors
- Long-press context menu via `combinedClickable` for file rename/delete
- `LazyColumn` for headings outline with click-to-scroll via `scrollToLine` flow

## NOTES

- Both files are approaching 700 lines — may benefit from splitting (dialogs out, markdown rendering out)
- `MarkdownVisualTransformation` is inline in `EditorAndPreview.kt` (referenced as a class defined in the same file)
- No unit tests exist for either component
