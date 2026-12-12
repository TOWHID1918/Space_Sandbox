package project.aoop.space_sandbox.render;

import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.TextInputDialog;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.springframework.stereotype.Component;
import project.aoop.space_sandbox.input.InputHandler;
import project.aoop.space_sandbox.service.DifficultySettings;
import project.aoop.space_sandbox.service.GameSession;

import java.util.ArrayList;
import java.util.List;

/** TEMPORARY menu: New Game / Co-op (Host, Join). Mouse only. Replaced by the real menu later. */
@Component
public class TempMenu {

    private enum Screen { MAIN, COOP, OPTIONS, HOSTING, JOINING, PAUSE }
    private enum Action {
        NEW_GAME, COOP, OPTIONS, EASY, MEDIUM, HARD, HOST, JOIN, BACK, CANCEL, RESUME, MAIN_MENU
    }

    private record Button(Action action, String label, double x, double y, double w, double h, boolean enabled) {
        boolean contains(double px, double py) {
            return enabled && px >= x && px <= x + w && py >= y && py <= y + h;
        }
    }

    private final GameSession  session;
    private final InputHandler input;
    private final DifficultySettings difficultySettings;

    private Screen  screen   = Screen.MAIN;
    private Screen  optionsReturnScreen = Screen.MAIN;
    private String  roomCode = "";
    private String  message  = "";
    private boolean error    = false;
    private boolean optionsForGame;
    private boolean resumeRequested;

    public TempMenu(GameSession session, InputHandler input, DifficultySettings difficultySettings) {
        this.session = session;
        this.input = input;
        this.difficultySettings = difficultySettings;
    }

    public void reset() {
        screen = Screen.MAIN;
        message = "";
        error = false;
        optionsForGame = false;
        resumeRequested = false;
    }

    public void openSettings(boolean fromGame) {
        if (screen != Screen.OPTIONS) optionsReturnScreen = screen;
        screen = Screen.OPTIONS;
        optionsForGame = fromGame;
        resumeRequested = false;
    }

    public void openSettingsFromPause() {
        optionsReturnScreen = Screen.PAUSE;
        screen = Screen.OPTIONS;
        optionsForGame = false;
        resumeRequested = false;
    }

    public void closeSettings() {
        if (screen == Screen.OPTIONS) screen = optionsReturnScreen;
    }

    public boolean isOptionsOpen() { return screen == Screen.OPTIONS; }

    public boolean consumeResumeRequest() {
        boolean requested = resumeRequested;
        resumeRequested = false;
        return requested;
    }

    public void openPause() {
        screen = Screen.PAUSE;
        message = "";
        error = false;
    }

    // ── input ────────────────────────────────────────────────────────────

    public void update(double W, double H) {
        if (!input.isMouseJustReleased()) return;
        double mx = input.getMouseX(), my = input.getMouseY();
        for (Button b : buttons(W, H)) {
            if (b.contains(mx, my)) {
                click(b.action());
                return;
            }
        }
    }

    public void updatePause(double W, double H, Runnable resume, Runnable mainMenu) {
        if (!input.isMouseJustReleased()) return;
        double mx = input.getMouseX(), my = input.getMouseY();
        for (Button b : pauseButtons(W, H)) {
            if (!b.contains(mx, my)) continue;
            if (b.action() == Action.RESUME) resume.run();
            if (b.action() == Action.MAIN_MENU) mainMenu.run();
            if (b.action() == Action.OPTIONS) openSettingsFromPause();
            return;
        }
    }

    private void click(Action action) {
        switch (action) {
            case NEW_GAME -> { message = ""; session.startNewGame(); }
            case COOP     -> { screen = Screen.COOP; message = ""; }
            case OPTIONS  -> openSettings(false);
            case EASY     -> difficultySettings.setDifficulty(DifficultySettings.Difficulty.EASY);
            case MEDIUM   -> difficultySettings.setDifficulty(DifficultySettings.Difficulty.MEDIUM);
            case HARD     -> difficultySettings.setDifficulty(DifficultySettings.Difficulty.HARD);
            case BACK     -> {
                if (screen == Screen.OPTIONS) {
                    if (optionsForGame) resumeRequested = true;
                    screen = optionsReturnScreen;
                } else {
                    screen = Screen.MAIN;
                }
                message = "";
            }
            case HOST     -> hostGame();
            case JOIN     -> joinGame();
            case CANCEL   -> { session.cancelCoop(); screen = Screen.COOP; message = ""; }
            case RESUME, MAIN_MENU -> { }
        }
    }

    private void hostGame() {
        message = "";
        session.hostCoop(
                code -> { roomCode = code; screen = Screen.HOSTING; },
                ()   -> { screen = Screen.MAIN; },                         // the game starts by itself
                err  -> { screen = Screen.COOP; message = err; error = true; });
    }

