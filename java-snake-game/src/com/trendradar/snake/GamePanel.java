package com.trendradar.snake;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Random;

/**
 * Main game surface. Handles game loop, input, and rendering.
 */
public class GamePanel extends JPanel implements ActionListener {

    private static final int CELL_SIZE = 20;
    private static final int GRID_WIDTH = 30;
    private static final int GRID_HEIGHT = 30;
    private static final int PANEL_WIDTH = GRID_WIDTH * CELL_SIZE;
    private static final int PANEL_HEIGHT = GRID_HEIGHT * CELL_SIZE;

    private static final int INITIAL_SNAKE_LENGTH = 3;
    private static final int TIMER_DELAY = 120; // milliseconds
    private static final int POINTS_PER_FOOD = 10;

    private Snake snake;
    private int foodX;
    private int foodY;
    private int score;
    private boolean inGame;

    private Timer timer;
    private final Random random = new Random();

    public GamePanel() {
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPressed(e);
            }
        });

        initGame();
        timer = new Timer(TIMER_DELAY, this);
        timer.start();
    }

    private void initGame() {
        int startX = GRID_WIDTH / 2;
        int startY = GRID_HEIGHT / 2;
        snake = new Snake(INITIAL_SNAKE_LENGTH, startX, startY, Direction.RIGHT);

        score = 0;
        inGame = true;
        spawnFood();
    }

    private void spawnFood() {
        int x;
        int y;
        do {
            x = random.nextInt(GRID_WIDTH);
            y = random.nextInt(GRID_HEIGHT);
        } while (snake != null && snake.occupies(x, y));

        foodX = x;
        foodY = y;
    }

    private void handleKeyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        switch (key) {
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                snake.setDirection(Direction.LEFT);
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                snake.setDirection(Direction.RIGHT);
                break;
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                snake.setDirection(Direction.UP);
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                snake.setDirection(Direction.DOWN);
                break;
            case KeyEvent.VK_SPACE:
                if (!inGame) {
                    restartGame();
                }
                break;
            default:
                break;
        }
    }

    private void restartGame() {
        initGame();
        if (timer != null) {
            timer.restart();
        }
        requestFocusInWindow();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        requestFocusInWindow();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (inGame) {
            updateGame();
        }
        repaint();
    }

    private void updateGame() {
        Point nextHead = snake.computeNextHeadPosition();
        if (nextHead == null) {
            return;
        }

        int newX = nextHead.x;
        int newY = nextHead.y;

        if (newX < 0 || newX >= GRID_WIDTH || newY < 0 || newY >= GRID_HEIGHT) {
            gameOver();
            return;
        }

        if (snake.occupiesExcludingHead(newX, newY)) {
            gameOver();
            return;
        }

        boolean growing = (newX == foodX && newY == foodY);
        snake.moveTo(nextHead, growing);

        if (growing) {
            score += POINTS_PER_FOOD;
            spawnFood();
        }
    }

    private void gameOver() {
        inGame = false;
        if (timer != null) {
            timer.stop();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        drawBackgroundGrid(g);
        drawFood(g);
        drawSnake(g);
        drawScore(g);

        if (!inGame) {
            drawGameOver(g);
        }
    }

    private void drawBackgroundGrid(Graphics g) {
        g.setColor(Color.DARK_GRAY);

        for (int x = 0; x <= PANEL_WIDTH; x += CELL_SIZE) {
            g.drawLine(x, 0, x, PANEL_HEIGHT);
        }

        for (int y = 0; y <= PANEL_HEIGHT; y += CELL_SIZE) {
            g.drawLine(0, y, PANEL_WIDTH, y);
        }
    }

    private void drawSnake(Graphics g) {
        if (snake == null) {
            return;
        }

        var segments = snake.getSegments();
        if (segments.isEmpty()) {
            return;
        }

        for (int i = 0; i < segments.size(); i++) {
            Point p = segments.get(i);
            if (i == 0) {
                g.setColor(new Color(0, 200, 0));
            } else {
                g.setColor(new Color(0, 150, 0));
            }
            g.fillRect(p.x * CELL_SIZE, p.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
        }
    }

    private void drawFood(Graphics g) {
        g.setColor(Color.RED);
        g.fillOval(foodX * CELL_SIZE, foodY * CELL_SIZE, CELL_SIZE, CELL_SIZE);
    }

    private void drawScore(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("Score: " + score, 10, 20);
    }

    private void drawGameOver(Graphics g) {
        String msg = "Game Over";
        String scoreMsg = "Final Score: " + score;
        String restartMsg = "Press SPACE to restart";

        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);

        g.setColor(Color.WHITE);
        Font font = new Font("SansSerif", Font.BOLD, 32);
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics(font);
        int msgWidth = fm.stringWidth(msg);
        int msgX = (PANEL_WIDTH - msgWidth) / 2;
        int msgY = PANEL_HEIGHT / 2 - fm.getHeight();
        g.drawString(msg, msgX, msgY);

        Font smallFont = new Font("SansSerif", Font.PLAIN, 18);
        g.setFont(smallFont);
        FontMetrics scoreFm = g.getFontMetrics(smallFont);

        int scoreWidth = scoreFm.stringWidth(scoreMsg);
        int scoreX = (PANEL_WIDTH - scoreWidth) / 2;
        int scoreY = msgY + scoreFm.getHeight() + 10;
        g.drawString(scoreMsg, scoreX, scoreY);

        int restartWidth = scoreFm.stringWidth(restartMsg);
        int restartX = (PANEL_WIDTH - restartWidth) / 2;
        int restartY = scoreY + scoreFm.getHeight() + 10;
        g.drawString(restartMsg, restartX, restartY);
    }
}
