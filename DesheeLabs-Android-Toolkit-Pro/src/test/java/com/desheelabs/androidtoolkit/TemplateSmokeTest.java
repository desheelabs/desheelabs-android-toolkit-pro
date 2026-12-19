package com.desheelabs.androidtoolkit;

import java.util.HashSet;

public final class TemplateSmokeTest {
    public static void main(String[] args) {
        var names = new HashSet<String>();
        for (var template : TemplateCatalog.ALL) {
            if (!names.add(template.title())) throw new AssertionError("Duplicate title");
            String output = template.render("com.desheelabs.sample", "DemoScreen");
            if (output.isBlank() || output.contains("@NAME@") || output.contains("@PACKAGE@"))
                throw new AssertionError("Incomplete output: " + template.title());
            if (template.displayFile("DemoScreen").contains("@NAME@"))
                throw new AssertionError("Invalid filename");
            if (output.startsWith("package ") && !output.startsWith("package com.desheelabs.sample"))
                throw new AssertionError("Wrong package");
        }
        for (String pkg : new String[]{"", "com..app", "com.class", "../unsafe", "com.bad-name", "com.app."}) {
            try { TemplateCatalog.validate(pkg, "Example"); throw new AssertionError("Accepted " + pkg); }
            catch (IllegalArgumentException expected) { }
        }
        for (String name : new String[]{"", "lowercase", "foo/bar", "A-B", "class"}) {
            try { TemplateCatalog.validate("com.example", name); throw new AssertionError("Accepted " + name); }
            catch (IllegalArgumentException expected) { }
        }
        System.out.println("PASS: " + names.size() + " templates, valid substitutions and invalid input rejection.");
    }
}
