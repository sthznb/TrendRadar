# Java Snake Game (Swing)

This folder contains a simple Snake game implemented in Java (JDK 21) using Swing.

## Requirements

- JDK 21 or later
- Optional: VS Code with the Java extensions installed

## How to compile and run with `javac`

From the repository root:

```bash
cd java-snake-game

# Compile all sources to the `out` directory
javac --release 21 -d out $(find src -name "*.java")

# Run the game
java -cp out com.trendradar.snake.SnakeGame
```

A 600x600 window will open. Use the arrow keys (or WASD) to control the snake.

- Eat the red food to grow and gain points (+10 each).
- Hitting the wall or your own body ends the game.
- After game over, press the **Space** bar to restart.

## VS Code

When this repository is opened in VS Code with the Java extension installed, you can use the provided launch configuration named **"Snake Game"** to start the game directly.
