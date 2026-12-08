package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    private EquipeRepository equipeRepository;

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private EquipeServiceImpl equipeService;

    private Equipe equipe() {
        return Equipe.builder().id(1L).nom("Equipe A").specialite("Java").projets(new ArrayList<>()).build();
    }

    @Test
    void addEquipe_shouldSaveAndReturn() {
        Equipe equipe = equipe();
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        assertThat(equipeService.addEquipe(equipe)).isSameAs(equipe);
    }

    @Test
    void updateEquipe_shouldSaveAndReturn() {
        Equipe equipe = equipe();
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        assertThat(equipeService.updateEquipe(equipe)).isSameAs(equipe);
    }

    @Test
    void deleteEquipe_shouldDeleteById() {
        equipeService.deleteEquipe(1L);

        verify(equipeRepository).deleteById(1L);
    }

    @Test
    void getEquipeById_whenFound_shouldReturnEquipe() {
        Equipe equipe = equipe();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));

        assertThat(equipeService.getEquipeById(1L)).isSameAs(equipe);
    }

    @Test
    void getEquipeById_whenMissing_shouldReturnNull() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(equipeService.getEquipeById(99L)).isNull();
    }

    @Test
    void getAllEquipes_shouldReturnAll() {
        when(equipeRepository.findAll()).thenReturn(List.of(equipe()));

        assertThat(equipeService.getAllEquipes()).hasSize(1);
    }

    @Test
    void getEquipesByEntreprise_shouldDelegateToRepository() {
        when(equipeRepository.findByEntrepriseId(3L)).thenReturn(List.of(equipe()));

        assertThat(equipeService.getEquipesByEntreprise(3L)).hasSize(1);
    }

    @Test
    void assignEquipeToEntreprise_shouldLinkEquipeToEntreprise() {
        Equipe equipe = equipe();
        Entreprise entreprise = Entreprise.builder().id(3L).nom("ESPRIT").build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(3L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        assertThat(equipeService.assignEquipeToEntreprise(1L, 3L).getEntreprise()).isSameAs(entreprise);
    }

    @Test
    void assignEquipeToProjet_shouldAddProjetToEquipe() {
        Equipe equipe = equipe();
        Projet projet = Projet.builder().id(5L).sujet("Gestion de projets").build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(5L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = equipeService.assignEquipeToProjet(1L, 5L);

        assertThat(result.getProjets()).containsExactly(projet);
    }
}
