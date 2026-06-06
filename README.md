# CotEditor KMP Desktop Replica

A lightweight, high-performance Kotlin Multiplatform (KMP) and Compose Multiplatform replica of CotEditor, specifically designed for macOS, Windows, Linux, and Android. The application delivers a modern Markdown writing environment with real-time preview, folder browsing, dynamic heading outline navigation, and custom Material 3 design.

---

## Technical Stack Overview

- **Language & Core Framework:** Kotlin Multiplatform (KMP) with Compose Multiplatform.
- **Adaptive Layout:** Compose Material 3 Adaptive library for flexible multi-pane layout configurations.
- **State & Navigation:** Jetpack Navigation 3 for modern, robust state-driven navigation and screen orchestration.
- **Asynchronous Flow:** Kotlin Coroutines & Flow for lightning-fast, non-blocking disk operations and on-the-fly markdown parsing.

---

## Prerequisites for macOS & Desktop Builds

To build and run the macOS native/desktop application, ensure your development machine has the following tools installed:

1. **Operating System:** macOS Sonoma (14.0) or later is recommended.
2. **Java Development Kit (JDK):** JDK 17 or higher (such as Azul Zulu JDK 17). Ensure `JAVA_HOME` is correctly set up.
3. **Xcode & Command Line Tools:** Required for compiling native macOS binaries via Kotlin/Native.
   ```bash
   xcode-select --install
   ```
4. **Build System:** Gradle (automatically managed via the bundled `./gradlew` wrapper).

---

## Running the macOS Desktop Application

Depending on your distribution and compilation needs, Compose Multiplatform offers two primary methods to launch the macOS native and desktop versions:

### Method 1: JVM-Based Desktop Run (Highly Optimized & Recommended for Development)

For rapid iteration during local development, use the JVM-based Compose Multiplatform desktop target. This compiles and launches the desktop app instantly:

```bash
# Standard JVM Desktop Run command
./gradlew run
```

*Note: If your project uses a multi-module structure where the desktop target resides in a `:desktop` or `:composeApp` subproject, specify the target explicitly:*
```bash
./gradlew :composeApp:run
# OR
./gradlew :desktop:run
```

---

### Method 2: Launching the Package / Native macOS App (`.app` or `.dmg`)

To experience CotEditor as a native macOS application bundle (`.app` or `.dmg`) integrated into your system, package it using the Compose Gradle Plugin:

#### Step 1: Package the App Distribution
Generate the native macOS app bundle for your current system architecture (Intel or Apple Silicon):

```bash
# Package standard app distribution
./gradlew packageDistributionForCurrentOS
```

#### Step 2: Locate and Run the Native App
Once the packaging task completes successfully, you can find the compiled macOS native binary under the `build` directory:

- **Path to App Bundle:** `build/compose/binaries/main/app/`
- **Path to Installer DMG:** `build/compose/binaries/main/dmg/`

To launch the native app directly from the terminal:
```bash
open build/compose/binaries/main/app/MarkdownApp.app
```
Alternatively, double-click the `.dmg` inside Finder to install it to your `/Applications` directory.

---

### Method 3: Kotlin/Native macOS App (Strict Native Output)

If your project is configured with a strict Kotlin/Native target (`macosX64` for Intel or `macosArm64` for Apple Silicon):

```bash
# For Apple Silicon (M1/M2/M3/M4 Macs)
./gradlew runDebugExecutableMacosArm64

# For Intel Macs
./gradlew runDebugExecutableMacosX64
```

These commands build a native mach-O binary directly with zero JVM overhead, launching it on your macOS desktop.

---

## Running on Android

To run the companion adaptive Android application:

1. Connect an Android device or start an emulator.
2. Compile and install the application using Gradle:
   ```bash
   ./gradlew :app:installDebug
   ```
3. Alternatively, open the project in Android Studio and run the `:app` configuration.

---

## Key Features & Shortcuts

- **Split-Pane Editor & Live Preview:** Real-time side-by-side editing with live preview synchronization, Markdown style-injection, and word count tracking.
- **Dynamic Header Outline Navigation:** Instant parsed outlines using `#`, `##`, `###` headings for quick scroll jumping.
- **Folder Explorer:** Effortless directory tree view for organizing markdown documents.
- **Hardware Keyboard Shortcuts:**
  - `Cmd + S` / `Ctrl + S`: Save active document.
  - `Cmd + N` / `Ctrl + N`: Instantly generate a new scratch draft.
  - `Cmd + Tab` / `Ctrl + Tab`: Toggle focus/active sidebar panels (Explorer / Headings).
