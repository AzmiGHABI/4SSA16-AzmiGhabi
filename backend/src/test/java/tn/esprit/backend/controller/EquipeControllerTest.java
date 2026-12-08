package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class EquipeControllerTest {

    private final IEquipeService equipeService = mock(IEquipeService.class);
    private final EquipeController controller = new EquipeController(equipeService);

    private Equipe equipe() {
        return Equipe.builder().id(1L).nom("Equipe A").specialite("Java").build();
    }

    @Test
    void addEquipe_shouldDelegateToService() {
        Equipe equipe = equipe();
        when(equipeService.addEquipe(equipe)).thenReturn(equipe);

        assertThat(controller.addEquipe(equipe)).isSameAs(equipe);
    }

    @Test
    void updateEquipe_shouldDelegateToService() {
        Equipe equipe = equipe();
        when(equipeService.updateEquipe(equipe)).thenReturn(equipe);

        assertThat(controller.updateEquipe(equipe)).isSameAs(equipe);
    }

    @Test
    void deleteEquipe_shouldDelegateToService() {
        controller.deleteEquipe(1L);

        verify(equipeService).deleteEquipe(1L);
    }

    @Test
    void getEquipeById_shouldDelegateToService() {
        Equipe equipe = equipe();
        when(equipeService.getEquipeById(1L)).thenReturn(equipe);

        assertThat(controller.getEquipeById(1L)).isSameAs(equipe);
    }

    @Test
    void getAllEquipes_shouldDelegateToService() {
        when(equipeService.getAllEquipes()).thenReturn(List.of(equipe()));

        assertThat(controller.getAllEquipes()).hasSize(1);
    }

    @Test
    void getEquipesByEntreprise_shouldDelegateToService() {
        when(equipeService.getEquipesByEntreprise(3L)).thenReturn(List.of(equipe()));

        assertThat(controller.getEquipesByEntreprise(3L)).hasSize(1);
    }

    @Test
    void assignEquipeToEntreprise_shouldDelegateToService() {
        Equipe equipe = equipe();
        when(equipeService.assignEquipeToEntreprise(1L, 3L)).thenReturn(equipe);

        assertThat(controller.assignEquipeToEntreprise(1L, 3L)).isSameAs(equipe);
    }

    @Test
    void assignEquipeToProjet_shouldDelegateToService() {
        Equipe equipe = equipe();
        when(equipeService.assignEquipeToProjet(1L, 5L)).thenReturn(equipe);

        assertThat(controller.assignEquipeToProjet(1L, 5L)).isSameAs(equipe);
    }
}
