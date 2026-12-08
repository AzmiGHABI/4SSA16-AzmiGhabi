package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ProjetDetailleControllerTest {

    private final IProjetDetailleService projetDetailleService = mock(IProjetDetailleService.class);
    private final ProjetDetailleController controller = new ProjetDetailleController(projetDetailleService);

    private ProjetDetaille projetDetaille() {
        return ProjetDetaille.builder().id(1L).description("Application").technologie("Spring Boot").build();
    }

    @Test
    void addProjetDetaille_shouldDelegateToService() {
        ProjetDetaille detaille = projetDetaille();
        when(projetDetailleService.addProjetDetaille(detaille)).thenReturn(detaille);

        assertThat(controller.addProjetDetaille(detaille)).isSameAs(detaille);
    }

    @Test
    void updateProjetDetaille_shouldDelegateToService() {
        ProjetDetaille detaille = projetDetaille();
        when(projetDetailleService.updateProjetDetaille(detaille)).thenReturn(detaille);

        assertThat(controller.updateProjetDetaille(detaille)).isSameAs(detaille);
    }

    @Test
    void deleteProjetDetaille_shouldDelegateToService() {
        controller.deleteProjetDetaille(1L);

        verify(projetDetailleService).deleteProjetDetaille(1L);
    }

    @Test
    void getProjetDetailleById_shouldDelegateToService() {
        ProjetDetaille detaille = projetDetaille();
        when(projetDetailleService.getProjetDetailleById(1L)).thenReturn(detaille);

        assertThat(controller.getProjetDetailleById(1L)).isSameAs(detaille);
    }

    @Test
    void getAllProjetsDetailles_shouldDelegateToService() {
        when(projetDetailleService.getAllProjetsDetailles()).thenReturn(List.of(projetDetaille()));

        assertThat(controller.getAllProjetsDetailles()).hasSize(1);
    }

    @Test
    void getProjetDetaillesByProjet_shouldDelegateToService() {
        when(projetDetailleService.getProjetDetaillesByProjet(4L)).thenReturn(List.of(projetDetaille()));

        assertThat(controller.getProjetDetaillesByProjet(4L)).hasSize(1);
    }

    @Test
    void assignProjetDetailleToProjet_shouldDelegateToService() {
        ProjetDetaille detaille = projetDetaille();
        when(projetDetailleService.assignProjetDetailleToProjet(1L, 4L)).thenReturn(detaille);

        assertThat(controller.assignProjetDetailleToProjet(1L, 4L)).isSameAs(detaille);
    }
}
