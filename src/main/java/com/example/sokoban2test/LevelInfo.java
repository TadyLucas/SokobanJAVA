package com.example.sokoban2test;

class LevelInfo {
    private Level level;
    private String sourcePath;

    public LevelInfo(Level level, String sourcePath) {
        this.level = level;
        this.sourcePath = sourcePath;
    }

    public Level getLevel() {
        return level;
    }

    public void setLevel(Level level) {
        this.level = level;
    }

    public String getSourcePath() {
        return sourcePath;
    }
}
