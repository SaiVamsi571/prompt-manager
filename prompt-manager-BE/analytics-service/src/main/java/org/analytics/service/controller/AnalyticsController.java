package org.analytics.service.controller;

import lombok.RequiredArgsConstructor;
import org.analytics.service.model.AnalyticsEvent;
import org.analytics.service.repository.AnalyticsEventRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@CrossOrigin
public class AnalyticsController {

    private final AnalyticsEventRepository repository;

    @GetMapping
    public List<AnalyticsEvent> getAllEvents() {
        return repository.findAll();
    }

    @GetMapping("/user/{userId}/latest")
    public List<AnalyticsEvent> getLatestUserEvents(@PathVariable Long userId) {
        return repository.findTop5ByUserIdOrderByTimestampDesc(userId);
    }

}
