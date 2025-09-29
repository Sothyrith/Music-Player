import javax.sound.sampled.*;
import javax.swing.JOptionPane;
import java.io.File;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        String filePath = "src\\Arc North ft. Krista Marina - Meant To Be [Official Video].wav";
        Clip clip = playMusic(filePath);
        if (clip != null) {
            clip.loop(Clip.LOOP_CONTINUOUSLY); // loop forever
            JOptionPane.showMessageDialog(null, "Press OK to stop playing");
            clip.stop(); // stops when user closes dialog
        }
    }

    public static Clip playMusic(String location) {
        try {
            File musicPath = new File(location);
            if (musicPath.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(musicPath);
                Clip clip = AudioSystem.getClip();
                clip.open(audioStream);
                clip.start();
                return clip;
            } else {
                System.out.println("File not found!");
            }
        } catch (UnsupportedAudioFileException e) {
            System.out.println("Audio file is not supported.");
        } catch (IOException e) {
            System.out.println("Something went wrong.");
        } catch (LineUnavailableException e) {
            System.out.println("Unable to access audio resource.");
        }
        return null;
    }
}
