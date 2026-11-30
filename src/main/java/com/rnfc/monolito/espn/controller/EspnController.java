package com.rnfc.monolito.espn.controller;

import java.net.URI;
import java.time.Duration;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Reenvía al servidor las consultas del frontend a la API pública de ESPN (ligas, planteles,
 * calendarios y tablas de fútbol). Solo acepta GET y rutas de fútbol.
 */
@RestController
@RequestMapping("/api/espn")
public class EspnController {

    private static final String PREFIJO = "/api/espn";
    private static final String URL_ESPN = "https://site.api.espn.com/apis";

    private final RestClient cliente;

    public EspnController() {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(5));
        fabrica.setReadTimeout(Duration.ofSeconds(15));
        this.cliente = RestClient.builder().requestFactory(fabrica).build();
    }

    @GetMapping("/**")
    public ResponseEntity<String> reenviar(HttpServletRequest request) {
        String ruta = request.getRequestURI().substring(request.getContextPath().length() + PREFIJO.length());
        if (!ruta.startsWith("/site/v2/sports/soccer/") && !ruta.startsWith("/v2/sports/soccer/")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("El recurso solicitado no existe.");
        }
        String consulta = request.getQueryString();
        URI destino = URI.create(URL_ESPN + ruta + (consulta != null ? "?" + consulta : ""));

        try {
            String cuerpo = cliente.get().uri(destino)
                    .headers(cabeceras -> {
                        copiarCabecera(request, cabeceras, HttpHeaders.USER_AGENT);
                        copiarCabecera(request, cabeceras, HttpHeaders.ACCEPT_LANGUAGE);
                    })
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve().body(String.class);
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(cuerpo);
        } catch (RestClientResponseException ex) {
            return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
                    .body(ex.getResponseBodyAsString());
        } catch (RestClientException ex) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("No se pudo consultar ESPN.");
        }
    }

    // Reenvía la cabecera del navegador que hizo la consulta, como cualquier proxy inverso
    private static void copiarCabecera(HttpServletRequest request, HttpHeaders destino, String nombre) {
        String valor = request.getHeader(nombre);
        if (valor != null) {
            destino.set(nombre, valor);
        }
    }
}
