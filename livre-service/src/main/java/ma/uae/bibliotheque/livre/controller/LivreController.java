package ma.uae.bibliotheque.livre.controller;

import jakarta.validation.Valid;
import ma.uae.bibliotheque.livre.dto.RequestLivreDto;
import ma.uae.bibliotheque.livre.dto.ResponseLivreDto;
import ma.uae.bibliotheque.livre.service.LivreService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/livres")
public class LivreController {

    private final LivreService service;

    public LivreController(LivreService service) {
        this.service = service;
    }

    @GetMapping
    public List<ResponseLivreDto> all() { return service.all(); }

    @GetMapping("/{id}")
    public ResponseLivreDto byId(@PathVariable Long id) { return service.byId(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseLivreDto create(@Valid @RequestBody RequestLivreDto dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public ResponseLivreDto update(@PathVariable Long id,
                                   @Valid @RequestBody RequestLivreDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}