import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.*;
import java.util.ArrayList;
import java.util.Random;

/**
 * The core of the Breakout game: the game loop, rendering, keyboard input, and
 * all collision / win / lose logic.
 *
 * <p>This panel repaints on a fixed timer. Each tick calls {@link #update()}
 * (game logic) and then repaints the screen. The bricks are stored in a 2D
 * array, just like the alien grid in Space Invaders.</p>
 *
 * <p>Your job is to fill in the game logic in the marked {@code // TODO}
 * sections. The drawing, timer, and input wiring are already done for you.</p>
 *
 * Key Concepts Used: loops, branching, arrays, methods, objects.
 */
public class Game extends JPanel implements ActionListener, KeyListener {

    // ----- Screen / layout constants -----
    /** Width of the play area in pixels. */
    public static final int WIDTH = 600;
    /** Height of the play area in pixels. */
    public static final int HEIGHT = 650;
    /** Delay between game-loop ticks in milliseconds (~60 FPS). */
    private static final int TICK_MS = 16;

    // ----- Brick grid constants -----
    /** Number of brick rows. */
    private static final int ROWS = 5;
    /** Number of brick columns. */
    private static final int COLS = 10;
    /** Left/right margin before the first/last brick column. */
    private static final int GRID_MARGIN_X = 10;
    /** Top margin before the first brick row. */
    private static final int GRID_MARGIN_Y = 60;
    /** Horizontal gap between bricks. */
    private static final int GAP = 2;

    // ----- Game objects -----
    /** The player's paddle. */
    private final Paddle paddle;
    /** The bouncing ball. */
    private Ball ball;
    /** The wall of bricks as a 2D array (null entries mean "no brick here"). */
    private Brick[][] bricks;
    /** Particles as a ArrayList */
    private final ArrayList<Particle> particles;

    // ----- Game state -----
    /** The random number generator for the particle effects. */
    private final Random rand;
    /** The main game-loop timer. */
    private Timer timer;
    /** Current score. */
    private int score;

    /** The highest score reached. */
    private int highScore = 0;
    /** Number of ticks since last 'Shift + R' keystroke */
    private int resetTicks = 0;
    /** Tracks if 'Shift + R' has recently been pressed */
    private boolean rPressed = false;
    /** Tracks if the high score has recently been reset */
    private boolean recentReset = false;
    /** Tracks the number of 'Shift + R' keypresses in a row */
    private int rSequence = 0;

    /** Tracks if a new ball is waiting to be launched */
    private boolean newBallCounter = false;
    /** Number of ticks the new ball has been waiting */
    private int newBallTicks = 0;

    /** Coefficient of the ball's speed. */
    private double speedDelta;

    /** Tracks number of bricks broken */
    private int bricksBroken;

    /** Remaining lives. */
    private int lives;
    /** True while the left arrow / A key is held. */
    private boolean leftHeld;
    /** True while the right arrow / D key is held. */
    private boolean rightHeld;
    /** True once the game has ended (win or loss). */
    private boolean gameOver;
    /** True if the player won (all bricks cleared). */
    private boolean won;

    /** True if the game is paused (escape pressed) */
    private boolean paused;

    /** Sound for hitting a wall */
    private final Sound popSound;
    /** Sound for hitting the paddle */
    private final Sound paddleSound;
    /** Sound for breaking a brick */
    private final Sound breakSound;
    /** Sound for losing a ball */
    private final Sound lifeLostSound;
    /** Sound for winning the game */
    private final Sound winSound;
    /** Sound for losing the game */
    private final Sound loseSound;
    /** Sound for in-game music loop */
    private final Sound music;

    /** Object for reading and storing the high score */
    private final HighScoreFile highScoreFile;



    /**
     * Builds the game panel, sets its size, registers keyboard input, and
     * initializes all game objects.
     */
    public Game() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        score = 0;
        lives = 3;

        speedDelta = 1;
        bricksBroken = 0;

        popSound = new Sound("./resources/pop_1.wav");
        paddleSound = new Sound("./resources/wood_small_hollow.wav");
        breakSound = new Sound("./resources/water_drop_synthetic.wav");
        lifeLostSound = new Sound("./resources/8_bit_negative.wav");
        loseSound = new Sound("./resources/8_bit_defeated.wav");
        winSound = new Sound("./resources/xylophone_level_complete.wav");
        music = new Sound("./resources/gridrunner.wav");

