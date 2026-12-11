package cl.ufro.isoft.rickmorty.controllers;

import cl.ufro.isoft.rickmorty.models.RickMortyDtos;
import cl.ufro.isoft.rickmorty.services.RickMortyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class RickMortyController {

    private final RickMortyService rickMortyService;

    public RickMortyController(RickMortyService rickMortyService) {
        this.rickMortyService = rickMortyService;
    }

    // Desafío 1: GET /characters/lost
    @GetMapping("/characters/lost")
    public List<RickMortyDtos.LostCharacterResponse> getLostCharacters() {
        return rickMortyService.getLostCharacters();
    }
}


