package com.example.AppSenelec.repository;

import com.example.AppSenelec.entity.JournalDemande;
import com.example.AppSenelec.enums.StatutDemande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface JournalDemandeRepository extends JpaRepository<JournalDemande, Long> {

    List<JournalDemande> findByNumeroCompteurOrderByDateDemandeDesc(String numeroCompteur);

    List<JournalDemande> findByStatutOrderByDateDemandeDesc(StatutDemande statut);

    @Query("SELECT j FROM JournalDemande j WHERE j.dateDemande BETWEEN :dateDebut AND :dateFin " +
            "ORDER BY j.dateDemande DESC")
    List<JournalDemande> findByPeriode(
            @Param("dateDebut") LocalDateTime dateDebut,
            @Param("dateFin") LocalDateTime dateFin);
}
