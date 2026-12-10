package dev.werkstatt.leistung;

public class NameBereitsVergebenException extends RuntimeException {

    public NameBereitsVergebenException(String name) {
        super("Eine Leistung mit dem Namen „" + name + "“ existiert bereits.");
    }
}
