# java-pixel-art-editor

A Java desktop pixel art editor I built from November to December 2024. It includes drawing tools, save and load support, and an export feature that converts the canvas into a numeric tile map.

## Features

- Paint individual pixels with a color palette and swap between two selected colors.
- Use the eraser, fill, color picker, and rectangle tools.
- Toggle the grid and save or reload your drawing.
- Export the canvas to `MapExportFile.txt` as a grid of numeric tile values.

## How it works

| File | Role |
| --- | --- |
| [`Runner.java`](Runner.java) | Launches the application. |
| [`Screen.java`](Screen.java) | Contains the main editor logic, including canvas rendering, input handling, drawing tools, saving, loading, and map export. |
| [`Square.java`](Square.java) | Represents an individual pixel on the grid. |

## Run locally

With a Java Development Kit installed, open a terminal in the repository folder and run:

```bash
javac *.java
java Runner
```
