package com.trendradar.snake;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Entry point for the Snake game.
 */
public class SnakeGame {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SnakeGame::createAndShowGui);
    }

    private static void createAndShowGui() {
        JFrame frame = new JFrame("Snake Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        GamePanel gamePanel = new GamePanel();
        frame.add(gamePanel);
        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
