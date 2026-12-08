package ma.uae.bibliotheque.emprunt.controller;

import jakarta.validation.Valid;
import ma.uae.bibliotheque.emprunt.dto.RequestEmpruntDto;
import ma.uae.bibliotheque.emprunt.dto.ResponseEmpruntDto;
import ma.uae.bibliotheque.emprunt.service.EmpruntService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/emprunts")
public class EmpruntController {

    private final EmpruntService service;

    public EmpruntController(EmpruntService service) {
        this.service = service;
    }

    // ADMIN uniquement (regle dans SecurityConfig)
    @GetMapping
    public List<ResponseEmpruntDto> all() { return service.all(); }

    // Les emprunts de l'utilisateur connecte
    @GetMapping("/mes")
    public List<ResponseEmpruntDto> mesEmprunts(Authentication auth) {
        return service.mesEmprunts(auth.getName());
    }

    @GetMapping("/{id}")
    public ResponseEmpruntDto byId(@PathVariable Long id, Authentication auth) {
        return service.byId(id, auth.getName(), isAdmin(auth));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEmpruntDto emprunter(@Valid @RequestBody RequestEmpruntDto dto,
                                        Authentication auth) {
        return service.emprunter(dto.livreId(), auth.getName());
    }

    @PostMapping("/{id}/retour")
    public ResponseEmpruntDto rendre(@PathVariable Long id, Authentication auth) {
        return service.rendre(id, auth.getName(), isAdmin(auth));
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}