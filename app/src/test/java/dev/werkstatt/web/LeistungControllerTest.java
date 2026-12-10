package dev.werkstatt.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import dev.werkstatt.TestcontainersConfiguration;
import dev.werkstatt.leistung.Leistung;
import dev.werkstatt.leistung.LeistungDaten;
import dev.werkstatt.leistung.LeistungService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class LeistungControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LeistungService service;

    @Test
    void listeZeigtStartdatenMitTestIds() throws Exception {
        Leistung oelwechsel = service.alle().stream()
                .filter(l -> l.getName().equals("Ölwechsel")).findFirst().orElseThrow();
        long id = oelwechsel.getId();

        mockMvc.perform(get("/leistungen"))
                .andExpect(status().isOk())
                .andExpect(view().name("leistungen/liste"))
                .andExpect(content().string(containsString("data-testid=\"services-table\"")))
                .andExpect(content().string(containsString("data-testid=\"service-row-" + id + "\"")))
                .andExpect(content().string(containsString(
                        "data-testid=\"service-name-" + id + "\">Ölwechsel<")))
                .andExpect(content().string(containsString(
                        "data-testid=\"service-duration-" + id + "\">30<")))
                .andExpect(content().string(containsString(
                        "data-testid=\"service-price-" + id + "\">89,00 €<")))
                .andExpect(content().string(containsString("data-testid=\"service-deactivate-" + id + "\"")))
                .andExpect(content().string(containsString("data-testid=\"service-new\"")));
    }

    @Test
    void startseiteVerlinktLeistungskatalog() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-testid=\"nav-services\"")))
                .andExpect(content().string(containsString("data-testid=\"home-services\"")));
    }

    @Test
    void neuZeigtLeeresFormularOhneAktivCheckbox() throws Exception {
        mockMvc.perform(get("/leistungen/neu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-testid=\"input-name\"")))
                .andExpect(content().string(containsString("data-testid=\"input-dauerMinuten\"")))
                .andExpect(content().string(containsString("data-testid=\"input-preis\"")))
                .andExpect(content().string(containsString("data-testid=\"service-save\"")))
                .andExpect(content().string(not(containsString("data-testid=\"input-aktiv\""))));
    }

    @Test
    void anlegenMitGueltigenDatenLeitetUmUndZeigtErfolgsmeldung() throws Exception {
        mockMvc.perform(post("/leistungen")
                        .param("name", "Bremsenservice")
                        .param("dauerMinuten", "90")
                        .param("preis", "159.90"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/leistungen"))
                .andExpect(flash().attribute("erfolg", "Leistung „Bremsenservice“ wurde angelegt."));

        assertThat(service.alle()).extracting(Leistung::getName).contains("Bremsenservice");
    }

    @Test
    void erfolgsmeldungWirdInListeAngezeigt() throws Exception {
        mockMvc.perform(get("/leistungen").flashAttr("erfolg", "Gespeichert."))
                .andExpect(content().string(containsString("data-testid=\"message-success\"")))
                .andExpect(content().string(containsString("Gespeichert.")));
    }

    @Test
    void anlegenMitUngueltigenDatenZeigtFehlerJeFeld() throws Exception {
        mockMvc.perform(post("/leistungen")
                        .param("name", "")
                        .param("dauerMinuten", "20")
                        .param("preis", "-5"))
                .andExpect(status().isOk())
                .andExpect(view().name("leistungen/formular"))
                .andExpect(model().attributeHasFieldErrors("leistung", "name", "dauerMinuten", "preis"))
                .andExpect(content().string(containsString("data-testid=\"error-name\"")))
                .andExpect(content().string(containsString("data-testid=\"error-dauerMinuten\"")))
                .andExpect(content().string(containsString("data-testid=\"error-preis\"")))
                .andExpect(content().string(containsString("15-Minuten-Schritten")));
    }

    @Test
    void anlegenMitTextStattZahlZeigtVerstaendlichenFehler() throws Exception {
        mockMvc.perform(post("/leistungen")
                        .param("name", "Test")
                        .param("dauerMinuten", "abc")
                        .param("preis", "10"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bitte eine ganze Zahl eingeben.")));
    }

    @Test
    void anlegenMitVorhandenemNamenZeigtFehlerAmNamen() throws Exception {
        mockMvc.perform(post("/leistungen")
                        .param("name", "inspektion")
                        .param("dauerMinuten", "60")
                        .param("preis", "10"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrorCode("leistung", "name", "vergeben"))
                .andExpect(content().string(containsString("data-testid=\"error-name\"")));
    }

    @Test
    void bearbeitenZeigtVorhandeneWerteUndAktivCheckbox() throws Exception {
        Leistung leistung = service.anlegen(new LeistungDaten("Klimaservice", 60, new BigDecimal("99.00"), true));

        mockMvc.perform(get("/leistungen/{id}/bearbeiten", leistung.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"Klimaservice\"")))
                .andExpect(content().string(containsString("data-testid=\"input-aktiv\"")));
    }

    @Test
    void aendernSpeichertUndLeitetUm() throws Exception {
        Leistung leistung = service.anlegen(new LeistungDaten("Klimaservice", 60, new BigDecimal("99.00"), true));

        mockMvc.perform(post("/leistungen/{id}", leistung.getId())
                        .param("name", "Klimaservice Plus")
                        .param("dauerMinuten", "75")
                        .param("preis", "119.00")
                        .param("_aktiv", "on"))
                .andExpect(redirectedUrl("/leistungen"))
                .andExpect(flash().attribute("erfolg", "Leistung „Klimaservice Plus“ wurde gespeichert."));

        Leistung geladen = service.finde(leistung.getId());
        assertThat(geladen.getDauerMinuten()).isEqualTo(75);
        assertThat(geladen.isAktiv()).isFalse();
    }

    @Test
    void aendernMitFehlernBleibtImBearbeitenFormular() throws Exception {
        Leistung leistung = service.anlegen(new LeistungDaten("Klimaservice", 60, new BigDecimal("99.00"), true));

        mockMvc.perform(post("/leistungen/{id}", leistung.getId())
                        .param("name", "Klimaservice")
                        .param("dauerMinuten", "500")
                        .param("preis", "99"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Leistung bearbeiten")))
                .andExpect(content().string(containsString("data-testid=\"error-dauerMinuten\"")));
    }

    @Test
    void deaktivierenSetztStatusUndZeigtMeldung() throws Exception {
        Leistung leistung = service.anlegen(new LeistungDaten("Batterietest", 15, new BigDecimal("19.00"), true));

        mockMvc.perform(post("/leistungen/{id}/deaktivieren", leistung.getId()))
                .andExpect(redirectedUrl("/leistungen"))
                .andExpect(flash().attribute("erfolg", "Leistung „Batterietest“ wurde deaktiviert."));

        assertThat(service.finde(leistung.getId()).isAktiv()).isFalse();
    }

    @Test
    void unbekannteLeistungLiefert404() throws Exception {
        mockMvc.perform(get("/leistungen/{id}/bearbeiten", 999_999))
                .andExpect(status().isNotFound());
    }
}
