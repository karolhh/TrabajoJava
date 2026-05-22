package com.QuizApplication.app.controller;

import com.QuizApplication.app.model.Entrenador;
import com.QuizApplication.app.repository.EntrenadorRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/entrenadores")
public class EntrenadorController {

    @Autowired
    private EntrenadorRepository entrenadorRepository;

    // Listar todos
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("entrenadores", entrenadorRepository.findAll());
        return "entrenadores";
    }

    // Mostrar formulario para crear
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("entrenador", new Entrenador());
        return "entrenador-form";
    }

    // Guardar nuevo
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Entrenador entrenador, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "entrenador-form";
        }
        entrenadorRepository.save(entrenador);
        return "redirect:/entrenadores";
    }

    // Mostrar formulario para editar
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        Entrenador entrenador = entrenadorRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));
        model.addAttribute("entrenador", entrenador);
        return "entrenador-form";
    }

    // Actualizar
    @PostMapping("/actualizar/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute Entrenador entrenador, BindingResult result) {
        if (result.hasErrors()) {
            return "entrenador-form";
        }
        entrenador.setId(id);
        entrenadorRepository.save(entrenador);
        return "redirect:/entrenadores";
    }

    // Ver detalle
    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Model model) {
        Entrenador entrenador = entrenadorRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));
        model.addAttribute("entrenador", entrenador);
        return "entrenador-detalle";
    }

    // Eliminar
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        entrenadorRepository.deleteById(id);
        return "redirect:/entrenadores";
    }
}