package tn.esprit.autoloc.web.dto;

public record ClientTopReservationsDTO(
        Long idClient,
        String nom,
        String prenom,
        String email,
        Long nombreReservations
) {
}