        highScoreFile = new HighScoreFile("./highScore.txt");
        highScore = Math.max(highScoreFile.read(), 0);






        gameOver = false;
        won = false;

        paddle = new Paddle(WIDTH, HEIGHT);
        particles = new ArrayList<>();
        rand = new Random();
        resetBall();
        createBricks();
    }

    /** Starts the game loop. Called once from {@link Breakout#main}. */
    public void start() {
        timer = new Timer(TICK_MS, this);
        timer.start();
        music.playLooped();
    }

    /** Toggles the game pause state */
    private void pauseToggle() {
        if (paused) {
            timer.restart();
        } else {
            timer.stop();
            repaint();
        }
        paused = !paused;
    }


    /** @return true if the game is paused */
    public boolean isPaused() {
        return paused;
    }

    /** @return the high score of the game */
    public int getHighScore() {
        return highScore;
    }


    /**
     * Places the ball just above the paddle with an initial upward velocity.
     * Called at the start and after a life is lost.
     */
    private void resetBall() {
        ball = new Ball(WIDTH / 2, HEIGHT - 70, 3, -3);
    }

    /**
     * Fills the {@link #bricks} 2D array. Each row gets its own color and point
     * value, so higher rows are worth more (this also satisfies the
     * "different brick types" enhanced feature).
     */
    private void createBricks() {
        bricks = new Brick[ROWS][COLS];
        Color[] rowColors = { Color.RED, Color.ORANGE, Color.YELLOW,
                Color.GREEN, Color.CYAN };
        int[] rowPoints = {50, 40, 30, 20, 10 };

        int cellWidth = Brick.WIDTH + GAP;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                int bx = GRID_MARGIN_X + c * cellWidth;
                int by = GRID_MARGIN_Y + r * (Brick.HEIGHT + GAP);
                bricks[r][c] = new Brick(bx, by, rowPoints[r], rowColors[r]);
            }
        }
    }

    // ================================================================
    //  GAME LOOP
    // ================================================================

    /**
     * Called automatically by the timer on every tick. Advances the game one
     * step and requests a repaint. Do not modify this method.
     *
     * @param e the timer action event (unused)
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            update();
        }
        repaint();
    }

    /**
     * Runs one step of game logic: moves the paddle, moves the ball, handles
     * all collisions, and checks win/lose conditions.
     */
    private void update() {
        // Paddle movement based on held keys (already wired for you).
        if (leftHeld) {
            paddle.moveLeft();
        }
        if (rightHeld) {
            paddle.moveRight();
        }

        ball.update();
        checkWallCollisions();
        checkPaddleCollision();
        checkBrickCollisions();
        checkLoseCondition();

        if (newBallTicks > 120) {
            newBallCounter = false;
            newBallTicks = 0;
            ball.setDy(-3*speedDelta);
            ball.setDx(3*speedDelta);
        }





        checkWinCondition();

        for (int i = particles.size() - 1; i >= 0; i--) {
            Particle particle = particles.get(i);
            particle.update();
            if (particle.y > HEIGHT) {
                particles.remove(particle);
            }
        }

        if (newBallCounter) {
            newBallTicks++;
        }

    }

    // ================================================================
    //  COLLISION LOGIC
    // ================================================================

    /**
     * Bounces the ball off the left, right, and top walls.
     */
    private void checkWallCollisions() {
        if (ball.getX() <= 0) { // Bounces from left and right edges of screen
            ball.setX(0);
            ball.setDx(Math.abs(ball.getDx()));
            popSound.play();
        } else if (ball.getX() >= WIDTH - Ball.SIZE) {
            ball.setX(WIDTH-ball.getBounds().width);
            ball.setDx(-Math.abs(ball.getDx()));
            popSound.play();
        }

        if (ball.getY() <= 0) { // Bounces from top edge of screen
            ball.bounceY();
            popSound.play();
        }

    }

    /**
     * Bounces the ball upward when it strikes the middle of the paddle.
     * Bounces the ball leftward when it strikes the left side of the paddle.
     * Bounces the ball rightward when it hits the right side of the paddle.
     *
     */
    private void checkPaddleCollision() {
        Rectangle ballBounds = ball.getBounds();
        Rectangle paddleBounds = paddle.getBounds();

        if (ballBounds.intersects(paddleBounds)) {
            ball.setY((int) (paddleBounds.getMinY() - ballBounds.height));

            if (ballBounds.getCenterX() <= paddleBounds.getX() + ((double) paddleBounds.width / 3)) {
                ball.setDx(-4*speedDelta);
                ball.setDy(-2*speedDelta);
            } else if (ballBounds.x <= paddleBounds.getX() + ((double) 2*paddleBounds.width / 3)) {
                ball.setDy(-3*speedDelta);
                ball.setDx(3*speedDelta*ball.getDx()/Math.abs(ball.getDx()));
            } else {
                ball.setDx(4*speedDelta);
                ball.setDy(-2*speedDelta);
            }

            paddleSound.play();

        }



    }

    /**
     * Checks the ball against every brick in the 2D array. The first live brick
     * the ball overlaps is destroyed; the ball bounces and the score increases.
     */
    private void checkBrickCollisions() {
        for (Brick[] bricks1 : bricks) {
            for (Brick brick : bricks1) {
                Rectangle ballBounds = ball.getBounds();
                Rectangle brickBounds = brick.getBounds();

                if (!brick.isDestroyed() && brickBounds.intersects(ballBounds)) {
                    /* generate particles */
                    int particleAmount = rand.nextInt(10,30);
                    for (int i = 0; i < particleAmount; i++) {
                        particles.add(new Particle(ball.getX(), ball.getY(), (rand.nextDouble()*4.0-2.0), (rand.nextDouble()*4.0-2.0), brick.getColor()));
                    }
                    brick.setDestroyed(true);

                    if(ball.getX() + ball.getBounds().width - ball.getDx() > brickBounds.x && ball.getX() + ball.getDx() < brickBounds.getMaxX()) {
                        ball.bounceY();
                    } else
                    {
                        ball.bounceX();
                    }


                    score += brick.getPoints();
                    if (highScore < score) {
                        highScore = score;
                    }
                    bricksBroken++;

                    breakSound.play();

                    speedDelta = Math.min((1 + 0.06*bricksBroken), 2.5); // With 50 bricks, max speed is 3.0 Caps out at 2.5
                    paddle.setSpeed(7*speedDelta);

                    return;
                }
            }

        }
    }

    // ================================================================
    //  WIN / LOSE LOGIC
    // ================================================================

    /**
     * Ends the game as a WIN when every brick has been destroyed.
     */
    private void checkWinCondition() {
        for (Brick[] bricks1 : bricks) {
            for (Brick brick : bricks1) {
                if (brick != null && !brick.isDestroyed()) {
                    return;
                }
            }
        }

        won = true;
        endGame();

    }

    /**
     * Handles the ball falling below the bottom of the screen: the player loses
     * a life. When no lives remain, the game ends as a LOSS.
     */
    private void checkLoseCondition() {
        if (ball.getY()+ Ball.SIZE >=HEIGHT) {
            if (lives>0) {
                newBallCounter = true;
                lives--;
                lifeLostSound.play();
                resetBall();
                ball.setDx(0);
                ball.setDy(0);
            }
            else {
                won=false;
                endGame();
                ball.setX(WIDTH + Ball.SIZE); // hides ball
            }
        }
    }

    /** Stops the game loop and flags the game as over. Also saves high score to highScore.txt in plain text. */
    private void endGame() {
        gameOver = true;
        if (won) {
            winSound.play();
        } else {
            loseSound.play();
        }
        if (timer != null) {
            timer.stop();
        }
        highScoreFile.write(highScore);
    }

    // ================================================================
    //  RENDERING
    // ================================================================

    /**
     * Draws the entire scene: bricks, paddle, ball, HUD, and — when the game is
     * over — the win/lose screen.
     *
     * @param g the graphics context provided by Swing
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (bricks[r][c] != null) {
                    bricks[r][c].draw(g);
                }
            }
        }

        paddle.draw(g);
        ball.draw(g);
        for (Particle particle : particles) {
            particle.draw(g);
        }

        drawHud(g);




        if (gameOver) {
            drawGameOver(g);
        }

        if (paused) {
            drawPaused(g);
        }
    }

    /**
     * Draws the score and remaining lives at the top of the screen.
     *
     * @param g the graphics context to draw on
     */
    private void drawHud(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Monospaced", Font.BOLD, 18));
        g.drawString("Score: " + score, 12, 25);
        g.drawString("High Score: " + highScore, WIDTH / 2 - 75, 25);
        g.drawString("Lives: " + lives, WIDTH - 110, 25);


        g.setColor(Color.RED);
        if (!isPaused()) {
            g.drawString("ESC to pause", 10, 50);
        }

        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SERIF, Font.PLAIN, 14));
        g.drawString(String.format("Speed multiplier: %.2f", speedDelta), WIDTH - 140, 45);



        if (rPressed && !recentReset) {
            resetTicks++;
            if (resetTicks > 120) {

                rPressed = false;
                rSequence = 0;
                resetTicks = 0;

            }

            if (rSequence >= 5) {

                highScore = score; // reset high score


                recentReset = true;
                rPressed = false;
                rSequence = 0;
                resetTicks = 0;
            }
            g.setColor(Color.RED);
            g.drawString("Are you sure? Press Shift + R " + (5 - rSequence) + " more time" + ((5-rSequence != 1) ? "s" : "") + " to reset high score!", WIDTH / 2 - 145, 45);
        } else if (recentReset) {
            resetTicks++;
            if (resetTicks > 120) {

                recentReset = false;
                resetTicks = 0;

            }

            g.setColor(Color.GREEN);
            g.drawString("High score reset!", WIDTH / 2 - 60, 45);
        } else {
            g.setColor(Color.LIGHT_GRAY);
            g.drawString("Press Shift + R to reset high score.", WIDTH / 2 - 85, 45);
        }


    }

    /**
     * Draws the centered win or loss message with the final score.
     *
     * @param g the graphics context to draw on
     */
    private void drawGameOver(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 40));
        String msg = won ? "YOU WIN!" : "GAME OVER";
        g.drawString(msg, WIDTH / 2 - 120, HEIGHT / 2 - 20);

        g.setFont(new Font("SansSerif", Font.PLAIN, 22));
        g.drawString("Final Score: " + score, WIDTH / 2 - 90, HEIGHT / 2 + 20);
    }

    private void drawPaused(Graphics g) {
        g.setColor(Color.DARK_GRAY);
        g.fillRect((int)((1/12.0)*WIDTH), (int)((4/18.0)*HEIGHT), (int)((4/12.0)*WIDTH), (int)((10/18.0)*HEIGHT));
        g.fillRect((int)((7/12.0)*WIDTH), (int)((4/18.0)*HEIGHT), (int)((4/12.0)*WIDTH), (int)((10/18.0)*HEIGHT));
        g.setFont(new Font("Monospaced", Font.BOLD, 18));
        g.setColor(Color.RED);
        g.drawString("Game Paused (ESC)", 10, 50);
    }

    // ================================================================
    //  KEYBOARD INPUT  (done for you)
    // ================================================================

    /**
     * Sets movement flags when a key is pressed.
     *
     * @param e the key event
     */
    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) {
            leftHeld = true;
        }
        if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) {
            rightHeld = true;
        }
    }

    /**
     * Clears movement flags when a key is released.
     *
     * @param e the key event
     */
    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) {
            leftHeld = false;
        }
        if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) {
            rightHeld = false;
        }
    }

    /**
     * Listens for escape key for pausing the game
     *
     * @param e the key event
     */
    @Override
    public void keyTyped(KeyEvent e) {
        if (e.getKeyChar() == KeyEvent.VK_ESCAPE) {
            if (!gameOver) {
                pauseToggle();
            }
        }
        if (e.getKeyChar() == KeyEvent.VK_R) {
            if (!gameOver) {
                if (!rPressed) {
                    rPressed = true;
                }

                resetTicks = 0;
                rSequence++;

            }
        }
    }
}
