import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class HighScoreFile {
    String filePath;

    public HighScoreFile(String filePath) {
        this.filePath = filePath;
    }



    public int read() {
        File file = new File("highScore.txt");

        /** Reads high score from file highScore.txt and creates the file if it does not exist. */
        try (Scanner myReader = new Scanner(file)) {
            if (myReader.hasNextInt()) {
                return myReader.nextInt();
            } else {
                return 0;
            }
        } catch (FileNotFoundException e1) {
            try {
                FileWriter myWriter = new FileWriter("highScore.txt");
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

    public void write(int highScore) {
        try {
            FileWriter myWriter = new FileWriter("highScore.txt");
            myWriter.write(Integer.toString(highScore));
            myWriter.close();
        } catch (IOException e) {
            IO.println("An error occurred saving the high score.");
            e.printStackTrace();
        }
    }


}
