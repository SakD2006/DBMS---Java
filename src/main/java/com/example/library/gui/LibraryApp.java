package com.example.library.gui;

import com.example.library.db.Database;
import com.example.library.model.Book;
import com.example.library.model.Loan;
import com.example.library.model.Member;
import com.example.library.service.LibraryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class LibraryApp extends JFrame {
    private final LibraryService service;

    private JTable booksTable;
    private JTable membersTable;
    private JTable loansTable;

    public LibraryApp(Database database) {
        super("Library Management System");
        this.service = new LibraryService(database);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setContentPane(buildUi());
        refreshAll();
    }

    private JComponent buildUi() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Books", buildBooksPanel());
        tabs.addTab("Members", buildMembersPanel());
        tabs.addTab("Loans", buildLoansPanel());
        return tabs;
    }

    private JPanel buildBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        booksTable = new JTable(new DefaultTableModel(new Object[]{"ID","Title","Author","ISBN","Total","Available"}, 0));
        panel.add(new JScrollPane(booksTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField title = new JTextField(12);
        JTextField author = new JTextField(10);
        JTextField isbn = new JTextField(10);
        JTextField copies = new JTextField(4);
        JButton add = new JButton("Add Book");
        JButton delete = new JButton("Delete Selected");
        JTextField searchQ = new JTextField(12);
        JButton search = new JButton("Search");
        JButton refresh = new JButton("Refresh");

        actions.add(new JLabel("Title:")); actions.add(title);
        actions.add(new JLabel("Author:")); actions.add(author);
        actions.add(new JLabel("ISBN:")); actions.add(isbn);
        actions.add(new JLabel("Copies:")); actions.add(copies);
        actions.add(add);
        actions.add(delete);
        actions.add(new JLabel("Query:")); actions.add(searchQ); actions.add(search);
        actions.add(refresh);
        panel.add(actions, BorderLayout.NORTH);

        add.addActionListener(e -> runSafe(() -> {
            String t = title.getText().trim();
            String a = author.getText().trim();
            String i = isbn.getText().trim();
            int c = Integer.parseInt(copies.getText().trim());
            service.addBook(t, a, i, c);
            title.setText(""); author.setText(""); isbn.setText(""); copies.setText("");
            refreshBooks();
        }));

        delete.addActionListener(e -> runSafe(() -> {
            int row = booksTable.getSelectedRow();
            if (row >= 0) {
                int id = (int) booksTable.getValueAt(row, 0);
                service.deleteBook(id);
                refreshBooks();
            }
        }));

        search.addActionListener(e -> runSafe(() -> {
            String q = searchQ.getText().trim();
            List<Book> books = service.searchBooks(q);
            fillBooks(books);
        }));

        refresh.addActionListener(e -> runSafe(this::refreshBooks));

        return panel;
    }

    private JPanel buildMembersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        membersTable = new JTable(new DefaultTableModel(new Object[]{"ID","Name","Email"}, 0));
        panel.add(new JScrollPane(membersTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField name = new JTextField(12);
        JTextField email = new JTextField(12);
        JButton add = new JButton("Add Member");
        JButton delete = new JButton("Delete Selected");
        JButton refresh = new JButton("Refresh");

        actions.add(new JLabel("Name:")); actions.add(name);
        actions.add(new JLabel("Email:")); actions.add(email);
        actions.add(add);
        actions.add(delete);
        actions.add(refresh);
        panel.add(actions, BorderLayout.NORTH);

        add.addActionListener(e -> runSafe(() -> {
            service.addMember(name.getText().trim(), email.getText().trim());
            name.setText(""); email.setText("");
            refreshMembers();
        }));

        delete.addActionListener(e -> runSafe(() -> {
            int row = membersTable.getSelectedRow();
            if (row >= 0) {
                int id = (int) membersTable.getValueAt(row, 0);
                service.deleteMember(id);
                refreshMembers();
            }
        }));

        refresh.addActionListener(e -> runSafe(this::refreshMembers));

        return panel;
    }

    private JPanel buildLoansPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        loansTable = new JTable(new DefaultTableModel(new Object[]{"ID","Book ID","Member ID","Loan Date","Return Date"}, 0));
        panel.add(new JScrollPane(loansTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField bookId = new JTextField(5);
        JTextField memberId = new JTextField(5);
        JButton borrow = new JButton("Borrow");
        JButton ret = new JButton("Return");
        JButton refresh = new JButton("Refresh");

        actions.add(new JLabel("Book ID:")); actions.add(bookId);
        actions.add(new JLabel("Member ID:")); actions.add(memberId);
        actions.add(borrow);
        actions.add(ret);
        actions.add(refresh);
        panel.add(actions, BorderLayout.NORTH);

        borrow.addActionListener(e -> runSafe(() -> {
            int b = Integer.parseInt(bookId.getText().trim());
            int m = Integer.parseInt(memberId.getText().trim());
            service.borrowBook(b, m);
            refreshAll();
        }));

        ret.addActionListener(e -> runSafe(() -> {
            int b = Integer.parseInt(bookId.getText().trim());
            int m = Integer.parseInt(memberId.getText().trim());
            service.returnBook(b, m);
            refreshAll();
        }));

        refresh.addActionListener(e -> runSafe(this::refreshLoans));

        return panel;
    }

    private void refreshAll() {
        runSafe(() -> { refreshBooks(); refreshMembers(); refreshLoans(); });
    }

    private void refreshBooks() throws Exception {
        fillBooks(service.listBooks());
    }

    private void fillBooks(List<Book> books) {
        DefaultTableModel model = (DefaultTableModel) booksTable.getModel();
        model.setRowCount(0);
        for (Book b : books) {
            model.addRow(new Object[]{b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(), b.getTotalCopies(), b.getAvailableCopies()});
        }
    }

    private void refreshMembers() throws Exception {
        List<Member> members = service.listMembers();
        DefaultTableModel model = (DefaultTableModel) membersTable.getModel();
        model.setRowCount(0);
        for (Member m : members) {
            model.addRow(new Object[]{m.getId(), m.getName(), m.getEmail()});
        }
    }

    private void refreshLoans() throws Exception {
        List<Loan> loans = service.listActiveLoans();
        DefaultTableModel model = (DefaultTableModel) loansTable.getModel();
        model.setRowCount(0);
        for (Loan l : loans) {
            model.addRow(new Object[]{l.getId(), l.getBookId(), l.getMemberId(), String.valueOf(l.getLoanDate()), l.getReturnDate()});
        }
    }

    private void runSafe(Action action) {
        try {
            action.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @FunctionalInterface
    interface Action { void run() throws Exception; }
}


