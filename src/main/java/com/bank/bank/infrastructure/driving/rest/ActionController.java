package com.bank.bank.infrastructure.driving.rest;

import com.bank.bank.domain.usecase.ListeActions;
import com.bank.bank.infrastructure.driving.rest.dto.ActionDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/actions")
public class ActionController {

    private final ListeActions listeActions;

    public ActionController(ListeActions listeActions) {
        this.listeActions = listeActions;
    }

    @GetMapping
    public ResponseEntity<List<ActionDTO>> getActions() {
        List<ActionDTO> actions = listeActions.execute()
                .stream()
                .map(action -> new ActionDTO(
                        action.id(),
                        action.nom(),
                        action.symbole(),
                        action.prix()
                ))
                .toList();

        return ResponseEntity.ok(actions);
    }
}
