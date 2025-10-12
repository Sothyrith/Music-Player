import javax.sound.sampled.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    static Scanner input = new Scanner(System.in);
    static volatile boolean stopLyrics = false; // interrupt flag

    public static void main(String[] args) {
        String chooseASong = chooseASong();
        String filePath = "src\\song_wav\\" + chooseASong + ".wav";
        String lyricsPath = "src\\song_txt\\" + chooseASong + ".txt";
        playMusic(filePath, lyricsPath);
    }

    public static String chooseASong() {
        int songIndex;
        String[] songList = {
                "Arc North ft. Krista Marina - Meant To Be",
                "Taylor Swift - Love Story",
                "Taylor Swift - Cruel Summer",
                "VannDa - Time To Rise feat. Master Kong Nay",
                "Tyler, The Creator - Sugar On My Tongue",
                "Coldplay - Yellow",
                "ROSÉ & Bruno Mars - APT",
                "Bruno Mars - The Lazy Song",
                "Post Malone - Congratulations",
                "Nevada (feat. Cozi Zuehlsdorff)"
        };

        System.out.println("Available Songs:");
        for (int i = 0; i < songList.length; i++) {
            System.out.println(i+1 + ". " + songList[i]);
        }

        System.out.println();
        while (true) {
            System.out.print("Choose a song based on its index: ");
            songIndex = input.nextInt();
            input.nextLine();

            if (songIndex > songList.length || songIndex == 0) {
                System.out.println("Unavailable song. Please choose an available song!\n");
            } else {
                return songList[songIndex - 1];
            }
        }
    }

    public static void playMusic(String songLocation, String lyricsLocation) {
        File file = new File(songLocation);
        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(file);
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            String response;

            while (true) {
                System.out.println("\n1. Enter \"P\" to play the song");
                System.out.println("2. Enter \"S\" to see available songs");
                System.out.println("3. Enter \"Q\" to quit");
                System.out.print("Enter your choice: ");
                response = input.nextLine();

                switch (response.toLowerCase()) {
                    case "p":
                        stopLyrics = false;
                        clip.setMicrosecondPosition(0);
                        clip.start();
                        interruptSong(clip);
                        printLyrics(lyricsLocation);

                        while (clip.isRunning()) {
                            try {
                                Thread.sleep(100);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                        break;
                    case "s":
                        System.out.println();
                        main(null);
                        break;
                    case "q":
                        System.exit(0);
                    default:
                        System.out.println("Invalid choice. Please try again!");
                }
            }
        } catch (UnsupportedAudioFileException e) {
            System.out.println("Audio file is not supported.");
        } catch (IOException e) {
            System.out.println("Something went wrong.");
        } catch (LineUnavailableException e) {
            System.out.println("Unable to access audio resource.");
        }
    }

    public static void printLyrics(String lyrics) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(lyrics));
            String line;
            List<Long> times = new ArrayList<>();
            List<String> texts = new ArrayList<>();

            Pattern pattern = Pattern.compile("\\[(\\d+):(\\d+\\.\\d+)](.*)");

            // Read file and store timestamps + text
            while ((line = reader.readLine()) != null) {
                Matcher matcher = pattern.matcher(line);
                if (matcher.matches()) {
                    int minutes = Integer.parseInt(matcher.group(1));
                    double seconds = Double.parseDouble(matcher.group(2));
                    long timeInMillis = (long)((minutes * 60L + seconds) * 1000);
                    String text = matcher.group(3).trim();

                    times.add(timeInMillis);
                    texts.add(text);
                }
            }
            reader.close();

            // Print lyrics based on timestamps
            long startTime = System.currentTimeMillis();
            for (int i = 0; i < texts.size(); i++) {
                if (stopLyrics) break;
                long now = System.currentTimeMillis();
                long waitTime = times.get(i) - (now - startTime);
                if (waitTime > 0) Thread.sleep(waitTime);
                System.out.println(texts.get(i));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void interruptSong(Clip clip) {
        new Thread(() -> {
            System.out.println("\n***Press \"Enter\" to stop playing the song***\n");
            try {
                input.nextLine();
                stopLyrics = true;
                clip.stop();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}