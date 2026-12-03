import javax.sound.sampled.*;
import javax.swing.*;
import java.io.File;
import java.io.IOException;

/**
 * A single sound object for play by {@link Game}.
 *
 * <p>Each sound object has a filepath reference. If the file is not found, an error will be thrown in console and the sound will not play, but the game will otherwise work.</p>
 *
 * Key Concepts Used: classes/objects.
 */
public class Sound {
    /** The audio clip pulled from the file path provided */
    private Clip clip;
    /** The file path of the sound */
    String filePath;

    /**
     * Creates a sound object pulled from the given file path.
     *
     * @param filePath desired file path for the sound
     *
     */
    public Sound(String filePath) {
        AudioInputStream audioIn;
        // Try-Catch with help from https://stackoverflow.com/questions/2091589/java-unreported-exception
        try {
            File soundFile = new File(filePath);
            audioIn = AudioSystem.getAudioInputStream(soundFile);

            clip = AudioSystem.getClip();

            clip.open(audioIn);
            this.filePath = filePath;

        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException e) {
            clip = null;
            System.err.println("Failed to fetch sound file at " + filePath);
            // throw new RuntimeException(e); // Removed thanks to Google Gemini Hydrogen letting me know that "throw" crashes the program.
        }
    }


    /** Plays back the sound once */
    public void play() {
        if (clip != null) {
            if (clip.isRunning()) {
                clip.stop();
            }
            clip.flush();
            clip.setFramePosition(0); // https://stackoverflow.com/questions/66443421/audiosystem-successfully-plays-clip-but-only-once-lineunavailableexception
            clip.start();
        }

    }

    /** Plays back the sound on repeat */
    public void playLooped() {
        if (clip != null) {
            clip.setFramePosition(0);
            clip.loop(Clip.LOOP_CONTINUOUSLY);

        }

    }
}
