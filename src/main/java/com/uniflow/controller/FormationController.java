package com.uniflow.controller;

import com.uniflow.dto.EtudiantResponse;
import com.uniflow.dto.FormationRequest;
import com.uniflow.dto.FormationResponse;
import com.uniflow.service.FormationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Formations")
@RequestMapping("/api/formations")
public class FormationController {

    private final FormationService service;

    public FormationController(FormationService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lister les formations (filtre : titre)")
    public List<FormationResponse> lister(@RequestParam(required = false) String titre) {
        return service.lister(titre).stream().map(FormationResponse::de).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une formation par id")
    public FormationResponse obtenir(@PathVariable Long id) {
        return FormationResponse.de(service.trouver(id));
    }

    @GetMapping("/{id}/etudiants")
    @Operation(summary = "Lister les étudiants inscrits à une formation")
    public List<EtudiantResponse> etudiants(@PathVariable Long id) {
        return service.etudiantsInscrits(id).stream().map(EtudiantResponse::de).toList();
    }

    @PostMapping
    @Operation(summary = "Créer une formation")
    public ResponseEntity<FormationResponse> creer(@Valid @RequestBody FormationRequest req) {
        FormationResponse cree = FormationResponse.de(service.creer(req));
        return ResponseEntity.created(URI.create("/api/formations/" + cree.id())).body(cree);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une formation")
    public FormationResponse modifier(@PathVariable Long id, @Valid @RequestBody FormationRequest req) {
        return FormationResponse.de(service.modifier(id, req));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une formation")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
