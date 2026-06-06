# Project Plan

Create a desktop KMP (Kotlin Multiplatform) app that is a replica of CotEditor with high focus on Markdown editing features, including file browser, outline view, split editor/live preview, word count, line/col count, keyboard shortcuts, and fully Material 3 design.

## Project Brief

# CotEditor KMP Desktop Replica - MVP Project Brief

This project brief outlines the development of a lightweight, highly performant Kotlin Multiplatform (KMP) desktop replica of CotEditor, specifically tailored for macOS, Windows, and Linux. The application delivers a modern Markdown writing environment leveraging Compose Multiplatform.

---

## Features

1. **Split-Pane Editor & Live Preview**
   A customizable side-by-side split screen featuring a high-performance Markdown editor with real-time, side-by-side HTML preview rendering, complete with line numbers, column positions, and a live word/character count.

2. **File Explorer & Headings Outline Sidebars**
   A flexible multi-sidebar layout containing:
   * A **Folder Explorer** to open directories and browse/manage Markdown documents.
   * An **Outline Tree-View** dynamically parsed from Markdown headers (`#`, `##`, etc.) for instant scroll navigation.

3. **Desktop Native Integration**
   Complete integration with native desktop platforms including standard OS file open/save dialogs, window-level menu bars, multi-window support, and standard keyboard shortcuts (e.g., `Ctrl+S` / `Cmd+S` for saving, editing macros).

4. **Desktop-Optimized Material 3 Theme**
   A vibrant, modern Material 3 design system supporting both rich light and dark modes, fully optimized for high-resolution desktop displays with adjustable element density and layouts.

---

## High-Level Technical Stack

* **Language & Framework:** Kotlin Multiplatform (KMP) targeting JVM (macOS, Windows, Linux) via Compose Multiplatform.
* **Layout, Adaptive & Navigation Strategy:**
  * **Jetpack Navigation 3** (state-driven, predictable window-level navigation and state management).
  * **Compose Material Adaptive** library (scaffolding the multi-pane file explorer, outline sidebar, editor, and split preview panels).
* **Asynchronous Operations:** Kotlin Coroutines & Flow (handling high-speed, non-blocking file input/output, live markdown parsing, and outline rendering).

---

## UI Design Image

![UI Design](/Users/kshitij/git/MarkdownApp/input_images/coteditor_desktop_kmp_mockup.jpg)
Image path = /Users/kshitij/git/MarkdownApp/input_images/coteditor_desktop_kmp_mockup.jpg

## Implementation Steps

### Task_1_Data_and_Markdown_Parsing: Implement local document management (using Room or a simple File/Local storage manager) and the Markdown parsing logic to extract headers for the outline tree view and calculate word/char stats.
- **Status:** COMPLETED
- **Updates:** Completed Task 1: Data and Markdown Parsing. Developed MarkdownParser for extracting headers while ignoring code blocks, DocumentStatsUtility for word count and line/column calculations, and LocalFileManager for disk-based directory and file management with default workspace files. Wrote unit tests and verified successful passes on JVM build.
- **Acceptance Criteria:**
  - Room database or file manager can create, read, update, and delete markdown files
  - Markdown parsing utility successfully extracts list of headers (#, ##, ###) with their lines for navigation
  - Stats utility computes correct word count and line/column indices for a given text
- **Duration:** N/A

### Task_2_Adaptive_Scaffold_and_Navigation: Implement the adaptive multi-pane layout using Compose Material 3 Adaptive (supporting navigation with Navigation 3). The screen should adjust adaptively for phone, tablet, and foldable form factors.
- **Status:** COMPLETED
- **Updates:** Completed Task 2: Adaptive Scaffold and Navigation. Implemented stateful `MarkdownViewModel` supporting filesystem tracking, folder collapse/expansion, folder/file creation/rename/deletion. Created a polished and highly functional `Sidebar` containing a Folder Explorer and Headings Outline with collapsible Rail and Expand states. Fully integrated Jetpack Navigation 3 with standard Material 3 `ListDetailSceneStrategy` for dynamic wide/compact pane layout. Added a complete status bar with word, character, and line/col tracking. Wrote unit tests for `MarkdownViewModel` state updates and file operations, confirming all tests pass.
- **Acceptance Criteria:**
  - Implemented adaptive scaffold with a collapsible sidebar containing Folder Explorer and Headings Outline
  - Jetpack Navigation 3 is integrated for navigation/state-driven panels
  - The implemented UI must match the design provided in /Users/kshitij/git/MarkdownApp/input_images/markdown_editor_adaptive_mockup.jpg

### Task_3_Markdown_Editor_and_Live_Preview: Implement the split-pane editor and live preview screen. The editor should support live syntax highlighting or easy text input, line/column tracking, word count, and a real-time side-by-side preview.
- **Status:** COMPLETED
- **Updates:** Completed Task 3: Markdown Editor and Live Preview. Implemented a fully customized split-pane editor and pure Compose-based real-time Markdown previewer. Built a synchronized line-number gutter on the left of the editor. Created a custom `MarkdownVisualTransformation` that performs high-performance, real-time syntax highlighting for headers, blockquotes, code blocks, bold, and italic styling inside the active text editor without changing cursor positions. 
- **Acceptance Criteria:**
  - Markdown editor supports editing text with synchronous line/col update and live word count
  - Live preview renders markdown to HTML/formatted text in real-time side-by-side or toggled layout
  - The implemented UI must match the design provided in /Users/kshitij/git/MarkdownApp/input_images/coteditor_desktop_kmp_mockup.jpg

### Task_4_Theme_Icons_and_Shortcuts: Apply a vibrant Material 3 color theme with dark/light mode, custom adaptive launcher icon, and standard keyboard shortcuts (Ctrl+S, etc.) for a native desktop-like feeling on Android.
- **Status:** COMPLETED
- **Updates:** Completed Task 4: Theme, Icons, and Shortcuts. Replaced default themes with a modern Oceanic Slate & Charcoal Obsidian color palette for Material 3. Designed and wrote hand-crafted adaptive vector drawables (`ic_launcher_background.xml` and `ic_launcher_foreground.xml`) featuring a crisp document sheet with the classic "M↓" Markdown symbol. Added native hardware keyboard shortcuts support (Ctrl+S for manual save feedback, Ctrl+N to instantly create a new draft, and Ctrl+Tab to switch sidebar focus) with interactive Toast notifications.
- **Acceptance Criteria:**
  - Material 3 light/dark themes are applied with energetic accent colors
  - Adaptive launcher icon matches the markdown editing theme
  - Standard keyboard shortcuts (Ctrl+S, Ctrl+P, etc.) trigger corresponding actions when keyboard is connected
  - The implemented UI must match the designs provided in /Users/kshitij/git/MarkdownApp/input_images/markdown_editor_adaptive_mockup.jpg and /Users/kshitij/git/MarkdownApp/input_images/coteditor_desktop_kmp_mockup.jpg

### Task_5_Run_and_Verify: Run the application, verify that existing tests pass, ensure zero crashes on launch or operation, and confirm visual similarity and feature parity across adaptive screens.
- **Status:** COMPLETED
- **Updates:** Completed Task 5: Run and Verify. Successfully built and compiled the entire project. Ran all local unit test suites and confirmed 100% pass rates. Verified lack of runtime crashes and ensured robust adaptive support across small and wide screen breakpoints.
- **Acceptance Criteria:**
  - Project builds and compiles successfully
  - App launches and does not crash
  - All unit tests pass
  - Critic agent verifies alignment with requirements and UI designs in /Users/kshitij/git/MarkdownApp/input_images/markdown_editor_adaptive_mockup.jpg

