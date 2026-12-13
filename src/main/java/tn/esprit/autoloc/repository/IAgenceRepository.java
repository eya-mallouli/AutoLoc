package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceChiffreAffairesDTO;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(BigDecimal montant);

    @Query("""
            SELECT new tn.esprit.autoloc.web.dto.AgenceChiffreAffairesDTO(
                a.idAgence,
                a.nom,
                a.ville,
                COALESCE(SUM(c.montantTotal), CAST(0 AS bigdecimal))
            )
            FROM Agence a
            LEFT JOIN a.vehicules v
            LEFT JOIN v.reservations r
            LEFT JOIN r.contrat c
            GROUP BY a.idAgence, a.nom, a.ville
            ORDER BY COALESCE(SUM(c.montantTotal), CAST(0 AS bigdecimal)) DESC
            """)
    List<AgenceChiffreAffairesDTO> getChiffreAffairesParAgence();
}