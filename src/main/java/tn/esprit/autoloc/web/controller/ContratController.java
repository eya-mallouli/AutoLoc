package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratRequestDTO;
import tn.esprit.autoloc.web.dto.ContratResponseDTO;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService service;

    @GetMapping
    public List<ContratResponseDTO> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ContratResponseDTO getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<ContratResponseDTO> create(@Valid @RequestBody ContratRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @PutMapping("/{id}")
    public ContratResponseDTO update(@PathVariable Long id, @Valid @RequestBody ContratRequestDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/affecter-reservation")
    public ContratResponseDTO affecterContratAReservation(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return service.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    @GetMapping("/client")
    public List<ContratResponseDTO> getByClientNomAndPrenom(
            @RequestParam String nom,
            @RequestParam String prenom) {
        return service.findByClientNomAndPrenom(nom, prenom);
    }

    @GetMapping("/echeance")
    public List<ContratResponseDTO> getContratsExpirantSousNHeures(@RequestParam long heures) {
        return service.findContratsExpirantSousNHeures(heures);
    }
}