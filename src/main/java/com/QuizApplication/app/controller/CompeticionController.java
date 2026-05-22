package com.QuizApplication.app.controller;

import com.QuizApplication.app.model.Competicion;
import com.QuizApplication.app.repository.CompeticionRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/competiciones")
public class CompeticionController {

    @Autowired
    private CompeticionRepository competicionRepository;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("competiciones", competicionRepository.findAll());
        return "competiciones";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("competicion", new Competicion());
        return "competicion-form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Competicion competicion, BindingResult result) {
        if (result.hasErrors()) {
            return "competicion-form";
        }
        competicionRepository.save(competicion);
        return "redirect:/competiciones";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        Competicion competicion = competicionRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));
        model.addAttribute("competicion", competicion);
        return "competicion-form";
    }

    @PostMapping("/actualizar/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute Competicion competicion, BindingResult result) {
        if (result.hasErrors()) {
            return "competicion-form";
        }
        competicion.setId(id);
        competicionRepository.save(competicion);
        return "redirect:/competiciones";
    }

    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Model model) {
        Competicion competicion = competicionRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));
        model.addAttribute("competicion", competicion);
        return "competicion-detalle";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        competicionRepository.deleteById(id);
        return "redirect:/competiciones";
    }
}