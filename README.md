# D&D 5e Spell Lookup (JavaFX)

A JavaFX desktop application built with Java 21, Gson, and FXML that fetches 2014 D&D 5e spell data from the [D&D 5e API](https://www.dnd5eapi.co/api/2014/spells/) and displays spell attributes, scaling notes, and descriptions in a dark slate/obsidian interface.

## Features

- **2014 Spell API Integration & Redirect Handling:** Queries `https://www.dnd5eapi.co/api/2014/spells/` using `HttpClient` configured with `HttpClient.Redirect.NORMAL`, explicit HTTP status handling (`200` and `404`), and asynchronous background requests (`sendAsync`) with UI updates marshaled via `Platform.runLater`.
- **Gson JSON Deserialization:** Maps spell payloads into `Spell` and its supporting model classes (`Damage[]`, `DamageType`, `DC`, `DCType`, `AOE`, `School`, `SpellClass[]`, and `Subclass[]`).
- **Dark Arcane JavaFX Theme:** Combines `SpellsGUI.fxml`, `style.css`, and `DnD_Logo_Image.png` to style the layout with gold spell titles, crimson action buttons, high-contrast stat cards (`School`, `Level`, `Casting Time`, `Components`, `Range`, and `Duration`), and a dark scrollable description panel.
- **Search & Formatting Support:** Automatically loads a default spell on startup, supports searching by clicking **Find Spell** or pressing **Enter**, normalizes spell names into API slugs, and formats concentration flags, material components, and **At Higher Levels** text.

## Project Structure

```text
DnD_App-javafx/
├── bin/                        # Compiled classes and copied resources (generated)
├── libs/
│   └── gson-2.13.2.jar
├── src/
│   └── main/
│       ├── java/
│       │   ├── AOE.java
│       │   ├── Damage.java
│       │   ├── DamageType.java
│       │   ├── DC.java
│       │   ├── DCType.java
│       │   ├── DnDInterface.java
│       │   ├── School.java
│       │   ├── Spell.java
│       │   ├── SpellClass.java
│       │   ├── SpellsGUIController.java
│       │   ├── Subclass.java
│       │   └── TestApiJsonParsing.java
│       └── resources/
│           ├── DnD_Logo_Image.png
│           ├── SpellsGUI.fxml
│           └── style.css
└── README.md
```

## Prerequisites
- JDK 21 (e.g., Eclipse Temurin JDK 21)
- JavaFX SDK 21 extracted locally (for example, `C:\Users\<username>\Downloads\javafx-sdk-21.x.x\lib`)
- Gson 2.13.2 located at libs\gson-2.13.2.jar

## Build and Run via PowerShell

Open PowerShell in the project root (`C:\Users\<username>\Documents\GitHub\DnD_App-javafx)` and replace `<JAVAFX_LIB_PATH>` with the path to your extracted JavaFX lib folder.
### 1. Verify API & JSON Parsing
```PowerShell
javac -d bin -cp ".\libs\*" src\main\java\*.java
java -cp "bin;.\libs\*" TestApiJsonParsing
```

### 2. Build and Launch DnDInterface
```PowerShell
Remove-Item ".\bin\*" -Recurse -Force -ErrorAction SilentlyContinue
javac -d bin --module-path "<JAVAFX_LIB_PATH>" --add-modules javafx.controls,javafx.fxml -cp ".\libs\*" src\main\java\*.java
Copy-Item "src\main\resources\*" -Destination "bin" -Force
java --module-path "<JAVAFX_LIB_PATH>" --add-modules javafx.controls,javafx.fxml -cp "bin;.\libs\*" DnDInterface
```
### Troubleshooting
- Module not found (`javafx.controls` / `javafx.fxml`): Confirm `--module-path` points directly to the JavaFX SDK `lib` directory containing the `.jar` files rather than an unextracted `.zip` or parent folder.
- Stale UI or missing styles after edits: Re-run `Copy-Item "src\main\resources\*" -Destination "bin" -Force` (or clear bin first) so updated `.fxml`, `.css`, and image assets are copied into `bin`.
- Spell not found: Check spelling or try another 2014 SRD spell name such as `fireball`, `acid arrow`, `shield`, `misty step`, or `detect magic`.