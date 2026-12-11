import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Scanner;

public class FileListMaker {
    private static final ArrayList<String> items = new ArrayList<>();
    private static Path currentFile;
    private static boolean needsToBeSaved;

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        boolean quit = false;
        do {
            System.out.println("[A]dd [D]elete [I]nsert [M]ove [O]pen [S]ave [C]lear [V]iew [Q]uit");
            String command = SafeInput.getRegExString(input, "Command", "[AaDdIiMmOoSsCcVvQq]").toUpperCase();
            try {
                switch (command) {
                    case "A":
                        addItem(input);
                        break;
                    case "D":
                        deleteItem(input);
                        break;
                    case "I":
                        insertItem(input);
                        break;
                    case "M":
                        moveItem(input);
                        break;
                    case "O":
                        openFile(input);
                        break;
                    case "S":
                        saveFile(input);
                        break;
                    case "C":
                        clearList(input);
                        break;
                    case "V":
                        viewList();
                        break;
                    case "Q":
                        quit = confirmQuit(input);
                        break;
                }
            } catch (IOException exception) {
                System.out.println("File operation failed: " + exception.getMessage());
            }
        } while (!quit);
    }

    private static void viewList() {
        if (items.isEmpty()) {
            System.out.println("(Empty list)");
        }
        for (int index = 0; index < items.size(); index++) {
            System.out.printf("%d. %s%n", index + 1, items.get(index));
        }
    }

    private static void addItem(Scanner input) {
        items.add(SafeInput.getNonZeroLenString(input, "New item"));
        needsToBeSaved = true;
    }

    private static void deleteItem(Scanner input) {
        viewList();
        if (!items.isEmpty()) {
            int position = SafeInput.getRangedInt(input, "Item number to delete", 1, items.size());
            items.remove(position - 1);
            needsToBeSaved = true;
        }
    }

    private static void insertItem(Scanner input) {
        viewList();
        int position = SafeInput.getRangedInt(input, "Position to insert", 1, items.size() + 1);
        items.add(position - 1, SafeInput.getNonZeroLenString(input, "New item"));
        needsToBeSaved = true;
    }

    private static void moveItem(Scanner input) {
        viewList();
        if (!items.isEmpty()) {
            int from = SafeInput.getRangedInt(input, "Item number to move", 1, items.size()) - 1;
            int to = SafeInput.getRangedInt(input, "New position", 1, items.size()) - 1;
            if (from != to) {
                String item = items.remove(from);
                items.add(to, item);
                needsToBeSaved = true;
            }
        }
    }

    private static void openFile(Scanner input) throws IOException {
        if (!canLeaveList(input)) {
            return;
        }

        Path file = readFilename(input, "Name of the list file to open");
        ArrayList<String> loaded = new ArrayList<>(Files.readAllLines(file));
        items.clear();
        items.addAll(loaded);
        currentFile = file;
        needsToBeSaved = false;
        System.out.println("Opened " + file.getFileName());
        viewList();
    }

    private static boolean saveFile(Scanner input) throws IOException {
        Path file = currentFile;
        if (file == null) {
            file = readFilename(input, "Name of the new list file");
            if (Files.exists(file) && !SafeInput.getYNConfirm(input, "Overwrite " + file.getFileName() + "?")) {
                return false;
            }
        }

        Path folder = file.toAbsolutePath().getParent();
        Path stagedFile = Files.createTempFile(folder, "list-", ".tmp");
        try {
            Files.write(stagedFile, items);
            try {
                Files.move(stagedFile, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(stagedFile, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(stagedFile);
        }
        currentFile = file;
        needsToBeSaved = false;
        System.out.println("Saved " + file.getFileName());
        return true;
    }

    private static void clearList(Scanner input) {
        if (!items.isEmpty() && SafeInput.getYNConfirm(input, "Clear all items?")) {
            items.clear();
            needsToBeSaved = true;
        }
    }

    private static boolean confirmQuit(Scanner input) throws IOException {
        return SafeInput.getYNConfirm(input, "Quit?") && canLeaveList(input);
    }

    private static boolean canLeaveList(Scanner input) throws IOException {
        if (!needsToBeSaved) {
            return true;
        }
        if (SafeInput.getYNConfirm(input, "The list has unsaved changes. Save it first?")) {
            return saveFile(input);
        }
        return SafeInput.getYNConfirm(input, "Discard the unsaved changes?");
    }

    private static Path readFilename(Scanner input, String prompt) {
        String filename = SafeInput.getRegExString(input, prompt, "[A-Za-z0-9_-]+([.][Tt][Xx][Tt])?");
        if (!filename.toLowerCase().endsWith(".txt")) {
            filename += ".txt";
        }
        return Path.of(filename);
    }
}
