package com.example.sokoban2test;

public class Player {
    private int x, y;
    private Direction direction = Direction.DOWN; // default

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public void move(Direction dir) {
        this.direction = dir;

        switch (dir) {
            case UP -> y--;
            case DOWN -> y++;
            case LEFT -> x--;
            case RIGHT -> x++;
        }
    }
}

