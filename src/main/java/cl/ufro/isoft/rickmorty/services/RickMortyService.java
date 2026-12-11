package cl.ufro.isoft.rickmorty.services;

import cl.ufro.isoft.rickmorty.models.RickMortyDtos;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.*;

@Service
public class RickMortyService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String BASE_URL = "https://rickandmortyapi.com/api";

        // Desafío 1: GET /characters/lost (IDs del 1 al 100, status == "unknown" Y ...)
        // Desafío 1: GET /characters/lost (IDs del 1 al 100, status == "unknown" Y ...)
        @SuppressWarnings("unchecked") // Evita advertencias por los casteos de Map y List
        public List<RickMortyDtos.LostCharacterResponse> getLostCharacters() {
            List<RickMortyDtos.LostCharacterResponse> result = new ArrayList<>();

            try {
                StringBuilder idsBuilder = new StringBuilder();
                for (int i = 1; i <= 100; i++) {
                    if (i > 1) {
                        idsBuilder.append(",");
                    }
                    idsBuilder.append(i);
                }

                String url = BASE_URL + "/character/" + idsBuilder;

                ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference<List<Map<String, Object>>>() {}
                );

                List<Map<String, Object>> characters = response.getBody();

                if (characters == null) {
                    return result;
                }

                for (Map<String, Object> charObj : characters) {
                    String status = String.valueOf(charObj.get("status"));

                    // TODO: Reemplaza con la segunda condición exacta del enunciado del Desafío 1
                    boolean segundaCondicion = true;

                    if ("unknown".equalsIgnoreCase(status) && segundaCondicion) {
                        int id = ((Number) charObj.get("id")).intValue();
                        String nombre = String.valueOf(charObj.get("name"));
                        String genero = String.valueOf(charObj.get("gender"));

                        // 1. Extraer la ubicación actual
                        // En la API, "location" es un objeto con una propiedad "name"
                        Map<String, Object> locationObj = (Map<String, Object>) charObj.get("location");
                        String ubicacionActual = (locationObj != null) ? String.valueOf(locationObj.get("name")) : "Desconocida";

                        // 2. Extraer la cantidad de episodios
                        // En la API, "episode" es una lista de URLs. Calculamos su tamaño.
                        List<?> episodeList = (List<?>) charObj.get("episode");
                        int episodios = (episodeList != null) ? episodeList.size() : 0;

                        // 3. Crear el record con los 5 parámetros y cerrar el paréntesis doble
                        result.add(new RickMortyDtos.LostCharacterResponse(
                                id,
                                nombre,
                                genero,
                                ubicacionActual,
                                episodios
                        ));
                    }
                }

            } catch (HttpClientErrorException e) {
                System.err.println("Error HTTP: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("Error general: " + e.getMessage());
            }

            return result;
        }


}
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
