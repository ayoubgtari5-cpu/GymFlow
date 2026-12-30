package com.gymflow.performanceservice.controller;

import com.gymflow.performanceservice.dto.BadgeResponse;
import com.gymflow.performanceservice.service.BadgeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/badges")
@Tag(name = "Badges", description = "Badges calcules a partir des mesures et des objectifs")
public class BadgeController {

    private final BadgeService badgeService;

    public BadgeController(BadgeService badgeService) {
        this.badgeService = badgeService;
    }

    @GetMapping
    @Operation(summary = "Badges d'un membre", description = "Tous les badges, avec obtenu = true ou false.")
    public List<BadgeResponse> getBadges(@RequestParam Long membreId) {
        return badgeService.getBadges(membreId);
    }
}
