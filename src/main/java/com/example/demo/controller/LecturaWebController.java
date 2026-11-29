package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Lectura;
import com.example.demo.service.LecturaService;

/**
 * Parte web del RF1: páginas HTML (Thymeleaf) para ver, registrar, editar y borrar lecturas de K+.
 * Usa el mismo LecturaService que la API REST de /api/lecturas, así que la lógica de negocio no se repite.
 */
@Controller
@RequestMapping("/lecturas")
public class LecturaWebController {

    private final LecturaService service;

    public LecturaWebController(LecturaService service) {
        this.service = service;
    }

    // Listado de todas las lecturas: GET /lecturas
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("lecturas", service.listarTodas());
        return "lecturas/lista";
    }

    // Formulario vacío para registrar una lectura: GET /lecturas/nueva
    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("lectura", new Lectura());
        return "lecturas/formulario";
    }

    // Guarda la lectura nueva: POST /lecturas
    @PostMapping
    public String crear(@ModelAttribute("lectura") Lectura lectura, Model model, RedirectAttributes redirect) {
        try {
            service.crear(lectura);
            redirect.addFlashAttribute("mensaje", "Lectura registrada.");
            return "redirect:/lecturas";
        } catch (IllegalArgumentException | IllegalStateException e) {
            // El servicio la rechaza: se vuelve al formulario con el mensaje
            model.addAttribute("error", e.getMessage());
            return "lecturas/formulario";
        }
    }

    // Formulario con los datos de una lectura para editarla: GET /lecturas/{id}/editar
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable("id") Long id, Model model, RedirectAttributes redirect) {
        return service.buscarPorId(id)
                .map(lectura -> {
                    model.addAttribute("lectura", lectura);
                    return "lecturas/formulario";
                })
                .orElseGet(() -> {
                    redirect.addFlashAttribute("error", "No existe ninguna lectura con id " + id + ".");
                    return "redirect:/lecturas";
                });
    }

    // Guarda los cambios: POST /lecturas/{id}
    @PostMapping("/{id}")
    public String actualizar(@PathVariable("id") Long id, @ModelAttribute("lectura") Lectura lectura,
            Model model, RedirectAttributes redirect) {
        try {
            if (service.actualizar(id, lectura).isPresent()) {
                redirect.addFlashAttribute("mensaje", "Lectura actualizada.");
            } else {
                redirect.addFlashAttribute("error", "No existe ninguna lectura con id " + id + ".");
            }
            return "redirect:/lecturas";
        } catch (IllegalArgumentException e) {
            lectura.setId(id); // para que el formulario siga en modo edición
            model.addAttribute("error", e.getMessage());
            return "lecturas/formulario";
        }
    }

    // Borra una lectura: POST /lecturas/{id}/borrar
    @PostMapping("/{id}/borrar")
    public String borrar(@PathVariable("id") Long id, RedirectAttributes redirect) {
        if (service.borrar(id)) {
            redirect.addFlashAttribute("mensaje", "Lectura borrada.");
        } else {
            redirect.addFlashAttribute("error", "No existe ninguna lectura con id " + id + ".");
        }
        return "redirect:/lecturas";
    }
}