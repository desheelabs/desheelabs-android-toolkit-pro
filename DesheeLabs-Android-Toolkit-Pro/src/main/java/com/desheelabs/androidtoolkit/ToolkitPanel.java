package com.desheelabs.androidtoolkit;

import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.project.Project;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.Locale;

final class ToolkitPanel extends JPanel {
    private static final String ALL = "All categories";

    private final Project project;
    private final JTextField search = new JTextField();
    private final JComboBox<String> category = new JComboBox<>();
    private final DefaultListModel<TemplateCatalog.Template> results = new DefaultListModel<>();
    private final JList<TemplateCatalog.Template> templates = new JList<>(results);
    private final JTextField packageName = new JTextField("com.example.app");
    private final JTextField className = new JTextField("MainScreen");
    private final JTextArea preview = new JTextArea();
    private final JTextArea note = new JTextArea();
    private final JLabel count = new JLabel();
    private final JLabel filename = new JLabel(" ");
    private final JLabel status = new JLabel("Choose a template.");
    private final JButton copy = new JButton("Copy");
    private final JButton insert = new JButton("Insert at caret");
    private final JButton save = new JButton("Save file…");
    private boolean ready;

    ToolkitPanel(Project project) {
        super(new BorderLayout(8, 8));
        this.project = project;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        build();
        connect();
        filter();
    }

