package com.rnfc.monolito.jugador.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rnfc.monolito.jugador.model.Jugador;

@Repository
public interface JugadorRepository extends JpaRepository <Jugador, Integer> {

    public boolean existsByPNombreAndPApellido(String pNombre, String pApellido);

    public List<Jugador> findByEmailCreador(String emailCreador);

    Optional<Jugador> findByCodigo(String codigo);

    // Quién tiene un dorsal en un club (el dorsal es único dentro del club)
    List<Jugador> findByIdClubActualAndDorsal(Integer idClubActual, Integer dorsal);

    // Cuando un usuario cambia su correo, sus jugadores lo siguen (ver UsuarioService.editarUsuario)
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Jugador j set j.emailCreador = :nuevo where j.emailCreador = :anterior")
    int actualizarEmailCreador(@Param("anterior") String anterior, @Param("nuevo") String nuevo);
}
