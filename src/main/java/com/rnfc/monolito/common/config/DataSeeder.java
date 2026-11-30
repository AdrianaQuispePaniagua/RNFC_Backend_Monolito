package com.rnfc.monolito.common.config;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.rnfc.monolito.club.model.Club;
import com.rnfc.monolito.club.repository.ClubRepository;
import com.rnfc.monolito.common.seed.SeedersService;
import com.rnfc.monolito.geo.model.Ciudad;
import com.rnfc.monolito.geo.model.Nacionalidad;
import com.rnfc.monolito.geo.model.Pais;
import com.rnfc.monolito.geo.model.Region;
import com.rnfc.monolito.geo.repository.CiudadRepository;
import com.rnfc.monolito.geo.repository.NacionalidadRepository;
import com.rnfc.monolito.geo.repository.PaisRepository;
import com.rnfc.monolito.geo.repository.RegionRepository;
import com.rnfc.monolito.jugador.model.Jugador;
import com.rnfc.monolito.jugador.model.PieDominante;
import com.rnfc.monolito.jugador.model.PosicionJugador;
import com.rnfc.monolito.jugador.repository.JugadorRepository;
import com.rnfc.monolito.jugador.repository.PieRepository;
import com.rnfc.monolito.jugador.repository.PosicionRepository;

@Component
@Order(1) // antes que WikipediaSeeder
public class DataSeeder implements CommandLineRunner {

    private final SeedersService seedersService;
    private final PaisRepository paisRepository;
    private final RegionRepository regionRepository;
    private final CiudadRepository ciudadRepository;
    private final NacionalidadRepository nacionalidadRepository;
    private final PieRepository pieRepository;
    private final PosicionRepository posicionRepository;
    private final ClubRepository clubRepository;
    private final JugadorRepository jugadorRepository;

    public DataSeeder(
            SeedersService seedersService,
            PaisRepository paisRepository,
            RegionRepository regionRepository,
            CiudadRepository ciudadRepository,
            NacionalidadRepository nacionalidadRepository,
            PieRepository pieRepository,
            PosicionRepository posicionRepository,
            ClubRepository clubRepository,
            JugadorRepository jugadorRepository) {
        this.seedersService = seedersService;
        this.paisRepository = paisRepository;
        this.regionRepository = regionRepository;
        this.ciudadRepository = ciudadRepository;
        this.nacionalidadRepository = nacionalidadRepository;
        this.pieRepository = pieRepository;
        this.posicionRepository = posicionRepository;
        this.clubRepository = clubRepository;
        this.jugadorRepository = jugadorRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Las cuentas de prueba del panel de login (admin, gestor y usuario)
        seedersService.cargarUsuarios();
        crearDatosDePruebaSiFaltan();
    }

    private void crearDatosDePruebaSiFaltan() {
        Pais pais = paisRepository.findAll().stream().findFirst().orElseGet(() -> {
            Pais nuevoPais = new Pais();
            nuevoPais.setNombre("Chile");
            return paisRepository.save(nuevoPais);
        });

        Region region = regionRepository.findAll().stream().findFirst().orElseGet(() -> {
            Region nuevaRegion = new Region();
            nuevaRegion.setNombre("Región Metropolitana");
            nuevaRegion.setPais(pais);
            return regionRepository.save(nuevaRegion);
        });

        Ciudad ciudad = ciudadRepository.findAll().stream().findFirst().orElseGet(() -> {
            Ciudad nuevaCiudad = new Ciudad();
            nuevaCiudad.setNombre("Santiago");
            nuevaCiudad.setRegion(region);
            return ciudadRepository.save(nuevaCiudad);
        });

        Nacionalidad nacionalidad = nacionalidadRepository.findAll().stream()
                .findFirst()
                .orElseGet(() -> {
                    Nacionalidad nuevaNacionalidad = new Nacionalidad();
                    nuevaNacionalidad.setNombre("Chilena");
                    nuevaNacionalidad.setPais(pais);
                    return nacionalidadRepository.save(nuevaNacionalidad);
                });

        List<PieDominante> pies = pieRepository.findAll();
        if (pies.isEmpty()) {
            pies = new ArrayList<>();
            pies.add(crearPieDominante("Derecho"));
            pies.add(crearPieDominante("Izquierdo"));
        }

        List<PosicionJugador> posiciones = posicionRepository.findAll();
        if (posiciones.isEmpty()) {
            posiciones = new ArrayList<>();
            posiciones.add(crearPosicion("Delantero"));
            posiciones.add(crearPosicion("Defensa"));
        }

        Club club = clubRepository.findAll().stream().findFirst().orElseGet(() -> {
            Club nuevoClub = new Club();
            nuevoClub.setNombre("Club Deportivo RNFC");
            nuevoClub.setNombre_estadio("Estadio RNFC");
            nuevoClub.setId_ciudad(ciudad.getId_ciudad());
            return clubRepository.save(nuevoClub);
        });

        if (jugadorRepository.count() == 0) {
            jugadorRepository.save(crearJugador(
                    "Diego", "Andrade", LocalDate.of(2001, 3, 14),
                    nacionalidad, club, pies.get(0), posiciones.get(0)));
            jugadorRepository.save(crearJugador(
                    "Matías", "Rojas", LocalDate.of(2002, 8, 22),
                    nacionalidad, club, pies.get(Math.min(1, pies.size() - 1)),
                    posiciones.get(Math.min(1, posiciones.size() - 1))));
        }
    }

    private PieDominante crearPieDominante(String descripcion) {
        PieDominante pie = new PieDominante();
        pie.setDescripcion(descripcion);
        return pieRepository.save(pie);
    }

    private PosicionJugador crearPosicion(String descripcion) {
        PosicionJugador posicion = new PosicionJugador();
        posicion.setDescripcion(descripcion);
        return posicionRepository.save(posicion);
    }

    private Jugador crearJugador(
            String primerNombre,
            String primerApellido,
            LocalDate fechaNacimiento,
            Nacionalidad nacionalidad,
            Club club,
            PieDominante pie,
            PosicionJugador posicion) {
        Jugador jugador = new Jugador();
        jugador.setpNombre(primerNombre);
        jugador.setpApellido(primerApellido);
        jugador.setFechaNac(fechaNacimiento);
        jugador.setIdNacionalidad(nacionalidad.getId_nacionalidad());
        jugador.setIdClubActual(club.getId_club());
        jugador.setPieDominante(pie);
        jugador.setPosicionJugador(posicion);
        jugador.setEmailCreador("admin@rnfc.cl");
        return jugador;
    }
}
