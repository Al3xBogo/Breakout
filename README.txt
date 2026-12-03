============================================
BREAKOUT - Final Project
CPS 150 - Introduction to Programming
============================================

TEAM MEMBERS:
  1. Alexander Bogomolov - bogomolova1@udayton.edu
  2. Fernando Montoya - montoyaf1@udayton.edu
  3. John Turri - turrij1@udayton.edu

--------------------------------------------
ENHANCED FEATURES IMPLEMENTED:
  1. E7 - High Score Persistence
     Creates a highScore.txt file in the project root directory if it does not yet exist.
      The program tracks high score during the game, then once the game ends writes it to the file.

  2. E6 - Pause Functionality
     Listens for "escape" keypress and toggles pausing.
     Pauses timer and draws "pause" symbol overlay while paused.
     Resumes timer while un-paused.

  3. E4 - Sound Effects
     Different sounds for ball hitting paddle, walls, and bricks,
     lost lives, game lost, and game won.
     .WAV audio files stored in ./Resources/ and if files aren't
     found, the game will still function

  4. E2 - Increasing Difficulty
       Speed of ball changes proportionally to the number of bricks broken, up to a max of 2.5x the original speed.

  5. E1 - Multiple brick types
       Bricks of colors Blue, Green, Yellow, Orange, and Red, each with different point values when broken.

--------------------------------------------
CONTRIBUTIONS:
  Alex:     Created repository on GitHub for working on the game at https://github.com/Al3xBogo/Breakout
            Added play/pause interactions
            Implemented persistent high score functionality
            Implemented game sounds as a "Sound" object
            Implemented score reset functionality
            Added pause before new ball

  John:     Implemented essential game logic.
            Simplified overcomplicated code in paddle collision and solved bugs, preventing the balls from getting stuck.
            Added in-game music loop.
            Refined the logic for bouncing ball off the paddle.

  Fernando: Refactored x and y velocities into a double instead of an int.
            Added change in speed depending on bricks broken.
            Added particle effects upon brick breaking.
            Optimized the game, preventing lag spikes when bricks go off-screen.

--------------------------------------------
KNOWN BUGS:
  - Brick pop sound does not play at times when multiple bricks are hit at once.

--------------------------------------------
COMPILATION & RUNNING:
  1. Compile: javac *.java
  2. Run:     java Breakout

--------------------------------------------
REFERENCES:
  - Java Read Files Tutorial: https://www.w3schools.com/java/java_files_read.asp
  - Java Write Files Tutorial: https://www.w3schools.com/java/java_files_write.asp
  - Playing Sound in Java: https://www3.ntu.edu.sg/home/ehchua/programming/java/J8c_PlayingSound.html
  - 400+ Sounds Pack: https://ci.itch.io/400-sounds-pack
  - Stackoverflow - Java unreported exception: https://stackoverflow.com/questions/2091589/java-unreported-exception
  - Stackoverflow - AudioSystem successfully plays Clip, but only once - LineUnavailableException: https://stackoverflow.com/questions/66443421/audiosystem-successfully-plays-clip-but-only-once-lineunavailableexception
  - Stackoverflow - Run function on JFrame close: https://stackoverflow.com/questions/16372241/run-function-on-jframe-close

============================================
