package cl.ufro.isoft.rickmorty.controllers;

import cl.ufro.isoft.rickmorty.models.RickMortyDtos.SpeciesDominanceResponse;
import cl.ufro.isoft.rickmorty.models.RickMortyDtos;
import cl.ufro.isoft.rickmorty.services.RickMortyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/RickMorty")
public class RickMortyController {

    private final RickMortyService rickMortyService;

    public RickMortyController(RickMortyService rickMortyService) {
        this.rickMortyService = rickMortyService;
    }

    @GetMapping("/characters/species-dominance/{species}")
    public ResponseEntity<SpeciesDominanceResponse> obtenerDominaciaDeEspecies(@PathVariable String species) {
        SpeciesDominanceResponse resultado = rickMortyService.obtenerDominanciaDeEspecies(species);
        return ResponseEntity.ok(resultado);
    // Desafío 1: GET /characters/lost
    @GetMapping("/characters/lost")
    public List<RickMortyDtos.LostCharacterResponse> getLostCharacters() {
        return rickMortyService.getLostCharacters();
    }
}


