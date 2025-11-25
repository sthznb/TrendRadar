package com.trendradar.snake;

import java.awt.Point;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

/**
 * Simple model class that encapsulates the snake body and direction.
 * Game board rules such as walls and food are handled by the game panel.
 */
public class Snake {

    private final Deque<Point> body = new LinkedList<>();
    private Direction currentDirection;
    private Direction nextDirection;

    public Snake(int initialLength, int startX, int startY, Direction initialDirection) {
        reset(initialLength, startX, startY, initialDirection);
    }

    public void reset(int initialLength, int startX, int startY, Direction initialDirection) {
        body.clear();
        currentDirection = initialDirection;
        nextDirection = initialDirection;

        for (int i = initialLength - 1; i >= 0; i--) {
            int x = startX - i * initialDirection.dx();
            int y = startY - i * initialDirection.dy();
            body.addLast(new Point(x, y));
        }
    }

    public List<Point> getSegments() {
        return List.copyOf(body);
    }

    public Point getHead() {
        return body.peekFirst();
    }

    public Direction getCurrentDirection() {
        return currentDirection;
    }

    public void setDirection(Direction newDirection) {
        if (newDirection == null) {
            return;
        }
        if (!newDirection.isOpposite(currentDirection) && newDirection != currentDirection) {
            nextDirection = newDirection;
        }
    }

    public Point computeNextHeadPosition() {
        Point head = getHead();
        if (head == null) {
            return null;
        }
        return new Point(head.x + nextDirection.dx(), head.y + nextDirection.dy());
    }

    public Point moveTo(Point newHead, boolean grow) {
        body.addFirst(newHead);
        if (!grow) {
            body.removeLast();
        }
        currentDirection = nextDirection;
        return newHead;
    }

    public boolean occupies(int x, int y) {
        for (Point point : body) {
            if (point.x == x && point.y == y) {
                return true;
            }
        }
        return false;
    }

    public boolean occupiesExcludingHead(int x, int y) {
        boolean isFirst = true;
        for (Point point : body) {
            if (isFirst) {
                isFirst = false;
                continue;
            }
            if (point.x == x && point.y == y) {
                return true;
            }
        }
        return false;
    }
}
