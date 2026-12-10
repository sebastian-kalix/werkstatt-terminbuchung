package dev.werkstatt.leistung;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LeistungDatenValidierungTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    private Set<String> fehlerhafteFelder(LeistungDaten daten) {
        return validator.validate(daten).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());
    }

    private static LeistungDaten gueltig() {
        return new LeistungDaten("Ölwechsel", 30, new BigDecimal("89.00"), true);
    }

    @Test
    void gueltigeDatenHabenKeineFehler() {
        assertThat(fehlerhafteFelder(gueltig())).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {15, 45, 120, 480})
    void dauerImViertelstundentaktZwischen15Und480IstGueltig(int minuten) {
        LeistungDaten daten = gueltig();
        daten.setDauerMinuten(minuten);
        assertThat(fehlerhafteFelder(daten)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 10, 20, 44, 495, 500})
    void ungueltigeDauerWirdAbgelehnt(int minuten) {
        LeistungDaten daten = gueltig();
        daten.setDauerMinuten(minuten);
        assertThat(fehlerhafteFelder(daten)).containsExactly("dauerMinuten");
    }

    @Test
    void fehlendeDauerWirdAbgelehnt() {
        LeistungDaten daten = gueltig();
        daten.setDauerMinuten(null);
        assertThat(fehlerhafteFelder(daten)).containsExactly("dauerMinuten");
    }

    @Test
    void leererNameWirdAbgelehnt() {
        LeistungDaten daten = gueltig();
        daten.setName("   ");
        assertThat(fehlerhafteFelder(daten)).containsExactly("name");
    }

    @Test
    void nameMitMehrAls100ZeichenWirdAbgelehnt() {
        LeistungDaten daten = gueltig();
        daten.setName("x".repeat(101));
        assertThat(fehlerhafteFelder(daten)).containsExactly("name");
        daten.setName("x".repeat(100));
        assertThat(fehlerhafteFelder(daten)).isEmpty();
    }

    @Test
    void negativerPreisWirdAbgelehnt() {
        LeistungDaten daten = gueltig();
        daten.setPreis(new BigDecimal("-0.01"));
        assertThat(fehlerhafteFelder(daten)).containsExactly("preis");
    }

    @Test
    void preisNullIstErlaubt() {
        LeistungDaten daten = gueltig();
        daten.setPreis(BigDecimal.ZERO);
        assertThat(fehlerhafteFelder(daten)).isEmpty();
    }

    @Test
    void preisMitDreiNachkommastellenWirdAbgelehnt() {
        LeistungDaten daten = gueltig();
        daten.setPreis(new BigDecimal("1.005"));
        assertThat(fehlerhafteFelder(daten)).containsExactly("preis");
    }
}
