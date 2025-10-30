package com.example.library;

import com.example.library.cli.LibraryCli;
import com.example.library.db.Database;
import com.example.library.gui.LibraryApp;

public class Main {
    public static void main(String[] args) {
        Database database = new Database("library.db");
        database.migrate();

        boolean useGui = args != null && args.length > 0 && "gui".equalsIgnoreCase(args[0]);
        if (useGui) {
            javax.swing.SwingUtilities.invokeLater(() -> new LibraryApp(database).setVisible(true));
        } else {
            LibraryCli cli = new LibraryCli(database);
            cli.run();
        }
    }
}


