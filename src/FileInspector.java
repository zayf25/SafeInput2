import javax.swing.JFileChooser;
import javax.swing.UIManager;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.File;

public class FileInspector {

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {

        }

        JFileChooser chooser = new JFileChooser();


        chooser.setCurrentDirectory(new File("src"));

        int result = chooser.showOpenDialog(null);

        if (result != JFileChooser.APPROVE_OPTION) {
            System.out.println("No file selected. Exiting program.");
            return;
        }

        File selectedFile = chooser.getSelectedFile();
        Path filePath = selectedFile.toPath();

        System.out.println("Processing file: " + selectedFile.getName());
        System.out.println("----------------------------------------");

        int lineCount = 0;
        int wordCount = 0;
        int charCount = 0;


        try (BufferedReader reader = Files.newBufferedReader(filePath)) {

            String line;
            while ((line = reader.readLine()) != null) {

                System.out.println(line);

                lineCount++;


                charCount += line.length();


                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    String[] words = trimmed.split("\\s+");
                    wordCount += words.length;
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading the file: " + e.getMessage());
            return;
        }

        System.out.println("\n========== File Summary ==========");
        System.out.println("File Name     : " + selectedFile.getName());
        System.out.println("Total Lines   : " + lineCount);
        System.out.println("Total Words   : " + wordCount);
        System.out.println("Total Characters (no newlines): " + charCount);
        System.out.println("==================================");
    }
}

