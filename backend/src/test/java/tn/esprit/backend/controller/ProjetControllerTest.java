package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ProjetControllerTest {

    private final IProjetService projetService = mock(IProjetService.class);
    private final ProjetController controller = new ProjetController(projetService);

    private Projet projet() {
        return Projet.builder().id(1L).sujet("Gestion de projets").build();
    }

    @Test
    void addProjet_shouldDelegateToService() {
        Projet projet = projet();
        when(projetService.addProjet(projet)).thenReturn(projet);

        assertThat(controller.addProjet(projet)).isSameAs(projet);
    }

    @Test
    void updateProjet_shouldDelegateToService() {
        Projet projet = projet();
        when(projetService.updateProjet(projet)).thenReturn(projet);

        assertThat(controller.updateProjet(projet)).isSameAs(projet);
    }

    @Test
    void deleteProjet_shouldDelegateToService() {
        controller.deleteProjet(1L);

        verify(projetService).deleteProjet(1L);
    }

    @Test
    void getProjetById_shouldDelegateToService() {
        Projet projet = projet();
        when(projetService.getProjetById(1L)).thenReturn(projet);

        assertThat(controller.getProjetById(1L)).isSameAs(projet);
    }

    @Test
    void getAllProjets_shouldDelegateToService() {
        when(projetService.getAllProjets()).thenReturn(List.of(projet()));

        assertThat(controller.getAllProjets()).hasSize(1);
    }
}
