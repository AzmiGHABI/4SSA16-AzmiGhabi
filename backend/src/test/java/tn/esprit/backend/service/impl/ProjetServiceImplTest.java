package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private ProjetServiceImpl projetService;

    private Projet projet() {
        return Projet.builder().id(1L).sujet("Gestion de projets").build();
    }

    @Test
    void addProjet_shouldSaveAndReturn() {
        Projet projet = projet();
        when(projetRepository.save(projet)).thenReturn(projet);

        assertThat(projetService.addProjet(projet)).isSameAs(projet);
    }

    @Test
    void updateProjet_shouldSaveAndReturn() {
        Projet projet = projet();
        when(projetRepository.save(projet)).thenReturn(projet);

        assertThat(projetService.updateProjet(projet)).isSameAs(projet);
    }

    @Test
    void deleteProjet_shouldDeleteById() {
        projetService.deleteProjet(1L);

        verify(projetRepository).deleteById(1L);
    }

    @Test
    void getProjetById_whenFound_shouldReturnProjet() {
        Projet projet = projet();
        when(projetRepository.findById(1L)).thenReturn(Optional.of(projet));

        assertThat(projetService.getProjetById(1L)).isSameAs(projet);
    }

    @Test
    void getProjetById_whenMissing_shouldReturnNull() {
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(projetService.getProjetById(99L)).isNull();
    }

    @Test
    void getAllProjets_shouldReturnAll() {
        when(projetRepository.findAll()).thenReturn(List.of(projet()));

        assertThat(projetService.getAllProjets()).hasSize(1);
    }
}
