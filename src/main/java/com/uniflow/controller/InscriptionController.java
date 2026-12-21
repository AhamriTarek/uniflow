package com.uniflow.controller;

import com.uniflow.dto.InscriptionRequest;
import com.uniflow.dto.InscriptionResponse;
import com.uniflow.service.InscriptionService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inscriptions")
public class InscriptionController {

    private final InscriptionService service;

    public InscriptionController(InscriptionService service) {
        this.service = service;
    }

    @GetMapping
    public List<InscriptionResponse> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    public InscriptionResponse obtenir(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    public ResponseEntity<InscriptionResponse> creer(@Valid @RequestBody InscriptionRequest req) {
        InscriptionResponse cree = service.creer(req);
        return ResponseEntity.created(URI.create("/api/inscriptions/" + cree.id())).body(cree);
    }

    @PutMapping("/{id}")
    public InscriptionResponse modifier(@PathVariable Long id, @Valid @RequestBody InscriptionRequest req) {
        return service.modifier(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
