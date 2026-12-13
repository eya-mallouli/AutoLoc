package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;

public record AgenceChiffreAffairesDTO(
        Long idAgence,
        String nomAgence,
        String ville,
        BigDecimal chiffreAffaires
) {
}
