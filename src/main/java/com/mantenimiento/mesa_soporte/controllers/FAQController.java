/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.controllers.FAQController
 *  com.mantenimiento.mesa_soporte.models.FAQ
 *  com.mantenimiento.mesa_soporte.services.FAQService
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.mantenimiento.mesa_soporte.controllers;

import com.mantenimiento.mesa_soporte.models.FAQ;
import com.mantenimiento.mesa_soporte.services.FAQService;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/faqs"})
@CrossOrigin(origins={"*"})
public class FAQController {
    @Autowired
    private FAQService faqService;

    @GetMapping
    public ResponseEntity<List<FAQ>> obtenerTodas() {
        return ResponseEntity.ok((Object)this.faqService.obtenerTodas());
    }

    @GetMapping(value={"/buscar"})
    public ResponseEntity<List<FAQ>> buscar(@RequestParam String query) {
        List resultados = this.faqService.buscarConIA(query);
        return ResponseEntity.ok((Object)resultados);
    }

    @GetMapping(value={"/categoria/{categoria}"})
    public ResponseEntity<List<FAQ>> obtenerPorCategoria(@PathVariable String categoria) {
        return ResponseEntity.ok((Object)this.faqService.obtenerPorCategoria(categoria));
    }

    @GetMapping(value={"/{id}"})
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        Optional faq = this.faqService.obtenerPorId(id);
        if (faq.isPresent()) {
            return ResponseEntity.ok((Object)((FAQ)faq.get()));
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping(value={"/populares"})
    public ResponseEntity<List<FAQ>> obtenerPopulares() {
        return ResponseEntity.ok((Object)this.faqService.obtenerMasPopulares());
    }

    @PostMapping(value={"/inicializar"})
    public ResponseEntity<String> inicializar() {
        this.faqService.inicializarFAQsEjemplo();
        return ResponseEntity.ok((Object)"FAQs de ejemplo creadas");
    }

    @PostMapping(value={"/preguntar"})
    public ResponseEntity<?> preguntarBot(@RequestBody Map<String, String> request) {
        try {
            String pregunta = request.get("pregunta");
            if (pregunta == null || pregunta.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "La pregunta es requerida"));
            }
            String respuesta = this.faqService.buscarOGenerarRespuesta(pregunta);
            return ResponseEntity.ok(Map.of("pregunta", pregunta, "respuesta", respuesta, "generadaPorIA", this.faqService.buscarConIA(pregunta).isEmpty()));
        }
        catch (Exception e) {
            return ResponseEntity.status((int)500).body(Map.of("error", "Error al procesar la pregunta"));
        }
    }
}

