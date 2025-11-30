# Wordle (Java Swing)

A lightweight desktop Wordle clone built with Java 21 and Swing.
Guess the 5-letter word in six tries, get green/yellow/gray tile feedback, use the on-screen or physical keyboard, and track your stats across games.

## How to Clone the Project?
Open a terminal (PowerShell, Git Bash, macOS Terminal, etc.) and run:

```bash
git clone https://github.com/pdlbbek/wordle-project.git
cd wordle-project
```
This places the project into a folder named `wordle-project`.

## Requirements
The project uses Gradle’s toolchain, so you do not need to manually install Java 21.

Gradle will automatically download and use Java 21 when running the project.

## How to Run (Windows/macOS/Linux)?
### Using Git Bash or PowerShell or Terminal
From the project root:
```bash
chmod +x gradlew
./gradlew run
```
Gradle will download Java 21 (if missing) and launch the Wordle UI.

## Features

- Full Wordle gameplay (6 guesses, 5-letter words)  
- Tile colors for correctness  
- On-screen + physical keyboard  
- Stats: wins, streaks, win rate, total games  
- Restart + Reset Stats  
- Word lists from resources  
- Stats saved locally to `wordle-stats.json`

