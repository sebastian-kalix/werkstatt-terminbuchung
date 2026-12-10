package dev.werkstatt.leistung;

public class LeistungNichtGefundenException extends RuntimeException {

    public LeistungNichtGefundenException(Long id) {
        super("Leistung mit ID " + id + " wurde nicht gefunden.");
    }
}
