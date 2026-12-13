package tn.esprit.autoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = AutoLocApplication.class)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:autoloc_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false"
})
@Transactional
class Atelier9QueriesIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private IAgenceRepository agenceRepository;
    @Autowired
    private IVehiculeRepository vehiculeRepository;
    @Autowired
    private IClientRepository clientRepository;
    @Autowired
    private IReservationRepository reservationRepository;
    @Autowired
    private IContratRepository contratRepository;

    private MockMvc mockMvc;

    private Client client1;
    private Client client2;
    private Vehicule suvDisponible;
    private Vehicule suvOccupe;
    private Agence agenceTunis;
    private Agence agenceSousse;
    private Agence agenceVide;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        agenceTunis = creerAgence("Agence Tunis", "Tunis");
        agenceSousse = creerAgence("Agence Sousse", "Sousse");
        agenceVide = creerAgence("Agence Sfax", "Sfax");

        suvDisponible = creerVehicule("100-TN-1", CategorieVehicule.SUV, agenceTunis);
        suvOccupe = creerVehicule("100-TN-2", CategorieVehicule.SUV, agenceTunis);
        creerVehicule("100-TN-3", CategorieVehicule.CITADINE, agenceTunis);
        creerVehicule("200-TN-1", CategorieVehicule.SUV, agenceSousse);

        client1 = creerClient("Ben Ali", "Sami", "sami@mail.com", "P100");
        client2 = creerClient("Trabelsi", "Amira", "amira@mail.com", "P200");
        Client client3 = creerClient("Gharbi", "Youssef", "youssef@mail.com", "P300");
        Client client4 = creerClient("Khelifi", "Nour", "nour@mail.com", "P400");
        Client client5 = creerClient("Mansouri", "karim", "karim@mail.com", "P500");
        Client client6 = creerClient("Bouazizi", "Lina", "lina@mail.com", "P600");

        LocalDate today = LocalDate.now();

        // Client 1 : 3 réservations (2 sur suvDisponible, 1 sur suvOccupe) + 2 contrats sur agenceTunis
        Reservation r1 = creerReservation(client1, suvDisponible, today.plusDays(1), today.plusDays(5), StatutReservation.CONFIRMEE);
        creerContrat(r1, new BigDecimal("700.00"), true, today);

        Reservation r2 = creerReservation(client1, suvDisponible, today.plusDays(10), today.plusDays(15), StatutReservation.CONFIRMEE);
        creerContrat(r2, new BigDecimal("800.00"), true, today);

        // Réservation expirant sous 24h (<= 48h)
        Reservation r3 = creerReservation(client1, suvOccupe, today.minusDays(2), today.plusDays(1), StatutReservation.CONFIRMEE);
        creerContrat(r3, new BigDecimal("300.00"), true, today.minusDays(2));

        // Réservation chevauchante pour suvOccupe du 20 au 25 du mois prochain (ANNULEE ne bloque pas suvDisponible)
        creerReservation(client2, suvOccupe, LocalDate.of(2027, 6, 10), LocalDate.of(2027, 6, 15), StatutReservation.CONFIRMEE);
        creerReservation(client2, suvDisponible, LocalDate.of(2027, 6, 10), LocalDate.of(2027, 6, 15), StatutReservation.ANNULEE);

        // Réservations pour le classement top 5
        creerReservation(client3, suvDisponible, today.plusDays(20), today.plusDays(22), StatutReservation.CONFIRMEE);
        creerReservation(client3, suvDisponible, today.plusDays(25), today.plusDays(27), StatutReservation.CONFIRMEE);
        creerReservation(client3, suvDisponible, today.plusDays(30), today.plusDays(32), StatutReservation.CONFIRMEE);
        creerReservation(client3, suvDisponible, today.plusDays(35), today.plusDays(37), StatutReservation.CONFIRMEE); // client3: 4

        creerReservation(client4, suvOccupe, today.plusDays(40), today.plusDays(42), StatutReservation.CONFIRMEE); // client4: 1
        creerReservation(client5, suvOccupe, today.plusDays(45), today.plusDays(47), StatutReservation.CONFIRMEE); // client5: 1
        // client6: 0 réservations (doit être exclu du top 5)
    }

    @Test
    void keyword1_contratsClientParNomEtPrenom() throws Exception {
        mockMvc.perform(get("/api/contrats/client")
                        .param("nom", "ben ali")
                        .param("prenom", "sami"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void keyword2_reservationsClientVehiculeEntreDeuxDatesTriDesc() throws Exception {
        LocalDate today = LocalDate.now();
        mockMvc.perform(get("/api/reservations/recherche")
                        .param("clientId", client1.getIdClient().toString())
                        .param("vehiculeId", suvDisponible.getIdVehicule().toString())
                        .param("dateDebut", today.toString())
                        .param("dateFin", today.plusDays(20).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].dateFin", is(today.plusDays(15).toString())))
                .andExpect(jsonPath("$[1].dateFin", is(today.plusDays(5).toString())));
    }

    @Test
    void keyword3_agencesAvecContratSuperieurAMontant_sansDoublon() throws Exception {
        mockMvc.perform(get("/api/agences/contrat-montant-superieur")
                        .param("montant", "600"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idAgence", is(agenceTunis.getIdAgence().intValue())));
    }

    @Test
    void jpql1_vehiculesDisponiblesVilleCategoriePeriode() throws Exception {
        mockMvc.perform(get("/api/vehicules/disponibles")
                        .param("ville", "tunis")
                        .param("categorie", "SUV")
                        .param("dateDebut", "2027-06-12")
                        .param("dateFin", "2027-06-14"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idVehicule", is(suvDisponible.getIdVehicule().intValue())));
    }

    @Test
    void jpql2_chiffreAffairesParAgence() throws Exception {
        mockMvc.perform(get("/api/agences/chiffre-affaires"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].idAgence", is(agenceTunis.getIdAgence().intValue())))
                .andExpect(jsonPath("$[0].chiffreAffaires", is(1800.00)));
    }

    @Test
    void jpql3_contratsArrivantAEcheanceSousNHeures() throws Exception {
        mockMvc.perform(get("/api/contrats/echeance")
                        .param("heures", "48"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void jpql4_top5ClientsParNombreDeReservations() throws Exception {
        mockMvc.perform(get("/api/clients/top5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[0].nom", is("Gharbi")))
                .andExpect(jsonPath("$[0].nombreReservations", is(4)))
                .andExpect(jsonPath("$[1].nom", is("Ben Ali")))
                .andExpect(jsonPath("$[1].nombreReservations", is(3)));
    }

    @Test
    void swaggerOpenApi_contientLesNouveauxEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/contrats/client']").exists())
                .andExpect(jsonPath("$.paths['/api/contrats/echeance']").exists())
                .andExpect(jsonPath("$.paths['/api/reservations/recherche']").exists())
                .andExpect(jsonPath("$.paths['/api/agences/contrat-montant-superieur']").exists())
                .andExpect(jsonPath("$.paths['/api/agences/chiffre-affaires']").exists())
                .andExpect(jsonPath("$.paths['/api/vehicules/disponibles']").exists())
                .andExpect(jsonPath("$.paths['/api/clients/top5']").exists());
    }

    private Agence creerAgence(String nom, String ville) {
        Agence a = new Agence();
        a.setNom(nom);
        a.setVille(ville);
        a.setAdresse("Rue Principale");
        a.setTelephone("71000000");
        return agenceRepository.save(a);
    }

    private Vehicule creerVehicule(String immat, CategorieVehicule categorie, Agence agence) {
        Vehicule v = new Vehicule();
        v.setImmatriculation(immat);
        v.setMarque("Peugeot");
        v.setModele("3008");
        v.setCategorie(categorie);
        v.setTarifJournalier(new BigDecimal("150.00"));
        v.setStatut(StatutVehicule.DISPONIBLE);
        v.setAgence(agence);
        return vehiculeRepository.save(v);
    }

    private Client creerClient(String nom, String prenom, String email, String permis) {
        Client c = new Client();
        c.setNom(nom);
        c.setPrenom(prenom);
        c.setEmail(email);
        c.setTelephone("20000000");
        c.setNumPermis(permis);
        c.setDateInscription(LocalDate.now().minusMonths(1));
        return clientRepository.save(c);
    }

    private Reservation creerReservation(Client client, Vehicule vehicule, LocalDate debut, LocalDate fin, StatutReservation statut) {
        Reservation r = new Reservation();
        r.setClient(client);
        r.setVehicule(vehicule);
        r.setDateDebut(debut);
        r.setDateFin(fin);
        r.setStatut(statut);
        return reservationRepository.save(r);
    }

    private Contrat creerContrat(Reservation reservation, BigDecimal montant, boolean valide, LocalDate signature) {
        Contrat c = new Contrat();
        c.setReservation(reservation);
        c.setMontantTotal(montant);
        c.setValide(valide);
        c.setDateSignature(signature);
        return contratRepository.save(c);
    }
}
