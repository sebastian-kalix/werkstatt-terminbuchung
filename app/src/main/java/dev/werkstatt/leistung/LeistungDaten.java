package dev.werkstatt.leistung;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Eingabedaten einer Leistung, gemeinsam genutzt von Formular und REST-API. */
public class LeistungDaten {

    @NotBlank(message = "Bitte einen Namen angeben.")
    @Size(max = 100, message = "Der Name darf höchstens 100 Zeichen lang sein.")
    private String name;

    @NotNull(message = "Bitte eine Dauer angeben.")
    @Min(value = 15, message = "Die Dauer muss mindestens 15 Minuten betragen.")
    @Max(value = 480, message = "Die Dauer darf höchstens 480 Minuten betragen.")
    @Viertelstundentakt
    private Integer dauerMinuten;

    @NotNull(message = "Bitte einen Preis angeben.")
    @DecimalMin(value = "0.00", message = "Der Preis darf nicht negativ sein.")
    @Digits(integer = 8, fraction = 2, message = "Der Preis darf höchstens 2 Nachkommastellen haben.")
    private BigDecimal preis;

    private Boolean aktiv = Boolean.TRUE;

    public LeistungDaten() {
    }

    public LeistungDaten(String name, Integer dauerMinuten, BigDecimal preis, Boolean aktiv) {
        this.name = name;
        this.dauerMinuten = dauerMinuten;
        this.preis = preis;
        this.aktiv = aktiv;
    }

    public static LeistungDaten von(Leistung leistung) {
        return new LeistungDaten(leistung.getName(), leistung.getDauerMinuten(),
                leistung.getPreis(), leistung.isAktiv());
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getDauerMinuten() {
        return dauerMinuten;
    }

    public void setDauerMinuten(Integer dauerMinuten) {
        this.dauerMinuten = dauerMinuten;
    }

    public BigDecimal getPreis() {
        return preis;
    }

    public void setPreis(BigDecimal preis) {
        this.preis = preis;
    }

    public Boolean getAktiv() {
        return aktiv;
    }

    public void setAktiv(Boolean aktiv) {
        this.aktiv = aktiv;
    }
}
