package com.lancsbox.translator;

import com.lancsbox.translator.ui.SearchWindow;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SearchWindow window = new SearchWindow();
            window.setVisible(true);
        });
    }
}
