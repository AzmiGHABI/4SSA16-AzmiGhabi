package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    private ProjetDetailleRepository projetDetailleRepository;

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private ProjetDetailleServiceImpl projetDetailleService;

    private ProjetDetaille projetDetaille() {
        return ProjetDetaille.builder()
                .id(1L)
                .description("Application de gestion")
                .technologie("Spring Boot")
                .coutProvisoire(15000.0)
                .dateDebut(LocalDate.of(2026, 1, 15))
                .build();
    }

    @Test
    void addProjetDetaille_shouldSaveAndReturn() {
        ProjetDetaille detaille = projetDetaille();
        when(projetDetailleRepository.save(detaille)).thenReturn(detaille);

        assertThat(projetDetailleService.addProjetDetaille(detaille)).isSameAs(detaille);
    }

    @Test
    void updateProjetDetaille_shouldSaveAndReturn() {
        ProjetDetaille detaille = projetDetaille();
        when(projetDetailleRepository.save(detaille)).thenReturn(detaille);

        assertThat(projetDetailleService.updateProjetDetaille(detaille)).isSameAs(detaille);
    }

    @Test
    void deleteProjetDetaille_shouldDeleteById() {
        projetDetailleService.deleteProjetDetaille(1L);

        verify(projetDetailleRepository).deleteById(1L);
    }

    @Test
    void getProjetDetailleById_whenFound_shouldReturnDetaille() {
        ProjetDetaille detaille = projetDetaille();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detaille));

        assertThat(projetDetailleService.getProjetDetailleById(1L)).isSameAs(detaille);
    }

    @Test
    void getProjetDetailleById_whenMissing_shouldReturnNull() {
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(projetDetailleService.getProjetDetailleById(99L)).isNull();
    }

    @Test
    void getAllProjetsDetailles_shouldReturnAll() {
        when(projetDetailleRepository.findAll()).thenReturn(List.of(projetDetaille()));

        assertThat(projetDetailleService.getAllProjetsDetailles()).hasSize(1);
    }

    @Test
    void getProjetDetaillesByProjet_shouldDelegateToRepository() {
        when(projetDetailleRepository.findByProjetId(4L)).thenReturn(List.of(projetDetaille()));

        assertThat(projetDetailleService.getProjetDetaillesByProjet(4L)).hasSize(1);
    }

    @Test
    void assignProjetDetailleToProjet_shouldLinkDetailleToProjet() {
        ProjetDetaille detaille = projetDetaille();
        Projet projet = Projet.builder().id(4L).sujet("Gestion de projets").build();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detaille));
        when(projetRepository.findById(4L)).thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(detaille)).thenReturn(detaille);

        assertThat(projetDetailleService.assignProjetDetailleToProjet(1L, 4L).getProjet()).isSameAs(projet);
    }
}
