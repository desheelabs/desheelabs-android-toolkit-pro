# DesheeLabs Android Toolkit Pro
Version 0.1.0 · Developer: DesheeLabs · Plugin ID: com.desheelabs.androidtoolkit

A free offline Android-development template generator for IntelliJ Platform IDEs.
The plugin itself has no advertising, accounts, analytics, license activation or network calls.
It adds a right-side tool window called **DesheeLabs Android Toolkit**.

## Install the binary ZIP
1. Android Studio: Help > About. Check that the underlying IDE build starts with AI-243 or later.
2. Settings > Plugins > gear icon > Install Plugin from Disk.
3. Select the binary plugin ZIP, not the source ZIP. Restart if prompted.
4. Open a project and select View > Tool Windows > DesheeLabs Android Toolkit.
5. Search or select a category and template. Edit the package and class name.
6. Copy, insert at the active text editor's caret, or save a new file. Saving never overwrites an existing file.
7. Review the generated code, merge snippets into appropriate files, and configure the listed project dependencies.

Templates: Kotlin class, Java class, Compose Activity, Compose counter screen, Compose navigation,
StateFlow ViewModel, repository interface, Room database/DAO/entity, Retrofit API, Hilt application,
Hilt module, XML layout, English/Hindi strings, manifest network/notification snippets,
runtime notification request, Gradle build types, AdMob test banner, Play Billing connection.

Templates are starting points, not complete application features. Advertising and billing snippets
require the respective SDK and your own integration; the plugin itself does not show ads or process payments.

## Build from source
Use JDK 21 and an internet connection for Gradle/IDE dependency downloads. Open this folder
as a Gradle project in IntelliJ IDEA (recommended) or Android Studio. Windows terminal:
```powershell
.\gradlew.bat buildPlugin smokeTest panelSmokeTest
```
macOS/Linux:
```sh
./gradlew buildPlugin smokeTest panelSmokeTest
```
The Gradle distribution is written to build/distributions/. You can also compile against
an installed Android Studio/IDE by supplying its installation directory:
```powershell
.\gradlew.bat buildPlugin "-PlocalIdePath=C:\Program Files\Android\Android Studio"
```
For a development IDE sandbox, run gradlew runIde. Use JetBrains Plugin Verifier before
publishing to check supported IDE versions.

## Release verification
- Java plugin classes compiled against official JetBrains IntelliJ Platform 243.21565.193 module JARs (Java 21).
- All 20 templates passed substitution and identifier validation checks.
- Headless Swing tests passed initialization, search, live preview, validation and empty state.
- Binary manually assembled in standard plugin ZIP layout; IDE libraries are not included.
- Full Android Studio installation, editor interactions, Gradle buildPlugin and Marketplace Plugin Verifier
  have not been run in the build environment. Test the binary on your actual IDE before uploading.
- Declared compatibility begins at platform baseline 243. Later releases are not runtime-certified.

## Privacy
The plugin generates text locally. It does not transmit project content or collect analytics.
Clipboard, active-editor and file operations happen only when requested by the user.

## License
DesheeLabs Android Toolkit Pro is available under the MIT License; see LICENSE.
Source repository: https://github.com/desheelabs/desheelabs-android-toolkit-pro
The included Gradle wrapper and its scripts remain under their respective upstream licenses.
Android SDKs, IDE APIs, and other dependencies referenced by starter templates have their own license terms.
