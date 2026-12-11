package cl.ufro.isoft.rickmorty.controllers;

import cl.ufro.isoft.rickmorty.services.RickMortyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class RickMortyController {

    private final RickMortyService rickMortyService;

    public RickMortyController(RickMortyService rickMortyService) {
        this.rickMortyService = rickMortyService;
    }
    // Desafío 3: GET /locations/{id}/census
    @GetMapping("/locations/{id}/census")
    public ResponseEntity<?> getLocationCensus(@PathVariable int id) {
        return rickMortyService.getLocationCensus(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Ubicación '" + id + "' no encontrada")));
    }
}
