package com.example.library.cli;

import com.example.library.db.Database;
import com.example.library.model.Book;
import com.example.library.model.Loan;
import com.example.library.model.Member;
import com.example.library.service.LibraryService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class LibraryCli {
    private final LibraryService service;
    private final Scanner scanner = new Scanner(System.in);

    public LibraryCli(Database database) {
        this.service = new LibraryService(database);
    }

    public void run() {
        System.out.println("=== Library Management System (SQLite + JDBC) ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Choose option");
            try {
                switch (choice) {
                    case "1" -> addBook();
                    case "2" -> listBooks();
                    case "3" -> searchBooks();
                    case "4" -> addMember();
                    case "5" -> listMembers();
                    case "6" -> borrowBook();
                    case "7" -> returnBook();
                    case "8" -> listActiveLoans();
                    case "9" -> deleteBook();
                    case "10" -> deleteMember();
                    case "0" -> running = false;
                    default -> System.out.println("Invalid choice");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1) Add book");
        System.out.println("2) List books");
        System.out.println("3) Search books");
        System.out.println("4) Add member");
        System.out.println("5) List members");
        System.out.println("6) Borrow book");
        System.out.println("7) Return book");
        System.out.println("8) List active loans");
        System.out.println("9) Delete book");
        System.out.println("10) Delete member");
        System.out.println("0) Exit");
    }

    private String prompt(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    private void addBook() throws SQLException {
        String title = prompt("Title");
        String author = prompt("Author");
        String isbn = prompt("ISBN");
        int copies = Integer.parseInt(prompt("Total copies"));
        Book b = service.addBook(title, author, isbn, copies);
        System.out.println("Added: " + b);
    }

    private void listBooks() throws SQLException {
        List<Book> books = service.listBooks();
        if (books.isEmpty()) System.out.println("No books");
        books.forEach(System.out::println);
    }

    private void searchBooks() throws SQLException {
        String q = prompt("Query");
        List<Book> books = service.searchBooks(q);
        if (books.isEmpty()) System.out.println("No results");
        books.forEach(System.out::println);
    }

    private void addMember() throws SQLException {
        String name = prompt("Name");
        String email = prompt("Email");
        Member m = service.addMember(name, email);
        System.out.println("Added: " + m);
    }

    private void listMembers() throws SQLException {
        List<Member> ms = service.listMembers();
        if (ms.isEmpty()) System.out.println("No members");
        ms.forEach(System.out::println);
    }

    private void borrowBook() throws SQLException {
        int bookId = Integer.parseInt(prompt("Book ID"));
        int memberId = Integer.parseInt(prompt("Member ID"));
        Loan loan = service.borrowBook(bookId, memberId);
        System.out.println("Loan created: " + loan);
    }

    private void returnBook() throws SQLException {
        int bookId = Integer.parseInt(prompt("Book ID"));
        int memberId = Integer.parseInt(prompt("Member ID"));
        service.returnBook(bookId, memberId);
        System.out.println("Book returned");
    }

    private void listActiveLoans() throws SQLException {
        List<Loan> loans = service.listActiveLoans();
        if (loans.isEmpty()) System.out.println("No active loans");
        loans.forEach(System.out::println);
    }

    private void deleteBook() throws SQLException {
        int id = Integer.parseInt(prompt("Book ID"));
        service.deleteBook(id);
        System.out.println("Deleted book " + id);
    }

    private void deleteMember() throws SQLException {
        int id = Integer.parseInt(prompt("Member ID"));
        service.deleteMember(id);
        System.out.println("Deleted member " + id);
    }
}


