package com.learningplatform.service;

import com.learningplatform.model.Badge;
import com.learningplatform.model.User;
import com.learningplatform.model.UserBadge;
import com.learningplatform.repository.BadgeRepository;
import com.learningplatform.repository.UserBadgeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BadgeService {

    @Autowired
    private BadgeRepository badgeRepository;

    @Autowired
    private UserBadgeRepository userBadgeRepository;

    public Optional<String> checkAndAwardBadge(User user, String badgeCode) {
        Optional<Badge> badgeOpt = badgeRepository.findByCode(badgeCode);
        if (badgeOpt.isPresent()) {
            Badge badge = badgeOpt.get();
            if (!userBadgeRepository.existsByUserAndBadge(user, badge)) {
                UserBadge userBadge = new UserBadge(user, badge);
                userBadgeRepository.save(userBadge);
                return Optional.of(badge.getTitle());
            }
        }
        return Optional.empty();
    }

    public List<UserBadge> getUserBadges(User user) {
        return userBadgeRepository.findByUser(user);
    }
}
