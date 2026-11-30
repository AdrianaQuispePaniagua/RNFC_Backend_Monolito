package com.rnfc.monolito.common.seed;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import com.rnfc.monolito.common.seed.DatosSeedWikipedia.ArchivoLigas;
import com.rnfc.monolito.common.seed.DatosSeedWikipedia.ArchivoPerfiles;

/**
 * Carga los datos de Wikipedia al arrancar, solo si rnfc.seed.wikipedia.enabled=true
 * (variable de entorno RNFC_SEED_WIKIPEDIA_ENABLED=true). Está apagado por defecto para que
 * no corra en los tests ni en cada reinicio del contenedor.
 *
 * Lee ligas.json y perfiles-jugadores.json desde rnfc.seed.wikipedia.carpeta
 * (por defecto classpath:seed/, es decir src/main/resources/seed). Corre después de DataSeeder.
 */
@Component
@Order(2)
@ConditionalOnProperty(prefix = "rnfc.seed.wikipedia", name = "enabled", havingValue = "true")
public class WikipediaSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(WikipediaSeeder.class);

    private final WikipediaSeedService servicio;
    private final ResourceLoader resourceLoader;
    private final String carpeta;
    private final boolean reiniciar;

    public WikipediaSeeder(
            WikipediaSeedService servicio,
            ResourceLoader resourceLoader,
            @Value("${rnfc.seed.wikipedia.carpeta:classpath:seed/}") String carpeta,
            // RNFC_SEED_WIKIPEDIA_REINICIAR=true: borra competiciones, clubes y jugadores antes de cargar
            @Value("${rnfc.seed.wikipedia.reiniciar:false}") boolean reiniciar) {
        this.servicio = servicio;
        this.resourceLoader = resourceLoader;
        this.carpeta = carpeta.endsWith("/") ? carpeta : carpeta + "/";
        this.reiniciar = reiniciar;
    }

    @Override
    public void run(String... args) throws Exception {
        Resource ligas = resourceLoader.getResource(carpeta + "ligas.json");
        Resource perfiles = resourceLoader.getResource(carpeta + "perfiles-jugadores.json");
        if (!ligas.exists() || !perfiles.exists()) {
            log.warn("Seed de Wikipedia: no se encontraron ligas.json y perfiles-jugadores.json en {}", carpeta);
            return;
        }
        log.info("Seed de Wikipedia: cargando datos desde {}{}", carpeta, reiniciar ? " (reiniciando)" : "");
        ArchivoLigas archivoLigas = servicio.leerLigas(ligas);
        ArchivoPerfiles archivoPerfiles = servicio.leerPerfiles(perfiles);
        servicio.cargar(archivoLigas, archivoPerfiles, reiniciar);
    }
}
