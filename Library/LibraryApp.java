package library;

import java.io.*;
import java.util.*;

class Book {
    private String title;
    protected String author;
    protected int copies;

    Book() {
        title = "Unknown";
        author = "N/A";
        copies = 0;
    }

    Book(String t) {
        title = t.toUpperCase();
        author = "Unknown";
        copies = 1;
    }

    Book(String t, String a, int c) {
        title = t.toUpperCase();
        author = a;
        copies = c;
    }

    public String getTitle() { return title; }
}

class LibraryBook extends Book {
    private StringBuffer status = new StringBuffer("Available");

    LibraryBook(String t, String a, int c) { super(t, a, c); }

    public void issueBook() { status.append(" -> Issued"); }
    public void returnBook() { status.append(" -> Returned"); }
    public String getStatus() { return status.toString(); }
}

class IssueThread extends Thread {
    LibraryBook b;
    IssueThread(LibraryBook b) { this.b = b; }

    public void run() {
        try {
            b.issueBook();
            sleep(300);
            b.returnBook();
        } catch (Exception e) {}
    }
}

public class LibraryApp {
    public static void main(String[] args) {
        ArrayList<LibraryBook> list = new ArrayList<>();
        list.add(new LibraryBook("Java", "James", 3));
        list.add(new LibraryBook("Python", "Guido", 2));
        list.add(new LibraryBook("C++", "Bjarne", 4));

        // Lambda: Show books with more than 2 copies
        list.stream().filter(b -> b.copies > 2)
                .forEach(b -> System.out.println("Popular: " + b.getTitle()));

        try {
            FileWriter fw = new FileWriter("libraryreport.txt");

            for (LibraryBook b : list) {
                IssueThread t = new IssueThread(b);
                t.start();
                t.join();
                fw.write(b.getTitle() + " : " + b.getStatus() + "\n");
            }

            fw.close();
            System.out.println("Library File Created!");
        }
        catch(Exception e){ System.out.println("Error: " + e); }
    }
}
