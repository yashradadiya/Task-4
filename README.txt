NotesManager

A simple text-based Notes Manager application written in Java.
This program allows users to create, view, update, delete, and search
notes directly from the command line. Each note is stored as a plain
text file inside a notes/ directory.

------------------------------------------------------------------------

Features

-   Create Notes: Add new notes with titles, timestamps, and content.
-   Read Notes: List and open existing notes.
-   Update Notes: Edit the content of an existing note.
-   Delete Notes: Permanently remove a note.
-   Search Notes: Find notes by title or keywords in the content.
-   Auto Organization: Each note is saved as a .txt file with a clean
    filename format.

------------------------------------------------------------------------

Project Structure

    NotesManager.java   # Main application code
    notes/              # Directory where all notes are stored

Each note file format:

    Title: My First Note
    Created: 2025-09-28 21:10:45

    This is the body of the note.

------------------------------------------------------------------------

Requirements

-   Java 8 or later
-   Command-line interface (terminal / command prompt)

------------------------------------------------------------------------

How to Run

1.  Compile the program

        javac NotesManager.java

2.  Run the program

        java NotesManager

3.  The program will create a folder called notes/ (if it doesn’t exist)
    and start the interactive menu.

------------------------------------------------------------------------

Usage

When running, you’ll be presented with a menu of options such as:

1.  Create a new note
2.  View all notes
3.  Edit a note
4.  Delete a note
5.  Search notes
6.  Exit

Follow the prompts to manage your notes.

------------------------------------------------------------------------

Future Improvements

-   Add password protection or encryption for notes
-   Support for categories/tags
-   Export/import functionality
-   GUI-based version

------------------------------------------------------------------------

License

This project is open-source and free to use.
You may modify and distribute it under your preferred license.
