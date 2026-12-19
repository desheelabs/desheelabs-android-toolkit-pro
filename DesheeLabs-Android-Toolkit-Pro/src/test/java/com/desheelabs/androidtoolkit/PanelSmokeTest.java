package com.desheelabs.androidtoolkit;

import javax.swing.*;
import java.lang.reflect.Field;

public final class PanelSmokeTest {
    private static Object field(ToolkitPanel panel, String name) throws Exception {
        Field f = ToolkitPanel.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(panel);
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SwingUtilities.invokeAndWait(() -> {
            try {
                ToolkitPanel panel = new ToolkitPanel(null);
                JTextField search = (JTextField) field(panel, "search");
                JTextField name = (JTextField) field(panel, "className");
                JTextArea preview = (JTextArea) field(panel, "preview");
                JButton copy = (JButton) field(panel, "copy");
                DefaultListModel<?> list = (DefaultListModel<?>) field(panel, "results");
                if (list.size() != TemplateCatalog.ALL.size() || preview.getText().isBlank())
                    throw new AssertionError("Initial preview");
                search.setText("retrofit");
                if (list.size() != 1 || !preview.getText().contains("retrofit2.http.GET"))
                    throw new AssertionError("Search and preview");
                name.setText("ExampleService");
                if (!preview.getText().contains("interface ExampleService")) throw new AssertionError("Name substitution");
                name.setText("bad-name");
                if (copy.isEnabled() || !preview.getText().isEmpty()) throw new AssertionError("Invalid input");
                name.setText("ExampleService");
                search.setText("not a real template");
                if (list.size() != 0 || copy.isEnabled()) throw new AssertionError("Empty results");
                System.out.println("PASS: Swing initialization, search, live preview, invalid input and empty state.");
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });
    }
}
