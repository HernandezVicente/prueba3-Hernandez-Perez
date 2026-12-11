package cl.ufro.isoft.rickmorty.services;

import cl.ufro.isoft.rickmorty.models.RickMortyDtos;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class RickMortyService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String BASE_URL = "https://rickandmortyapi.com/api";

    // Desafío 3: GET /locations/{id}/census (retorna Optional.empty() si no existe para devolver 404)
    @SuppressWarnings("unchecked") // Evita advertencias amarillas por los casteos
    public Optional<RickMortyDtos.LocationCensusResponse> getLocationCensus(int id) {
        try {
            Map<String, Object> location = restTemplate.getForObject(BASE_URL + "/location/" + id, Map.class);
            if (location == null) return Optional.empty();

            int locId = ((Number) location.get("id")).intValue();
            String name = (String) location.get("name");
            String type = (String) location.get("type");
            String dimension = (String) location.get("dimension");

            List<String> residentsUrls = (List<String>) location.get("residents");
            int totalResidents = residentsUrls != null ? residentsUrls.size() : 0;

            int alive = 0;
            int dead = 0;
            int unknown = 0;

            if (residentsUrls != null && !residentsUrls.isEmpty()) {
                // Extrae los IDs de las URLs de residentes
                List<String> residentIds = new ArrayList<>();
                for (String resUrl : residentsUrls) {
                    String cleanUrl = resUrl.endsWith("/") ? resUrl.substring(0, resUrl.length() - 1) : resUrl;
                    String resId = cleanUrl.substring(cleanUrl.lastIndexOf("/") + 1);
                    residentIds.add(resId);
                }

                String joinedIds = String.join(",", residentIds);

                // La API puede devolver un Objeto (si es 1 solo) o una Lista (si son varios)
                Object batchResponse = restTemplate.getForObject(BASE_URL + "/character/" + joinedIds, Object.class);

                // CORRECCIÓN 1: Definir la lista con su genérico correcto
                List<Map<String, Object>> residentCharacters = new ArrayList<>();

                if (batchResponse instanceof List) {
                    // CORRECCIÓN 2: Castear explícitamente a List<Map<String, Object>>
                    residentCharacters = (List<Map<String, Object>>) batchResponse;
                } else if (batchResponse instanceof Map) {
                    // Cuando hay solo 1 residente, la API devuelve un objeto
                    residentCharacters.add((Map<String, Object>) batchResponse);
                }

                // CORRECCIÓN 3: Iterar sobre el mapa ya tipado
                for (Map<String, Object> resChar : residentCharacters) {
                    String status = String.valueOf(resChar.get("status"));
                    if ("Alive".equalsIgnoreCase(status)) {
                        alive++;
                    } else if ("Dead".equalsIgnoreCase(status)) {
                        dead++;
                    } else {
                        unknown++;
                    }
                }
            }

            RickMortyDtos.ResidentStatusCount statusCount = new RickMortyDtos.ResidentStatusCount(alive, dead, unknown);
            return Optional.of(new RickMortyDtos.LocationCensusResponse(
                    locId, name, type, dimension, totalResidents, statusCount
            ));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
