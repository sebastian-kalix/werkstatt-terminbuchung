package dev.werkstatt.api;

import dev.werkstatt.leistung.Leistung;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(name = "Leistung", description = "Eine Leistung aus dem Katalog der Werkstatt")
public record LeistungDto(
        @Schema(example = "1") Long id,
        @Schema(example = "Ölwechsel") String name,
        @Schema(example = "30", description = "Dauer in Minuten") int dauerMinuten,
        @Schema(example = "89.00", description = "Preis in Euro") BigDecimal preis,
        @Schema(example = "true") boolean aktiv) {

    static LeistungDto von(Leistung leistung) {
        return new LeistungDto(leistung.getId(), leistung.getName(), leistung.getDauerMinuten(),
                leistung.getPreis(), leistung.isAktiv());
    }
}
