# Starfield Traits

Starting a new character or heading into New Game Plus? Roll three compatible traits from Starfield's 17 base-game options, then choose them in the game. The app runs offline and leaves your saves untouched.

**[Download Starfield Traits v1.0 for Windows x64 (ZIP, 27.8 MB)](https://github.com/AlVasquez88/StarfieldTraits/releases/download/v1.0/StarfieldTraits-1.0-Windows-x64.zip)**

Java is included. You can run the app without installing anything.

![Starfield Traits showing the full catalog on the left and a roll of Extrovert, Kid Stuff, and Terra Firma on the right](docs/starfield-traits.png)

## Run on Windows

1. Download the ZIP above. Right-click it in File Explorer and choose **Extract All**.
2. Open the extracted **Starfield Traits** folder and double-click **Starfield Traits.exe**. Keep the **app** and **runtime** folders beside the executable.
3. Check **Your Traits** for your first roll. Click **Roll Traits** for another trio or **Undo** to go back.
4. Select the three matching names on Starfield's trait selection screen. Keep the app open until you're done, since closing it clears your roll history.

For a desktop shortcut, right-click **Starfield Traits.exe** and choose **Send to > Desktop (create shortcut)**. On Windows 11, choose **Show more options** first if needed.

## Build from source

Open this folder in IntelliJ IDEA, select a JDK 17 or newer as the project SDK, and run **Starfield Traits**. Alternatively, run these commands from the repository root in PowerShell.

~~~powershell
javac --release 17 -d build/classes src/TraitDeck.java
java -cp build/classes TraitDeck
~~~

### Package for Windows

After compiling above, use a Windows JDK with jpackage (tested with JDK 21). Use an empty output directory for each build.

~~~powershell
New-Item -ItemType Directory -Force build/input
jar --create --file build/input/TraitDeck.jar --main-class TraitDeck -C build/classes .
jpackage --type app-image --name "Starfield Traits" --input build/input --main-jar TraitDeck.jar --dest build/dist --add-modules java.desktop --icon orbit.ico
~~~

Keep the generated folder together. Create a shortcut to **Starfield Traits.exe** inside it.

## How rolls work

The generator shuffles all 564 compatible trios into a stack and pops one per roll. A trio can include at most one trait from each group (social, faction, faith and habitat). A second stack stores previous rolls for Undo. Closing the app clears both stacks.

Unofficial fan project. No game files are included.
