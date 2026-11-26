package com.learningplatform.controller;

import com.learningplatform.model.Badge;
import com.learningplatform.model.User;
import com.learningplatform.model.UserBadge;
import com.learningplatform.repository.BadgeRepository;
import com.learningplatform.service.AuthService;
import com.learningplatform.service.BadgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/badges")
public class BadgeController {

    @Autowired
    private BadgeService badgeService;

    @Autowired
    private BadgeRepository badgeRepository;

    @Autowired
    private AuthService authService;

    @GetMapping("/all")
    public ResponseEntity<List<Badge>> getAllBadges() {
        return ResponseEntity.ok(badgeRepository.findAll());
    }

    @GetMapping("/my")
    public ResponseEntity<List<UserBadge>> getMyBadges() {
        User user = authService.getCurrentUser();
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(badgeService.getUserBadges(user));
    }
}
