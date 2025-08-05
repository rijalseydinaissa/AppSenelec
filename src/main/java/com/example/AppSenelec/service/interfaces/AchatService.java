package com.example.AppSenelec.service.interfaces;

import com.example.AppSenelec.dto.AchatResponseDto;
import com.example.AppSenelec.dto.DemandeAchatDto;
import com.example.AppSenelec.entity.Achat;

import java.util.List;

public interface AchatService {
    AchatResponseDto genererAchat(DemandeAchatDto demandeAchat);
    List<Achat> obtenirHistoriqueAchats(String numeroCompteur);
}
