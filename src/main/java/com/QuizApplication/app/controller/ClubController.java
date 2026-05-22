package com.QuizApplication.app.controller;

import com.QuizApplication.app.model.Club;
import com.QuizApplication.app.model.Jugador;
import com.QuizApplication.app.repository.ClubRepository;
import com.QuizApplication.app.repository.EntrenadorRepository;
import com.QuizApplication.app.repository.AsociacionRepository;
import com.QuizApplication.app.repository.CompeticionRepository;
import com.QuizApplication.app.repository.JugadorRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/clubes")
public class ClubController {

    @Autowired
    private ClubRepository clubRepository;

    @Autowired
    private EntrenadorRepository entrenadorRepository;

    @Autowired
    private AsociacionRepository asociacionRepository;

    @Autowired
    private CompeticionRepository competitionRepository;

    @Autowired
    private JugadorRepository jugadorRepository;

    // Listar todos los clubes
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("clubes", clubRepository.findAll());
        model.addAttribute("entrenadores", entrenadorRepository.findAll());
        model.addAttribute("asociaciones", asociacionRepository.findAll());
        model.addAttribute("competiciones", competitionRepository.findAll());
        model.addAttribute("jugadores", jugadorRepository.findAll());
        return "clubes";
    }

    // Mostrar formulario para crear nuevo club
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("club", new Club());
        model.addAttribute("entrenadores", entrenadorRepository.findAll());
        model.addAttribute("asociaciones", asociacionRepository.findAll());
        model.addAttribute("competiciones", competitionRepository.findAll());
        model.addAttribute("jugadores", jugadorRepository.findAll());
        return "club-form";
    }

    // Guardar nuevo club
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Club club, BindingResult result, Model model) {
        
        if (result.hasErrors()) {
            model.addAttribute("entrenadores", entrenadorRepository.findAll());
            model.addAttribute("asociaciones", asociacionRepository.findAll());
            model.addAttribute("competiciones", competitionRepository.findAll());
            model.addAttribute("jugadores", jugadorRepository.findAll());
            return "club-form";
        }
        
        // 🔧 CORRECCIÓN: Asignar el club a cada jugador seleccionado
        if (club.getJugadores() != null && !club.getJugadores().isEmpty()) {
            for (Jugador jugador : club.getJugadores()) {
                jugador.setClub(club);
            }
        }
        
        clubRepository.save(club);
        return "redirect:/clubes";
    }

    // Mostrar formulario para editar club
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        Club club = clubRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));
        model.addAttribute("club", club);
        model.addAttribute("entrenadores", entrenadorRepository.findAll());
        model.addAttribute("asociaciones", asociacionRepository.findAll());
        model.addAttribute("competiciones", competitionRepository.findAll());
        model.addAttribute("jugadores", jugadorRepository.findAll());
        return "club-form";
    }

    // Actualizar club existente
    @PostMapping("/actualizar/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute Club club, BindingResult result, Model model) {
        
        if (result.hasErrors()) {
            model.addAttribute("entrenadores", entrenadorRepository.findAll());
            model.addAttribute("asociaciones", asociacionRepository.findAll());
            model.addAttribute("competiciones", competitionRepository.findAll());
            model.addAttribute("jugadores", jugadorRepository.findAll());
            return "club-form";
        }
        
        Club existingClub = clubRepository.findById(id).orElseThrow();
        
        // Actualizar campos básicos
        existingClub.setNombre(club.getNombre());
        existingClub.setCiudad(club.getCiudad());
        existingClub.setAnioFundacion(club.getAnioFundacion());
        existingClub.setEntrenador(club.getEntrenador());
        existingClub.setAsociacion(club.getAsociacion());
        existingClub.setCompeticiones(club.getCompeticiones());
        
        // 🔧 CORRECCIÓN: Limpiar club antiguo de los jugadores existentes
        if (existingClub.getJugadores() != null && !existingClub.getJugadores().isEmpty()) {
            for (Jugador jugador : existingClub.getJugadores()) {
                jugador.setClub(null);
            }
        }
        
        // 🔧 CORRECCIÓN: Asignar el club a los nuevos jugadores seleccionados
        existingClub.setJugadores(club.getJugadores());
        if (club.getJugadores() != null && !club.getJugadores().isEmpty()) {
            for (Jugador jugador : club.getJugadores()) {
                jugador.setClub(existingClub);
            }
        }
        
        clubRepository.save(existingClub);
        return "redirect:/clubes";
    }

    // Ver detalle del club
    @GetMapping("/ver/{id}")
    public String ver(@PathVariable Long id, Model model) {
        Club club = clubRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));
        model.addAttribute("club", club);
        return "club-detalle";
    }

    // Eliminar club
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        Club club = clubRepository.findById(id).orElse(null);
        
        if (club != null) {
            // Limpiar relaciones antes de eliminar
            if (club.getJugadores() != null && !club.getJugadores().isEmpty()) {
                for (Jugador jugador : club.getJugadores()) {
                    jugador.setClub(null);
                }
            }
            club.getCompeticiones().clear();
            club.setEntrenador(null);
            club.setAsociacion(null);
            
            clubRepository.save(club);
            clubRepository.deleteById(id);
        }
        
        return "redirect:/clubes";
    }
}