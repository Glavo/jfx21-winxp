# JavaFX 21 for Windows XP SP3 x86

Extract the entire directory. Run these commands from its root in Command Prompt.
The bundled 32-bit JDK and JavaFX DLLs can be used without a system-wide installation.

```bat
jdk\bin\java.exe --module-path lib --list-modules | findstr /B javafx.
jdk\bin\java.exe --module-path lib --add-modules javafx.controls,javafx.fxml,javafx.swing -jar "C:\path\to\application.jar"
```

The SDK includes Base, Graphics, Controls, FXML, Swing and the SWT bridge.
SWT applications also need their own XP-compatible 32-bit SWT library.
Web and Media are outside this distribution. Chinese text requires a font
with Chinese glyphs, such as SimSun from Windows East Asian language support.
To select software rendering, add `-Dprism.order=sw` before `--module-path`.

The bundled runtime is [win-games.uk OpenJDK 21.0.11 for XP, x86](https://github.com/Win-DVD/openjdk-jdk21u-vista/releases/tag/21.0.11-ga-xp).
JavaFX licenses are in `legal` and the JDK licenses are in `jdk\legal`.
