package com.uniflow.controller;

import com.uniflow.dto.InscriptionRequest;
import com.uniflow.dto.InscriptionResponse;
import com.uniflow.service.InscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Inscriptions")
@RequestMapping("/api/inscriptions")
public class InscriptionController {

    private final InscriptionService service;

    public InscriptionController(InscriptionService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lister les inscriptions")
    public List<InscriptionResponse> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une inscription par id")
    public InscriptionResponse obtenir(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @Operation(summary = "Inscrire un étudiant à une formation (409 si formation pleine ou doublon)")
    public ResponseEntity<InscriptionResponse> creer(@Valid @RequestBody InscriptionRequest req) {
        InscriptionResponse cree = service.creer(req);
        return ResponseEntity.created(URI.create("/api/inscriptions/" + cree.id())).body(cree);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une inscription (statut)")
    public InscriptionResponse modifier(@PathVariable Long id, @Valid @RequestBody InscriptionRequest req) {
        return service.modifier(id, req);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une inscription")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
