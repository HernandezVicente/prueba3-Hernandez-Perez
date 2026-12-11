package cl.ufro.isoft.rickmorty.services;

import cl.ufro.isoft.rickmorty.models.RickMortyDtos.ApiEpisode;
import cl.ufro.isoft.rickmorty.models.RickMortyDtos.ApiEpisodePageResponse;
import cl.ufro.isoft.rickmorty.models.RickMortyDtos.EpisodeSeasonResponse;
import java.util.ArrayList;
import java.util.List;
import cl.ufro.isoft.rickmorty.models.RickMortyDtos.ApiCharacter;
import cl.ufro.isoft.rickmorty.models.RickMortyDtos.ApiCharacterPageResponse;
import cl.ufro.isoft.rickmorty.models.RickMortyDtos.FrequentCharacter;
import cl.ufro.isoft.rickmorty.models.RickMortyDtos.SpeciesDominanceResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RickMortyService {

    private final RestClient restClient;

    public RickMortyService() {
        this.restClient = RestClient.create();
    }

    public SpeciesDominanceResponse obtenerDominanciaDeEspecies(String species) {
        String url = "https://rickandmortyapi.com/api/character/?species=" + species;
        int totalPersonajes = 0;
        FrequentCharacter masFrecuente = null;

        try {
            while (url != null) {
                ApiCharacterPageResponse response = restClient.get()
                        .uri(url)
                        .retrieve()
                        .body(ApiCharacterPageResponse.class);

                if (response == null || response.results() == null) {
                    break;
                }

                // El total general de la especie viene en info.count
                if (totalPersonajes == 0) {
                    totalPersonajes = response.info().count();
                }

                for (ApiCharacter character : response.results()) {
                    int numEpisodios = character.episode() != null ? character.episode().size() : 0;

                    // Mayor cantidad de episodios; en caso de empate, gana el de menor ID
                    if (masFrecuente == null
                            || numEpisodios > masFrecuente.episodios()
                            || (numEpisodios == masFrecuente.episodios() && character.id() < masFrecuente.id())) {
                        masFrecuente = new FrequentCharacter(
                                character.id(),
                                character.name(),
                                numEpisodios
                        );
                    }
                }

                // Avanza a la siguiente página hasta que sea null
                url = response.info().next();
            }
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontraron personajes de la especie: " + species
            );
        }

        // Formatea el nombre de la especie (ej: "human" -> "Human")
        String especieFormateada = species.substring(0, 1).toUpperCase() + species.substring(1).toLowerCase();

        return new SpeciesDominanceResponse(
                especieFormateada,
                totalPersonajes,
                masFrecuente
        );
    }

    public List<EpisodeSeasonResponse> obtenerEpisodiosPorTemporada(int season) {
        // Validación estricta según el mensaje de error exigido en el enunciado
        if (season < 1 || season > 5) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Temporada '" + season + "' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5"
            );
        }

        // Formatea 1 -> "S01", 2 -> "S02", etc.
        String seasonCode = String.format("S%02d", season);
        String url = "https://rickandmortyapi.com/api/episode/?episode=" + seasonCode;

        List<EpisodeSeasonResponse> episodios = new ArrayList<>();

        try {
            while (url != null) {
                ApiEpisodePageResponse response = restClient.get()
                        .uri(url)
                        .retrieve()
                        .body(ApiEpisodePageResponse.class);

                if (response == null || response.results() == null) {
                    break;
                }

                for (ApiEpisode ep : response.results()) {
                    int totalPersonajes = ep.characters() != null ? ep.characters().size() : 0;

                    episodios.add(new EpisodeSeasonResponse(
                            ep.episode(),
                            ep.name(),
                            ep.air_date(),
                            totalPersonajes
                    ));
                }

                url = response.info().next();
            }
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Temporada '" + season + "' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5"
            );
        }

        return episodios;
    }
}