    private void build() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("DesheeLabs Android Toolkit");
        title.setFont(title.getFont().deriveFont(Font.BOLD, title.getFont().getSize2D() + 3));
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitle = new JLabel("Android development templates");
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(3));
        header.add(subtitle);
        add(header, BorderLayout.NORTH);

        category.addItem(ALL);
        TemplateCatalog.ALL.stream().map(TemplateCatalog.Template::category).distinct().forEach(category::addItem);
        search.setToolTipText("Search template names, categories or suggested filenames");
        templates.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        templates.setVisibleRowCount(5);
        templates.getAccessibleContext().setAccessibleName("Development templates");
        templates.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof TemplateCatalog.Template t) {
                    label.setText(t.title() + "  ·  " + t.category());
                    label.setToolTipText(t.note());
                }
                label.setBorder(BorderFactory.createEmptyBorder(4, 5, 4, 5));
                return label;
            }
        });

        JPanel filterPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        filterPanel.add(labeled("Search", search));
        filterPanel.add(labeled("Category", category));
        filterPanel.add(count);

        JPanel catalogue = new JPanel(new BorderLayout(5, 5));
        catalogue.add(filterPanel, BorderLayout.NORTH);
        catalogue.add(new JScrollPane(templates), BorderLayout.CENTER);

        JPanel input = new JPanel(new GridLayout(0, 1, 0, 5));
        input.add(labeled("Package", packageName));
        input.add(labeled("Class / screen", className));

        preview.setEditable(false);
        preview.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        preview.setTabSize(4);
        preview.setLineWrap(false);
        preview.getAccessibleContext().setAccessibleName("Generated code preview");
        filename.setFont(filename.getFont().deriveFont(Font.BOLD));

        note.setEditable(false);
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        note.setOpaque(false);
        note.setRows(3);
        note.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        note.setFont(UIManager.getFont("Label.font"));

        JPanel outputHeader = new JPanel(new BorderLayout(0, 5));
        outputHeader.add(input, BorderLayout.NORTH);
        outputHeader.add(filename, BorderLayout.SOUTH);
        JPanel output = new JPanel(new BorderLayout(5, 5));
        output.add(outputHeader, BorderLayout.NORTH);
        output.add(new JScrollPane(preview), BorderLayout.CENTER);
        JScrollPane noteScroll = new JScrollPane(note);
        noteScroll.setBorder(BorderFactory.createEmptyBorder());
        noteScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        output.add(noteScroll, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, catalogue, output);
        split.setContinuousLayout(true);
        split.setResizeWeight(0.28);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setDividerLocation(215);
        add(split, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEADING, 4, 2));
        controls.add(copy);
        controls.add(insert);
        controls.add(save);
        JPanel footer = new JPanel(new BorderLayout(4, 4));
        footer.add(controls, BorderLayout.NORTH);
        footer.add(status, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
        setMinimumSize(new Dimension(260, 300));
    }

    private JPanel labeled(String title, JComponent component) {
        JPanel row = new JPanel(new BorderLayout(6, 3));
        JLabel label = new JLabel(title);
        label.setLabelFor(component);
        row.add(label, BorderLayout.NORTH);
        row.add(component, BorderLayout.CENTER);
        return row;
    }

    private void connect() {
        onChange(search, this::filter);
        category.addActionListener(e -> filter());
        templates.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) refresh(); });
        onChange(packageName, this::refresh);
        onChange(className, this::refresh);
        copy.addActionListener(e -> copyCode());
        insert.addActionListener(e -> insertCode());
        save.addActionListener(e -> saveFile());
    }

    private static void onChange(JTextField field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { action.run(); }
            public void removeUpdate(DocumentEvent e) { action.run(); }
            public void changedUpdate(DocumentEvent e) { action.run(); }
        });
    }

    private void filter() {
        var previous = templates.getSelectedValue();
        String query = search.getText().strip().toLowerCase(Locale.ROOT);
        String selection = String.valueOf(category.getSelectedItem());
        results.clear();
        for (var t : TemplateCatalog.ALL) {
            if (!ALL.equals(selection) && !t.category().equals(selection)) continue;
            String haystack = (t.title() + " " + t.category() + " " + t.fileName()).toLowerCase(Locale.ROOT);
            if (haystack.contains(query)) results.addElement(t);
        }
        count.setText(results.size() + " templates");
        if (previous != null && results.contains(previous)) templates.setSelectedValue(previous, true);
        else if (!results.isEmpty()) templates.setSelectedIndex(0);
        else refresh();
    }

    private void refresh() {
        var selected = templates.getSelectedValue();
        ready = false;
        if (selected == null) {
            preview.setText("");
            filename.setText("No template selected");
            note.setText("");
            showStatus("No matching templates.");
        } else {
            note.setText(selected.note());
            note.setCaretPosition(0);
            try {
                preview.setText(selected.render(packageName.getText().strip(), className.getText().strip()));
                preview.setCaretPosition(0);
                filename.setText(selected.displayFile(className.getText().strip()));
                ready = true;
                showStatus("Preview ready.");
            } catch (IllegalArgumentException invalid) {
                preview.setText("");
                filename.setText("Check input");
                showStatus(invalid.getMessage());
            }
        }
        copy.setEnabled(ready);
        insert.setEnabled(ready);
        save.setEnabled(ready);
    }

    private void copyCode() {
        if (!ready) return;
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(preview.getText()), null);
            showStatus("Copied to clipboard.");
        } catch (Exception ex) {
            showStatus("Clipboard unavailable. Try again.");
        }
    }

    private void insertCode() {
        if (!ready || project.isDisposed()) return;
        Editor editor = FileEditorManager.getInstance(project).getSelectedTextEditor();
        if (editor == null || editor.isDisposed() || editor.isViewer() || !editor.getDocument().isWritable()) {
            showStatus("Open a writable text editor first.");
            return;
        }
        String code = preview.getText();
        try {
            WriteCommandAction.runWriteCommandAction(project, () -> {
                int offset = editor.getCaretModel().getOffset();
                editor.getDocument().insertString(offset, code);
                editor.getCaretModel().moveToOffset(offset + code.length());
            });
            showStatus("Inserted at caret. Use IDE Undo to revert.");
        } catch (RuntimeException ex) {
            showStatus("Could not insert code. Try Copy.");
        }
    }

    private void saveFile() {
        if (!ready) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save generated file");
        String base = project.getBasePath();
        if (base != null) chooser.setCurrentDirectory(new File(base));
        chooser.setSelectedFile(new File(chooser.getCurrentDirectory(),
                templates.getSelectedValue().displayFile(className.getText().strip())));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            Files.writeString(chooser.getSelectedFile().toPath(), preview.getText(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            showStatus("Saved " + chooser.getSelectedFile().getName());
        } catch (java.nio.file.FileAlreadyExistsException ex) {
            showStatus("File exists. Choose a different name; nothing overwritten.");
        } catch (IOException | SecurityException ex) {
            showStatus("Could not save file. Check the selected location.");
        }
    }

    private void showStatus(String message) {
        status.setText(message);
        status.setToolTipText(message);
    }
}
