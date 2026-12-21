package com.uniflow.controller;

import com.uniflow.dto.EtudiantRequest;
import com.uniflow.dto.EtudiantResponse;
import com.uniflow.service.EtudiantService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantController {

    private final EtudiantService service;

    public EtudiantController(EtudiantService service) {
        this.service = service;
    }

    @GetMapping
    public List<EtudiantResponse> lister(@RequestParam(required = false) String nom,
                                        @RequestParam(required = false) String formation) {
        return service.lister(nom, formation).stream().map(EtudiantResponse::de).toList();
    }

    @GetMapping("/{id}")
    public EtudiantResponse obtenir(@PathVariable Long id) {
        return EtudiantResponse.de(service.trouver(id));
    }

    @PostMapping
    public ResponseEntity<EtudiantResponse> creer(@Valid @RequestBody EtudiantRequest req) {
        EtudiantResponse cree = EtudiantResponse.de(service.creer(req));
        return ResponseEntity.created(URI.create("/api/etudiants/" + cree.id())).body(cree);
    }

    @PutMapping("/{id}")
    public EtudiantResponse modifier(@PathVariable Long id, @Valid @RequestBody EtudiantRequest req) {
        return EtudiantResponse.de(service.modifier(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
