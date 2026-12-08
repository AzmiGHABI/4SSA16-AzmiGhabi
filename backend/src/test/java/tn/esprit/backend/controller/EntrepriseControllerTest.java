package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class EntrepriseControllerTest {

    private final IEntrepriseService entrepriseService = mock(IEntrepriseService.class);
    private final EntrepriseController controller = new EntrepriseController(entrepriseService);

    private Entreprise entreprise() {
        return Entreprise.builder().id(1L).nom("ESPRIT").adresse("Tunis").build();
    }

    @Test
    void addEntreprise_shouldDelegateToService() {
        Entreprise entreprise = entreprise();
        when(entrepriseService.addEntreprise(entreprise)).thenReturn(entreprise);

        assertThat(controller.addEntreprise(entreprise)).isSameAs(entreprise);
    }

    @Test
    void updateEntreprise_shouldDelegateToService() {
        Entreprise entreprise = entreprise();
        when(entrepriseService.updateEntreprise(entreprise)).thenReturn(entreprise);

        assertThat(controller.updateEntreprise(entreprise)).isSameAs(entreprise);
    }

    @Test
    void deleteEntreprise_shouldDelegateToService() {
        controller.deleteEntreprise(1L);

        verify(entrepriseService).deleteEntreprise(1L);
    }

    @Test
    void getEntrepriseById_shouldDelegateToService() {
        Entreprise entreprise = entreprise();
        when(entrepriseService.getEntrepriseById(1L)).thenReturn(entreprise);

        assertThat(controller.getEntrepriseById(1L)).isSameAs(entreprise);
    }

    @Test
    void getAllEntreprises_shouldDelegateToService() {
        when(entrepriseService.getAllEntreprises()).thenReturn(List.of(entreprise()));

        assertThat(controller.getAllEntreprises()).hasSize(1);
    }
}
