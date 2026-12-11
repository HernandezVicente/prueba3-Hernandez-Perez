package cl.ufro.isoft.rickmorty.services;

import cl.ufro.isoft.rickmorty.models.RickMortyDtos;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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