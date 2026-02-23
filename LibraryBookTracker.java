import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class LibraryBookTracker {

    public static void main(String[] args) {

        int validRecords = 0;
        int searchResults = 0;
        int booksAdded = 0;
        int errors = 0;

        File catalog = null;

        try {
            
            if (args.length < 2) {
                throw new InsufficientArgumentsException("Not enough arguments.");
            }

            if (!args[0].endsWith(".txt")) {
                throw new InvalidFileNameException("File name must end with .txt");
            }

            catalog = new File(args[0]);

            if (catalog.getParentFile() != null) {
                catalog.getParentFile().mkdirs();
            }

            if (!catalog.exists()) {
                catalog.createNewFile();
            }

            ArrayList<Book> books = new ArrayList<>();

            BufferedReader reader = new BufferedReader(new FileReader(catalog));
            String line;

            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = line.split(":");
                    if (parts.length != 4) {
                        throw new MalformedBookEntryException("Wrong book format");
                    }

                    String title = parts[0].trim();
                    String author = parts[1].trim();
                    String isbn = parts[2].trim();
                    int copies = Integer.parseInt(parts[3].trim());

                    if (title.isEmpty() || author.isEmpty()) {
                        throw new MalformedBookEntryException("Title or Author is empty");
                    }

                    if (!isValidISBN(isbn)) {
                        throw new InvalidISBNException("ISBN must be 13 digits");
                    }

                    if (copies <= 0) {
                        throw new MalformedBookEntryException("Copies must be > 0");
                    }

                    books.add(new Book(title, author, isbn, copies));
                    validRecords++;

                } catch (Exception e) {
                    errors++;
                    logError(catalog, line, e);
                }
            }
            reader.close();

            System.out.printf("%-30s %-20s %-15s %5s%n",
                    "Title", "Author", "ISBN", "Copies");

            String operation = args[1];

            if (operation.length() == 13 && isValidISBN(operation)) {

                int count = 0;
                for (Book b : books) {
                    if (b.isbn.equals(operation)) {
                        count++;
                    }
                }

                if (count > 1) {
                    DuplicateISBNException ex =
                            new DuplicateISBNException("Duplicate ISBN found: " + operation);
                    errors++;
                    logError(catalog, operation, ex);
                } else {
                    for (Book b : books) {
                        if (b.isbn.equals(operation)) {
                            printBook(b);
                            searchResults++;
                        }
                    }
                }
            }
            else if (operation.contains(":")) {
                try {
                    String[] p = operation.split(":");
                    if (p.length != 4) {
                        throw new MalformedBookEntryException("Wrong book format");
                    }

                    String title = p[0].trim();
                    String author = p[1].trim();
                    String isbn = p[2].trim();
                    int copies = Integer.parseInt(p[3].trim());

                    if (title.isEmpty() || author.isEmpty()) {
                        throw new MalformedBookEntryException("Title or Author is empty");
                    }

                    if (!isValidISBN(isbn)) {
                        throw new InvalidISBNException("ISBN must be 13 digits");
                    }

                    if (copies <= 0) {
                        throw new MalformedBookEntryException("Copies must be > 0");
                    }

                    books.add(new Book(title, author, isbn, copies));
                    booksAdded = 1;

                    Collections.sort(books, new Comparator<Book>() {
                        @Override
                        public int compare(Book b1, Book b2) {
                            return b1.title.compareToIgnoreCase(b2.title);
                        }
                    });
                    BufferedWriter writer = new BufferedWriter(new FileWriter(catalog));
                    for (Book b : books) {
                        writer.write(b.title + ":" + b.author + ":" + b.isbn + ":" + b.copies);
                        writer.newLine();
                    }
                    writer.close();

                    printBook(new Book(title, author, isbn, copies));

                } catch (Exception e) {
                    errors++;
                    logError(catalog, operation, e);
                }
            }
            else {
                for (Book b : books) {
                    if (b.title.toLowerCase().contains(operation.toLowerCase())) {
                        printBook(b);
                        searchResults++;
                    }
                }
            }

        } catch (Exception e) {
            errors++;
            if (catalog != null) {
                logError(catalog, "Program arguments", e);
            }
            System.out.println("ERROR: " + e.getMessage());
        }

        System.out.println();
        System.out.println("Number of valid records processed from the catalog file: " + validRecords);
        System.out.println("Number of search results: " + searchResults);
        System.out.println("Number of books added: " + booksAdded);
        System.out.println("Number of errors encountered: " + errors);

        System.out.println();
        System.out.println("Thank you for using the Library Book Tracker.");
    }

    static boolean isValidISBN(String isbn) {
        if (isbn.length() != 13) return false;
        for (int i = 0; i < isbn.length(); i++) {
            if (!Character.isDigit(isbn.charAt(i))) return false;
        }
        return true;
    }

    static void printBook(Book b) {
        System.out.printf("%-30s %-20s %-15s %5d%n",
                b.title, b.author, b.isbn, b.copies);
    }

    static void logError(File catalog, String text, Exception e) {
        try {
            File dir = (catalog.getParentFile() != null)
                    ? catalog.getParentFile()
                    : new File(".");
            BufferedWriter writer =
                    new BufferedWriter(new FileWriter(new File(dir, "errors.log"), true));
            writer.write(LocalDateTime.now() + " | " + text + " | " + e.getMessage());
            writer.newLine();
            writer.close();
        } catch (IOException ignored) {}
    }
}