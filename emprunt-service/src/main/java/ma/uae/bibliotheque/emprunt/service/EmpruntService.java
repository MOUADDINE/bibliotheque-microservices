package ma.uae.bibliotheque.emprunt.service;

import ma.uae.bibliotheque.emprunt.dto.LivreDto;
import ma.uae.bibliotheque.emprunt.dto.ResponseEmpruntDto;
import ma.uae.bibliotheque.emprunt.entity.Emprunt;
import ma.uae.bibliotheque.emprunt.entity.LivreSnapshot;
import ma.uae.bibliotheque.emprunt.entity.StatutEmprunt;
import ma.uae.bibliotheque.emprunt.event.EmpruntEvent;
import ma.uae.bibliotheque.emprunt.repository.EmpruntRepository;
import ma.uae.bibliotheque.emprunt.repository.LivreSnapshotRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
public class EmpruntService {

    private static final int DUREE_EMPRUNT_JOURS = 14;

    private final EmpruntRepository emprunts;
    private final LivreSnapshotRepository livres;
    private final ApplicationEventPublisher events;

    public EmpruntService(EmpruntRepository emprunts, LivreSnapshotRepository livres,
                          ApplicationEventPublisher events) {
        this.emprunts = emprunts;
        this.livres = livres;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public List<ResponseEmpruntDto> all() {
        return emprunts.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ResponseEmpruntDto> mesEmprunts(String username) {
        return emprunts.findByEmprunteur(username).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ResponseEmpruntDto byId(Long id, String username, boolean admin) {
        Emprunt emprunt = find(id);
        verifierAcces(emprunt, username, admin);
        return toDto(emprunt);
    }

    @Transactional
    public ResponseEmpruntDto emprunter(Long livreId, String username) {
        LivreSnapshot livre = livres.findById(livreId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Livre inconnu : verifier la synchronisation Kafka"));
        if (!livre.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Livre retire du catalogue");
        }
        if (livre.getStockDisponible() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Aucun exemplaire disponible");
        }
        if (emprunts.existsByLivreIdAndEmprunteurAndStatut(
                livreId, username, StatutEmprunt.EN_COURS)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Vous avez deja emprunte ce livre");
        }

        Emprunt emprunt = new Emprunt();
        emprunt.setLivreId(livreId);
        emprunt.setEmprunteur(username);
        emprunt.setDateEmprunt(LocalDate.now());
        emprunt.setDateRetourPrevue(LocalDate.now().plusDays(DUREE_EMPRUNT_JOURS));
        emprunt.setStatut(StatutEmprunt.EN_COURS);
        emprunts.save(emprunt);

        events.publishEvent(new EmpruntEvent("EMPRUNT_CREATED", emprunt.getId(),
                livreId, Instant.now()));
        return toDto(emprunt);
    }

    @Transactional
    public ResponseEmpruntDto rendre(Long id, String username, boolean admin) {
        Emprunt emprunt = find(id);
        verifierAcces(emprunt, username, admin);
        if (emprunt.getStatut() == StatutEmprunt.RENDU) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Emprunt deja rendu");
        }
        emprunt.setStatut(StatutEmprunt.RENDU);
        emprunt.setDateRetourEffective(LocalDate.now());
        emprunts.save(emprunt);

        events.publishEvent(new EmpruntEvent("EMPRUNT_RETURNED", emprunt.getId(),
                emprunt.getLivreId(), Instant.now()));
        return toDto(emprunt);
    }

    private Emprunt find(Long id) {
        return emprunts.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Emprunt absent"));
    }

    // Un adherent ne voit et ne rend que ses propres emprunts ; l'ADMIN voit tout
    private void verifierAcces(Emprunt emprunt, String username, boolean admin) {
        if (!admin && !emprunt.getEmprunteur().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Cet emprunt ne vous appartient pas");
        }
    }

    // Reponse enrichie : le livre vient de la copie locale (aucun appel a livre-service)
    private ResponseEmpruntDto toDto(Emprunt e) {
        LivreSnapshot l = livres.findById(e.getLivreId()).orElse(null);
        LivreDto livre = (l == null) ? null : new LivreDto(l.getId(), l.getIsbn(),
                l.getTitre(), l.getAuteur(), l.getStockDisponible(), l.isActive());
        return new ResponseEmpruntDto(e.getId(), e.getEmprunteur(), e.getDateEmprunt(),
                e.getDateRetourPrevue(), e.getDateRetourEffective(),
                e.getStatut().name(), livre);
    }
}