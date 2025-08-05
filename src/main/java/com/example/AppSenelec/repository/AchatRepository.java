package com.example.AppSenelec.repository;

import com.example.AppSenelec.entity.Achat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AchatRepository extends JpaRepository<Achat, Long> {

    List<Achat> findByNumeroCompteurOrderByDateAchatDesc(String numeroCompteur);

    @Query("SELECT a FROM Achat a WHERE a.numeroCompteur = :numeroCompteur " +
            "AND a.dateAchat BETWEEN :dateDebut AND :dateFin " +
            "ORDER BY a.dateAchat DESC")
    List<Achat> findAchatsByCompteurAndPeriode(
            @Param("numeroCompteur") String numeroCompteur,
            @Param("dateDebut") LocalDateTime dateDebut,
            @Param("dateFin") LocalDateTime dateFin);
}
