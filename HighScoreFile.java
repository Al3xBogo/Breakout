import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;


/**
 * A single high score file. Used by {@link Game} to keep a persistent high score.
 *
 * <p>Serves to read and write from the provided file path.</p>
 *
 * Key Concepts Used: classes/objects, input/output/
 */
public class HighScoreFile {

    /** The file path of the high score file */
    String filePath;

    /**
     * Creates a high score file object directed at the given file path.
     *
     * @param filePath desired file path for the high score file
     *
     */
    public HighScoreFile(String filePath) {
        this.filePath = filePath;
    }


    /** @return The high score read from the file path */
    public int read() {
        File file = new File(filePath);

        /* Reads high score from file highScore.txt and creates the file if it does not exist. */
        try (Scanner myReader = new Scanner(file)) {
            if (myReader.hasNextInt()) {
                return myReader.nextInt();
            } else {
                return 0;
            }
        } catch (FileNotFoundException e1) {
            try {
                FileWriter myWriter = new FileWriter(filePath);
                myWriter.write("");
                myWriter.close();
                return 0;
            } catch (IOException e) {
                IO.println("ERROR! File did not exist, and some error occurred whilst trying to create highScore.txt!");
                e1.printStackTrace();
                e.printStackTrace();
                return 0;
            }
        }
    }

    /** @param highScore The score to save to filepath */
    public void write(int highScore) {
        try {
            FileWriter myWriter = new FileWriter(filePath);
            myWriter.write(Integer.toString(highScore));
            myWriter.close();
        } catch (IOException e) {
            IO.println("An error occurred saving the high score.");
            e.printStackTrace();
        }
    }


}
