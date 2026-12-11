package cl.ufro.isoft.rickmorty.models;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class RickMortyDtos {
    // Desafío 1: GET /characters/lost
    public record LostCharacterResponse(
            int id,
            String nombre,
            String genero,
            String ubicacion_actual,
            int episodios
    ) {}

    // Desafío 2: GET /characters/species-dominance/{species}
    public record FrequentCharacter(
            int id,
            String nombre,
            int episodios
    ) {}

    public record SpeciesDominanceResponse(
            String especie,
            int total_personajes,
            FrequentCharacter personaje_mas_frecuente
    ) {}

    // Desafío 3: GET /locations/{id}/census
    public record ResidentStatusCount(
            @JsonProperty("Alive") int Alive,
            @JsonProperty("Dead") int Dead,
            @JsonProperty("unknown") int unknown
    ) {}

    public record LocationCensusResponse(
            int id,
            String nombre,
            String tipo,
            String dimension,
            int total_residentes,
            ResidentStatusCount estado_residentes
    ) {}

    // Desafío 4: GET /episodes/season/{season}
    public record EpisodeSeasonResponse(
            String codigo,
            String nombre,
            String fecha_emision,
            int total_personajes
    ) {}

    public record ApiInfo(int count, int pages, String next, String prev) {}
    public record ApiCharacter(int id, String name, List<String> episode) {}
    public record ApiCharacterPageResponse(ApiInfo info, List<ApiCharacter> results) {}
    public record ApiEpisode(
            int id,
            String name,
            String air_date,
            String episode,
            List<String> characters
    ) {}

    public record ApiEpisodePageResponse(
            ApiInfo info,
            List<ApiEpisode> results
    ) {}
}

