import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FileListMaker {

    private static final ArrayList<String> list = new ArrayList<>();
    private static boolean needsToBeSaved = false;
    private static String currentFilename = null;

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        boolean done = false;

        System.out.println("=== Lab 13 File List Maker ===");

        while (!done) {
            printMenu();
            String choice = SafeInput.getNonZeroLenString(in, "Enter choice").toUpperCase();

            switch (choice) {
                case "A":
                    addItem(in);
                    break;

                case "D":
                    deleteItem(in);
                    break;

                case "I":
                    insertItem(in);
                    break;

                case "M":
                    moveItem(in);
                    break;

                case "C":
                    clearList(in);
                    break;

                case "V":
                    viewList();
                    break;

                case "O":
                    try {
                        openList(in);
                    } catch (IOException e) {
                        System.out.println("Error opening file: " + e.getMessage());
                    }
                    break;

                case "S":
                    try {
                        saveCurrentList(in);
                    } catch (IOException e) {
                        System.out.println("Error saving file: " + e.getMessage());
                    }
                    break;

                case "Q":
                    done = handleQuit(in);
                    break;

                default:
                    System.out.println("Invalid option. Try again.");
            }
        }

        System.out.println("Goodbye!");
    }


    private static void printMenu() {
        System.out.println("\nA - Add");
        System.out.println("D - Delete");
        System.out.println("I - Insert");
        System.out.println("M - Move");
        System.out.println("C - Clear");
        System.out.println("V - View");
        System.out.println("O - Open file");
        System.out.println("S - Save file");
        System.out.println("Q - Quit");
    }


    private static char promptYesNo(Scanner in, String message) {
        while (true) {
            String response = SafeInput.getNonZeroLenString(in, message + " (Y/N)").toUpperCase();
            if (response.equals("Y") || response.equals("N"))
                return response.charAt(0);
            System.out.println("Please enter Y or N.");
        }
    }


    private static void viewList() {
        if (list.isEmpty()) {
            System.out.println("List is empty.");
            return;
        }

        System.out.println("\nCurrent List:");
        for (int i = 0; i < list.size(); i++) {
            System.out.printf("%d) %s%n", i + 1, list.get(i));
        }
    }


    private static void addItem(Scanner in) {
        String item = SafeInput.getNonZeroLenString(in, "Enter item to add");
        list.add(item);
        needsToBeSaved = true;
        System.out.println("Item added.");
    }


    private static void deleteItem(Scanner in) {
        if (list.isEmpty()) {
            System.out.println("List is empty.");
            return;
        }

        viewList();
        int index = SafeInput.getRangedInt(in, "Enter item number to delete", 1, list.size());
        list.remove(index - 1);
        needsToBeSaved = true;
        System.out.println("Item deleted.");
    }


    private static void insertItem(Scanner in) {
        int max = list.size() + 1;
        int position = SafeInput.getRangedInt(in, "Insert at position (1-" + max + ")", 1, max);
        String item = SafeInput.getNonZeroLenString(in, "Enter item");
        list.add(position - 1, item);
        needsToBeSaved = true;
        System.out.println("Item inserted.");
    }


    private static void moveItem(Scanner in) {
        if (list.isEmpty()) {
            System.out.println("List is empty.");
            return;
        }

        viewList();
        int from = SafeInput.getRangedInt(in, "Move FROM position", 1, list.size());
        int to = SafeInput.getRangedInt(in, "Move TO position", 1, list.size());

        if (from == to) {
            System.out.println("Item already in that position.");
            return;
        }

        String item = list.remove(from - 1);
        if (to > from) to--; // adjust index
        list.add(to - 1, item);

        needsToBeSaved = true;
        System.out.println("Item moved.");
    }


    private static void clearList(Scanner in) {
        if (list.isEmpty()) {
            System.out.println("List already empty.");
            return;
        }

        char answer = promptYesNo(in, "Clear the entire list?");
        if (answer == 'Y') {
            list.clear();
            needsToBeSaved = true;
        } else {
            System.out.println("Clear canceled.");
        }
    }


    private static void openList(Scanner in) throws IOException {

        if (needsToBeSaved && !list.isEmpty()) {
            char answer = promptYesNo(in, "Unsaved changes exist. Save before opening another file?");
            if (answer == 'Y') {
                saveCurrentList(in);
            }
        }

        String name = SafeInput.getNonZeroLenString(in, "Enter filename (without .txt)");
        if (!name.endsWith(".txt")) name += ".txt";

        Path file = Paths.get(name);
        if (!Files.exists(file)) {
            System.out.println("File does not exist.");
            return;
        }

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        list.clear();
        list.addAll(lines);

        currentFilename = name;
        needsToBeSaved = false;

        System.out.println("Loaded " + list.size() + " items from " + currentFilename);
    }


    private static void saveCurrentList(Scanner in) throws IOException {

        if (list.isEmpty()) {
            System.out.println("List empty – nothing to save.");
            needsToBeSaved = false;
            return;
        }

        if (currentFilename == null) {
            String name = SafeInput.getNonZeroLenString(in, "Enter filename (without .txt)");
            if (!name.endsWith(".txt")) name += ".txt";
            currentFilename = name;
        }

        Path file = Paths.get(currentFilename);
        saveFile(file, list);
        needsToBeSaved = false;

        System.out.println("Saved to " + currentFilename);
    }

    private static void saveFile(Path file, List<String> content) throws IOException {
        Files.write(file, content, StandardCharsets.UTF_8);
    }


    private static boolean handleQuit(Scanner in) {
        if (needsToBeSaved && !list.isEmpty()) {
            char answer = promptYesNo(in, "You have unsaved changes. Save before quitting?");
            if (answer == 'Y') {
                try {
                    saveCurrentList(in);
                } catch (IOException e) {
                    System.out.println("Save failed. Quit canceled.");
                    return false;
                }
            } else if (answer == 'N') {
                return true;
            }
            return true;
        }
        return true;
    }
}

