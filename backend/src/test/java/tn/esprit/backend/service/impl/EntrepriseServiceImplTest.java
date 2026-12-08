package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @InjectMocks
    private EntrepriseServiceImpl entrepriseService;

    private Entreprise entreprise() {
        return Entreprise.builder().id(1L).nom("ESPRIT").adresse("Tunis").build();
    }

    @Test
    void addEntreprise_shouldSaveAndReturn() {
        Entreprise entreprise = entreprise();
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);

        assertThat(entrepriseService.addEntreprise(entreprise)).isSameAs(entreprise);
    }

    @Test
    void updateEntreprise_shouldSaveAndReturn() {
        Entreprise entreprise = entreprise();
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);

        assertThat(entrepriseService.updateEntreprise(entreprise)).isSameAs(entreprise);
    }

    @Test
    void deleteEntreprise_shouldDeleteById() {
        entrepriseService.deleteEntreprise(1L);

        verify(entrepriseRepository).deleteById(1L);
    }

    @Test
    void getEntrepriseById_whenFound_shouldReturnEntreprise() {
        Entreprise entreprise = entreprise();
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise));

        assertThat(entrepriseService.getEntrepriseById(1L)).isSameAs(entreprise);
    }

    @Test
    void getEntrepriseById_whenMissing_shouldReturnNull() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(entrepriseService.getEntrepriseById(99L)).isNull();
    }

    @Test
    void getAllEntreprises_shouldReturnAll() {
        List<Entreprise> entreprises = List.of(entreprise(), entreprise());
        when(entrepriseRepository.findAll()).thenReturn(entreprises);

        assertThat(entrepriseService.getAllEntreprises()).hasSize(2);
    }
}
