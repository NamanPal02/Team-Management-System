package com.teamflow.controller;

import com.teamflow.dto.UserResponse;
import com.teamflow.service.TeamMemberService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams/{teamId}/members")
public class TeamMemberController {

    private final TeamMemberService teamMemberService;

    public TeamMemberController(
            TeamMemberService teamMemberService) {
        this.teamMemberService = teamMemberService;
    }

    @PostMapping("/{userId}")
    public ResponseEntity<UserResponse> addMember(
            @PathVariable("teamId") Long teamId,
            @PathVariable("userId") Long userId) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(teamMemberService.addMember(teamId, userId));
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getMembers(
            @PathVariable("teamId") Long teamId) {

        return ResponseEntity.ok(
                teamMemberService.getMembers(teamId));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable("teamId") Long teamId,
            @PathVariable("userId") Long userId) {

        teamMemberService.removeMember(teamId, userId);

        return ResponseEntity.noContent().build();
    }
}