    private void joinGame() {
        // a dialog can't be opened from inside the animation timer, so schedule it
        Platform.runLater(() -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Join co-op");
            dialog.setHeaderText("Enter the room code shown on the host's screen");
            dialog.setContentText("Room code:");
            dialog.showAndWait().ifPresent(code -> {
                screen = Screen.JOINING;
                message = "";
                session.joinCoop(code,
                        () -> { screen = Screen.MAIN; },
                        err -> { screen = Screen.COOP; message = err; error = true; });
            });
        });
    }

    // ── layout ───────────────────────────────────────────────────────────

    private List<Button> buttons(double W, double H) {
        double bw = 320, bh = 54, gap = 16;
        double x = W / 2 - bw / 2;
        double y = H * 0.46;
        List<Button> list = new ArrayList<>();

        switch (screen) {
            case MAIN -> {
                list.add(new Button(Action.NEW_GAME, "New Game", x, y, bw, bh, true));
                list.add(new Button(Action.COOP, "Co-op  (unavailable)", x, y + (bh + gap), bw, bh, false));
                list.add(new Button(Action.OPTIONS, "Options", x, y + 2 * (bh + gap), bw, bh, true));
            }
            case COOP -> {
                list.add(new Button(Action.HOST, "Host Game", x, y, bw, bh, true));
                list.add(new Button(Action.JOIN, "Join Game", x, y + (bh + gap), bw, bh, true));
                list.add(new Button(Action.BACK, "Back", x, y + 2 * (bh + gap), bw, bh, true));
            }
            case OPTIONS -> {
                double optionW = 160;
                double optionGap = 12;
                double optionsX = (W - (optionW * 3 + optionGap * 2)) / 2;
                double optionsY = H * 0.58;
                list.add(new Button(Action.EASY, "Easy", optionsX, optionsY, optionW, bh, true));
                list.add(new Button(Action.MEDIUM, "Medium", optionsX + optionW + optionGap,
                        optionsY, optionW, bh, true));
                list.add(new Button(Action.HARD, "Hard", optionsX + (optionW + optionGap) * 2,
                        optionsY, optionW, bh, true));
                list.add(new Button(Action.BACK, optionsForGame ? "Resume" : "Back",
                        x, optionsY + bh + gap, bw, bh, true));
            }
            case PAUSE -> { }
            case HOSTING, JOINING ->
                    list.add(new Button(Action.CANCEL, "Cancel", x, H * 0.64, bw, bh, true));
        }
        return list;
    }

    private List<Button> pauseButtons(double W, double H) {
        double bw = 320, bh = 54, gap = 16;
        double x = W / 2 - bw / 2;
        double y = H * 0.46;
        return List.of(
                new Button(Action.RESUME, "Resume", x, y, bw, bh, true),
                new Button(Action.OPTIONS, "Options", x, y + bh + gap, bw, bh, true),
                new Button(Action.MAIN_MENU, "Main Menu", x, y + 2 * (bh + gap), bw, bh, true));
    }

    private void renderPause(GraphicsContext gc, double W, double H) {
        gc.save();
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.color(0, 0, 0.04, 0.82));
        gc.fillRect(0, 0, W, H);

        gc.setFill(Color.color(1, 1, 1, 0.95));
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 56));
        gc.fillText("PAUSED", W / 2, H * 0.30);

        double mx = input.getMouseX(), my = input.getMouseY();
        for (Button b : pauseButtons(W, H)) {
            boolean hover = b.contains(mx, my);
            gc.setFill(hover ? Color.color(0.30, 1.0, 0.80, 0.18)
                    : Color.color(1, 1, 1, 0.06));
            gc.fillRoundRect(b.x(), b.y(), b.w(), b.h(), 12, 12);
            gc.setStroke(hover ? Color.color(0.30, 1.0, 0.80, 0.8)
                    : Color.color(1, 1, 1, 0.18));
            gc.setLineWidth(1.5);
            gc.strokeRoundRect(b.x(), b.y(), b.w(), b.h(), 12, 12);
            gc.setFill(hover ? Color.web("#4dffc8") : Color.color(1, 1, 1, 0.9));
            gc.setFont(Font.font("Courier New", FontWeight.BOLD, 18));
            gc.fillText(b.label(), b.x() + b.w() / 2, b.y() + b.h() / 2 + 6);
        }
        gc.restore();
    }

    // ── drawing ──────────────────────────────────────────────────────────

    public void render(GraphicsContext gc, double W, double H) {
        if (screen == Screen.PAUSE) {
            renderPause(gc, W, H);
            return;
        }
        gc.save();
        gc.setTextAlign(TextAlignment.CENTER);

        gc.setFill(Color.color(1, 1, 1, 0.95));
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 56));
        gc.fillText("SPACE SANDBOX", W / 2, H * 0.26);
        gc.setFill(Color.color(1, 1, 1, 0.35));
        gc.setFont(Font.font("Courier New", 12));
        gc.fillText("temporary menu", W / 2, H * 0.26 + 26);

        if (screen == Screen.OPTIONS) {
            gc.setFill(Color.color(1, 1, 1, 0.72));
            gc.setFont(Font.font("Courier New", FontWeight.BOLD, 16));
            gc.fillText("DIFFICULTY", W / 2, H * 0.42);
            gc.setFont(Font.font("Courier New", 12));
            gc.fillText("Hard preserves the original balance; Easy reduces enemy health and damage.",
                    W / 2, H * 0.45);
        }
        drawButtons(gc, W, H);

        if (screen == Screen.HOSTING) {
            gc.setFill(Color.color(1, 1, 1, 0.55));
            gc.setFont(Font.font("Courier New", 13));
            gc.fillText("ROOM CODE", W / 2, H * 0.40);
            gc.setFill(Color.web("#ffd166"));
            gc.setFont(Font.font("Courier New", FontWeight.BOLD, 52));
            gc.fillText(roomCode, W / 2, H * 0.50);
            gc.setFill(Color.color(1, 1, 1, 0.55));
            gc.setFont(Font.font("Courier New", 14));
            gc.fillText("Waiting for your partner to join...", W / 2, H * 0.57);
        } else if (screen == Screen.JOINING) {
            gc.setFill(Color.color(1, 1, 1, 0.7));
            gc.setFont(Font.font("Courier New", 16));
            gc.fillText("Connecting...", W / 2, H * 0.52);
        }

        if (!message.isEmpty()) {
            gc.setFill(error ? Color.web("#ff6b6b") : Color.web("#4dffc8"));
            gc.setFont(Font.font("Courier New", 14));
            gc.fillText(message, W / 2, H * 0.82);
        }

        gc.setFill(Color.color(1, 1, 1, 0.30));
        gc.setFont(Font.font("Courier New", 12));
        gc.fillText("Co-op needs both players on the same Wi-Fi / network", W / 2, H - 24);
        gc.restore();
    }

    public void renderSettingsOverlay(GraphicsContext gc, double W, double H) {
        gc.save();
        gc.setFill(Color.color(0.01, 0.02, 0.06, 0.82));
        gc.fillRect(0, 0, W, H);
        gc.setFill(Color.color(1, 1, 1, 0.95));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 32));
        gc.fillText("SETTINGS", W / 2, H * 0.35);
        gc.setFill(Color.color(1, 1, 1, 0.72));
        gc.setFont(Font.font("Courier New", FontWeight.BOLD, 16));
        gc.fillText("DIFFICULTY", W / 2, H * 0.42);
        gc.setFont(Font.font("Courier New", 12));
        gc.fillText("Easy: 50%  |  Medium: 75%  |  Hard: 100%", W / 2, H * 0.45);
        drawButtons(gc, W, H);
        gc.setFill(Color.color(1, 1, 1, 0.50));
        gc.setFont(Font.font("Courier New", 12));
        gc.fillText("Press Escape to resume", W / 2, H * 0.82);
        gc.restore();
    }

    private void drawButtons(GraphicsContext gc, double W, double H) {
        double mx = input.getMouseX(), my = input.getMouseY();
        for (Button b : buttons(W, H)) {
            boolean hover = b.contains(mx, my);
            boolean selected = isSelected(b.action());
            gc.setFill(!b.enabled() ? Color.color(1, 1, 1, 0.03)
                    : selected ? Color.color(0.30, 1.0, 0.80, 0.22)
                    : hover ? Color.color(0.30, 1.0, 0.80, 0.18) : Color.color(1, 1, 1, 0.06));
            gc.fillRoundRect(b.x(), b.y(), b.w(), b.h(), 12, 12);
            gc.setStroke(!b.enabled() ? Color.color(1, 1, 1, 0.08)
                    : selected || hover ? Color.color(0.30, 1.0, 0.80, 0.8)
                    : Color.color(1, 1, 1, 0.18));
            gc.setLineWidth(1.5);
            gc.strokeRoundRect(b.x(), b.y(), b.w(), b.h(), 12, 12);
            gc.setFill(!b.enabled() ? Color.color(1, 1, 1, 0.35)
                    : selected || hover ? Color.web("#4dffc8") : Color.color(1, 1, 1, 0.9));
            gc.setFont(Font.font("Courier New", FontWeight.BOLD, 18));
            gc.fillText(b.label(), b.x() + b.w() / 2, b.y() + b.h() / 2 + 6);
        }
    }

    private boolean isSelected(Action action) {
        DifficultySettings.Difficulty selected = difficultySettings.getDifficulty();
        return switch (action) {
            case EASY -> selected == DifficultySettings.Difficulty.EASY;
            case MEDIUM -> selected == DifficultySettings.Difficulty.MEDIUM;
            case HARD -> selected == DifficultySettings.Difficulty.HARD;
            default -> false;
        };
    }
}