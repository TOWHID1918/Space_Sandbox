package project.aoop.space_sandbox.service;

import org.springframework.stereotype.Service;

@Service
public class DifficultySettings {

    public enum Difficulty { EASY, MEDIUM, HARD }

    private Difficulty difficulty = Difficulty.HARD;

    public Difficulty getDifficulty() { return difficulty; }

    public void setDifficulty(Difficulty difficulty) {
        if (difficulty != null) this.difficulty = difficulty;
    }

    public double getIncomingDamageMultiplier() {
        return switch (difficulty) {
            case EASY -> 0.5;
            case MEDIUM -> 0.75;
            case HARD -> 1.0;
        };
    }

    public double getEnemyHealthMultiplier() {
        return getIncomingDamageMultiplier();
    }

    public boolean areBossShieldsEnabled() {
        return difficulty != Difficulty.EASY;
    }
}