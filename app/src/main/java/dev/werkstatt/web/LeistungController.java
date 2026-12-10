package dev.werkstatt.web;

import dev.werkstatt.leistung.Leistung;
import dev.werkstatt.leistung.LeistungDaten;
import dev.werkstatt.leistung.LeistungService;
import dev.werkstatt.leistung.NameBereitsVergebenException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/leistungen")
public class LeistungController {

    private static final String FORMULAR = "leistungen/formular";

    private final LeistungService service;

    public LeistungController(LeistungService service) {
        this.service = service;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("leistungen", service.alle());
        return "leistungen/liste";
    }

    @GetMapping("/neu")
    public String neu(Model model) {
        model.addAttribute("leistung", new LeistungDaten());
        model.addAttribute("leistungId", null);
        return FORMULAR;
    }

    @PostMapping
    public String anlegen(@Valid @ModelAttribute("leistung") LeistungDaten daten, BindingResult result,
                          Model model, RedirectAttributes redirect) {
        model.addAttribute("leistungId", null);
        if (result.hasErrors()) {
            return FORMULAR;
        }
        try {
            Leistung leistung = service.anlegen(daten);
            redirect.addFlashAttribute("erfolg", "Leistung „" + leistung.getName() + "“ wurde angelegt.");
            return "redirect:/leistungen";
        } catch (NameBereitsVergebenException e) {
            result.rejectValue("name", "vergeben", e.getMessage());
            return FORMULAR;
        }
    }

    @GetMapping("/{id}/bearbeiten")
    public String bearbeiten(@PathVariable Long id, Model model) {
        model.addAttribute("leistung", LeistungDaten.von(service.finde(id)));
        model.addAttribute("leistungId", id);
        return FORMULAR;
    }

    @PostMapping("/{id}")
    public String aendern(@PathVariable Long id, @Valid @ModelAttribute("leistung") LeistungDaten daten,
                          BindingResult result, Model model, RedirectAttributes redirect) {
        model.addAttribute("leistungId", id);
        if (daten.getAktiv() == null) {
            // nicht angehakte Checkbox
            daten.setAktiv(false);
        }
        if (result.hasErrors()) {
            return FORMULAR;
        }
        try {
            Leistung leistung = service.aendern(id, daten);
            redirect.addFlashAttribute("erfolg", "Leistung „" + leistung.getName() + "“ wurde gespeichert.");
            return "redirect:/leistungen";
        } catch (NameBereitsVergebenException e) {
            result.rejectValue("name", "vergeben", e.getMessage());
            return FORMULAR;
        }
    }

    @PostMapping("/{id}/deaktivieren")
    public String deaktivieren(@PathVariable Long id, RedirectAttributes redirect) {
        Leistung leistung = service.deaktivieren(id);
        redirect.addFlashAttribute("erfolg", "Leistung „" + leistung.getName() + "“ wurde deaktiviert.");
        return "redirect:/leistungen";
    }
}
