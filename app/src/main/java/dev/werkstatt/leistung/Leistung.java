package dev.werkstatt.leistung;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Eine Leistung aus dem Katalog der Werkstatt, z. B. Ölwechsel. */
@Entity
@Table(name = "leistung")
public class Leistung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "dauer_minuten", nullable = false)
    private int dauerMinuten;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preis;

    @Column(nullable = false)
    private boolean aktiv = true;

    protected Leistung() {
        // für JPA
    }

    public Leistung(String name, int dauerMinuten, BigDecimal preis) {
        this.name = name;
        this.dauerMinuten = dauerMinuten;
        this.preis = preis;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getDauerMinuten() {
        return dauerMinuten;
    }

    public void setDauerMinuten(int dauerMinuten) {
        this.dauerMinuten = dauerMinuten;
    }

    public BigDecimal getPreis() {
        return preis;
    }

    public void setPreis(BigDecimal preis) {
        this.preis = preis;
    }

    public boolean isAktiv() {
        return aktiv;
    }

    public void setAktiv(boolean aktiv) {
        this.aktiv = aktiv;
    }
}
