package com.example.AppSenelec.repository;

import com.example.AppSenelec.entity.Compteur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CompteurRepository extends JpaRepository<Compteur, Long> {

    Optional<Compteur> findByNumeroCompteur(String numeroCompteur);

    @Query("SELECT c FROM Compteur c WHERE c.numeroCompteur = :numeroCompteur AND c.actif = true")
    Optional<Compteur> findActiveCompteurByNumero(@Param("numeroCompteur") String numeroCompteur);

    boolean existsByNumeroCompteur(String numeroCompteur);
}
