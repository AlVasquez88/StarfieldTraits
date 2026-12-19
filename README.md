# Starfield Traits

A Java Swing companion for a new Starfield character or New Game Plus. Roll three compatible traits from the 17 base-game choices. The catalog highlights your picks. Use Undo to revisit a previous roll. The app runs offline and leaves your saves untouched.

## Run

Open this folder in IntelliJ IDEA, select a JDK 17 or newer as the project SDK, and run **Starfield Traits**. Alternatively, run these commands from the repository root in PowerShell.

~~~powershell
javac --release 17 -d build/classes src/TraitDeck.java
java -cp build/classes TraitDeck
~~~

## Package for Windows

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
