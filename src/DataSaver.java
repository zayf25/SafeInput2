import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Scanner;

public class DataSaver {

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        ArrayList<String> records = new ArrayList<>();

        System.out.println("=== DataSaver: CSV Record Creator ===");

        boolean keepGoing = true;
        int idCounter = 1;   // used to auto-generate 6-digit IDs: 000001, 000002, etc.

        while (keepGoing) {
            System.out.println("\nEnter new record:");

            String firstName = SafeInput.getNonZeroLenString(in, "Enter first name");
            String lastName  = SafeInput.getNonZeroLenString(in, "Enter last name");


            String idNumber = String.format("%06d", idCounter);
            idCounter++;

            String email = SafeInput.getNonZeroLenString(in, "Enter email");

            int yearOfBirth = SafeInput.getRangedInt(in, "Enter year of birth", 1900, 2100);


            String record = firstName + ", " +
                    lastName + ", " +
                    idNumber + ", " +
                    email + ", " +
                    yearOfBirth;

            records.add(record);

            System.out.println("Record added: " + record);

            // Ask if user wants another record
            boolean more = SafeInput.getYNConfirm(in, "Add another record");
            if (!more) {
                keepGoing = false;
            }
        }

        if (records.isEmpty()) {
            System.out.println("No records to save. Exiting.");
            return;
        }


        String fileName = SafeInput.getNonZeroLenString(in, "Enter output file name (with or without .csv)");

        if (!fileName.toLowerCase().endsWith(".csv")) {
            fileName = fileName + ".csv";
        }


        Path filePath = Paths.get("src", fileName);

        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            for (String rec : records) {
                writer.write(rec);
                writer.newLine();
            }
            System.out.println("\nData successfully saved to: " + filePath.toAbsolutePath());

        } catch (IOException e) {
            System.out.println("Error writing file: " + e.getMessage());
        }

        in.close();
    }
}

