package com.gymflow.coursservice.controller;

import com.gymflow.coursservice.dto.CoursRequest;
import com.gymflow.coursservice.dto.CoursResponse;
import com.gymflow.coursservice.service.CoursService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/cours")
public class CoursController {

    private final CoursService coursService;

    public CoursController(CoursService coursService) {
        this.coursService = coursService;
    }

    @GetMapping
    public List<CoursResponse> lister(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate semaine) {
        return coursService.lister(semaine);
    }

    @GetMapping("/{id}")
    public CoursResponse lire(@PathVariable Long id) {
        return coursService.lire(id);
    }

    @PostMapping
    public ResponseEntity<CoursResponse> creer(@Valid @RequestBody CoursRequest request) {
        CoursResponse cours = coursService.creer(request);
        return ResponseEntity.created(URI.create("/api/cours/" + cours.id())).body(cours);
    }

    @PutMapping("/{id}")
    public CoursResponse modifier(@PathVariable Long id, @Valid @RequestBody CoursRequest request) {
        return coursService.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        coursService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
