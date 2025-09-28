import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * A comprehensive text-based notes manager application
 * Supports creating, reading, updating, deleting, and searching notes
 * All notes are stored as individual text files in a notes directory
 */
public class NotesManager {
    private static final String NOTES_DIR = "notes";
    private static final String FILE_EXTENSION = ".txt";
    private static final Scanner scanner = new Scanner(System.in);
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        NotesManager manager = new NotesManager();
        manager.initializeNotesDirectory();
        manager.run();
    }

    /**
     * Initialize the notes directory if it doesn't exist
     */
    private void initializeNotesDirectory() {
        try {
            Path notesPath = Paths.get(NOTES_DIR);
            if (!Files.exists(notesPath)) {
                Files.createDirectory(notesPath);
                System.out.println("Created notes directory: " + NOTES_DIR);
            }
        } catch (IOException e) {
            System.err.println("Error creating notes directory: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Main application loop
     */
    private void run() {
        System.out.println("=== Welcome to Notes Manager ===");
        System.out.println("Your notes are stored in the '" + NOTES_DIR + "' directory");
        
        while (true) {
            displayMenu();
            int choice = getMenuChoice();
            
            switch (choice) {
                case 1 -> createNote();
                case 2 -> listNotes();
                case 3 -> readNote();
                case 4 -> editNote();
                case 5 -> deleteNote();
                case 6 -> searchNotes();
                case 7 -> {
                    System.out.println("Thank you for using Notes Manager!");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
            
            System.out.println(); // Add spacing between operations
        }
    }

    /**
     * Display the main menu
     */
    private void displayMenu() {
        System.out.println("\n--- Notes Manager Menu ---");
        System.out.println("1. Create new note");
        System.out.println("2. List all notes");
        System.out.println("3. Read a note");
        System.out.println("4. Edit a note");
        System.out.println("5. Delete a note");
        System.out.println("6. Search notes");
        System.out.println("7. Exit");
        System.out.print("Choose an option (1-7): ");
    }

    /**
     * Get and validate menu choice
     */
    private int getMenuChoice() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Create a new note
     */
    private void createNote() {
        System.out.print("Enter note title: ");
        String title = scanner.nextLine().trim();
        
        if (title.isEmpty()) {
            System.out.println("Note title cannot be empty.");
            return;
        }
        
        String filename = sanitizeFilename(title) + FILE_EXTENSION;
        Path filePath = Paths.get(NOTES_DIR, filename);
        
        if (Files.exists(filePath)) {
            System.out.print("A note with this title already exists. Overwrite? (y/N): ");
            String response = scanner.nextLine().trim().toLowerCase();
            if (!response.equals("y") && !response.equals("yes")) {
                System.out.println("Note creation cancelled.");
                return;
            }
        }
        
        System.out.println("Enter note content (press Ctrl+D or type 'END_NOTE' on a new line to finish):");
        StringBuilder content = new StringBuilder();
        String line;
        
        while (scanner.hasNextLine()) {
            line = scanner.nextLine();
            if ("END_NOTE".equals(line)) {
                break;
            }
            content.append(line).append(System.lineSeparator());
        }
        
        try {
            String noteContent = String.format("Title: %s%nCreated: %s%n%n%s",
                    title, dateFormat.format(new Date()), content.toString());
            
            Files.write(filePath, noteContent.getBytes());
            System.out.println("Note saved successfully as: " + filename);
        } catch (IOException e) {
            System.err.println("Error saving note: " + e.getMessage());
        }
    }

    /**
     * List all notes with basic information
     */
    private void listNotes() {
        try {
            File notesDirectory = new File(NOTES_DIR);
            File[] noteFiles = notesDirectory.listFiles((dir, name) -> name.endsWith(FILE_EXTENSION));
            
            if (noteFiles == null || noteFiles.length == 0) {
                System.out.println("No notes found.");
                return;
            }
            
            System.out.println("\n--- Your Notes ---");
            Arrays.sort(noteFiles, Comparator.comparing(File::lastModified).reversed());
            
            for (int i = 0; i < noteFiles.length; i++) {
                File file = noteFiles[i];
                String title = extractTitleFromFile(file);
                long fileSize = file.length();
                String modifiedDate = dateFormat.format(new Date(file.lastModified()));
                
                System.out.printf("%d. %s%n   File: %s | Size: %d bytes | Modified: %s%n",
                        i + 1, title, file.getName(), fileSize, modifiedDate);
            }
        } catch (Exception e) {
            System.err.println("Error listing notes: " + e.getMessage());
        }
    }

    /**
     * Read and display a note
     */
    private void readNote() {
        String filename = selectNoteFile("read");
        if (filename == null) return;
        
        Path filePath = Paths.get(NOTES_DIR, filename);
        
        try {
            String content = Files.readString(filePath);
            System.out.println("\n--- Note Content ---");
            System.out.println(content);
        } catch (IOException e) {
            System.err.println("Error reading note: " + e.getMessage());
        }
    }

    /**
     * Edit an existing note
     */
    private void editNote() {
        String filename = selectNoteFile("edit");
        if (filename == null) return;
        
        Path filePath = Paths.get(NOTES_DIR, filename);
        
        try {
            String currentContent = Files.readString(filePath);
            System.out.println("\n--- Current Note Content ---");
            System.out.println(currentContent);
            
            System.out.println("\n--- Edit Options ---");
            System.out.println("1. Replace entire content");
            System.out.println("2. Append to existing content");
            System.out.print("Choose option (1-2): ");
            
            int editChoice = getMenuChoice();
            
            System.out.println("Enter new content (type 'END_NOTE' on a new line to finish):");
            StringBuilder newContent = new StringBuilder();
            String line;
            
            while (scanner.hasNextLine()) {
                line = scanner.nextLine();
                if ("END_NOTE".equals(line)) {
                    break;
                }
                newContent.append(line).append(System.lineSeparator());
            }
            
            String finalContent;
            if (editChoice == 2) {
                // Extract original title and created date
                String[] lines = currentContent.split(System.lineSeparator());
                String title = lines.length > 0 ? lines[0] : "Title: Unknown";
                String created = lines.length > 1 ? lines[1] : "Created: Unknown";
                
                finalContent = String.format("%s%n%s%nModified: %s%n%n%s%n--- Appended Content ---%n%s",
                        title, created, dateFormat.format(new Date()),
                        currentContent.substring(currentContent.indexOf('\n', currentContent.indexOf('\n') + 1) + 1),
                        newContent.toString());
            } else {
                // Extract title from filename
                String title = filename.substring(0, filename.lastIndexOf('.'));
                finalContent = String.format("Title: %s%nModified: %s%n%n%s",
                        title, dateFormat.format(new Date()), newContent.toString());
            }
            
            Files.write(filePath, finalContent.getBytes());
            System.out.println("Note updated successfully.");
            
        } catch (IOException e) {
            System.err.println("Error editing note: " + e.getMessage());
        }
    }

    /**
     * Delete a note
     */
    private void deleteNote() {
        String filename = selectNoteFile("delete");
        if (filename == null) return;
        
        System.out.print("Are you sure you want to delete this note? (y/N): ");
        String confirmation = scanner.nextLine().trim().toLowerCase();
        
        if (!confirmation.equals("y") && !confirmation.equals("yes")) {
            System.out.println("Deletion cancelled.");
            return;
        }
        
        Path filePath = Paths.get(NOTES_DIR, filename);
        
        try {
            Files.delete(filePath);
            System.out.println("Note deleted successfully.");
        } catch (IOException e) {
            System.err.println("Error deleting note: " + e.getMessage());
        }
    }

    /**
     * Search through notes for specific content
     */
    private void searchNotes() {
        System.out.print("Enter search term: ");
        String searchTerm = scanner.nextLine().trim().toLowerCase();
        
        if (searchTerm.isEmpty()) {
            System.out.println("Search term cannot be empty.");
            return;
        }
        
        try {
            File notesDirectory = new File(NOTES_DIR);
            File[] noteFiles = notesDirectory.listFiles((dir, name) -> name.endsWith(FILE_EXTENSION));
            
            if (noteFiles == null || noteFiles.length == 0) {
                System.out.println("No notes to search.");
                return;
            }
            
            List<String> matchingNotes = new ArrayList<>();
            
            for (File file : noteFiles) {
                try {
                    String content = Files.readString(file.toPath()).toLowerCase();
                    if (content.contains(searchTerm) || file.getName().toLowerCase().contains(searchTerm)) {
                        matchingNotes.add(file.getName());
                    }
                } catch (IOException e) {
                    System.err.println("Error reading file " + file.getName() + ": " + e.getMessage());
                }
            }
            
            if (matchingNotes.isEmpty()) {
                System.out.println("No notes found containing: " + searchTerm);
            } else {
                System.out.println("\n--- Search Results ---");
                System.out.println("Found " + matchingNotes.size() + " note(s) containing: " + searchTerm);
                for (int i = 0; i < matchingNotes.size(); i++) {
                    System.out.println((i + 1) + ". " + matchingNotes.get(i));
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error during search: " + e.getMessage());
        }
    }

    /**
     * Helper method to select a note file
     */
    private String selectNoteFile(String action) {
        try {
            File notesDirectory = new File(NOTES_DIR);
            File[] noteFiles = notesDirectory.listFiles((dir, name) -> name.endsWith(FILE_EXTENSION));
            
            if (noteFiles == null || noteFiles.length == 0) {
                System.out.println("No notes available to " + action + ".");
                return null;
            }
            
            System.out.println("\n--- Select Note to " + action.substring(0, 1).toUpperCase() + action.substring(1) + " ---");
            for (int i = 0; i < noteFiles.length; i++) {
                String title = extractTitleFromFile(noteFiles[i]);
                System.out.println((i + 1) + ". " + title + " (" + noteFiles[i].getName() + ")");
            }
            
            System.out.print("Enter note number (1-" + noteFiles.length + "): ");
            int choice = getMenuChoice();
            
            if (choice < 1 || choice > noteFiles.length) {
                System.out.println("Invalid selection.");
                return null;
            }
            
            return noteFiles[choice - 1].getName();
            
        } catch (Exception e) {
            System.err.println("Error selecting note: " + e.getMessage());
            return null;
        }
    }

    /**
     * Extract title from the first line of a note file
     */
    private String extractTitleFromFile(File file) {
        try {
            List<String> lines = Files.readAllLines(file.toPath());
            if (!lines.isEmpty() && lines.get(0).startsWith("Title: ")) {
                return lines.get(0).substring(7); // Remove "Title: " prefix
            }
        } catch (IOException e) {
            // Fall back to filename if can't read file
        }
        
        // Fall back to filename without extension
        String filename = file.getName();
        return filename.substring(0, filename.lastIndexOf('.'));
    }

    /**
     * Sanitize filename to remove invalid characters
     */
    private String sanitizeFilename(String filename) {
        return filename.replaceAll("[^a-zA-Z0-9\\-_\\s]", "")
                      .replaceAll("\\s+", "_")
                      .trim();
    }
}