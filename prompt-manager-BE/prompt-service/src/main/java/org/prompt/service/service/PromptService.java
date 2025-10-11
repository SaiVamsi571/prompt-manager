package org.prompt.service.service;

import lombok.RequiredArgsConstructor;
import org.prompt.service.event.AnalyticsEventPublisher;
import org.prompt.service.model.Prompt;
import org.prompt.service.repository.PromptRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PromptService {

    private final PromptRepository promptRepository;
    private final AnalyticsEventPublisher analyticsPublisher;

    public List<Prompt> getAllPrompts() {
        return promptRepository.findAll();
    }

    public Prompt getPromptById(Long id, Long userId) {
        Prompt prompt = promptRepository.findById(id).orElseThrow();
        analyticsPublisher.sendAnalyticsEvent("VIEW_PROMPT", id, userId);
        return prompt;
    }

    public Prompt createPrompt(Prompt prompt) {
        return promptRepository.save(prompt);
    }

    public Prompt toggleFavorite(Long id, boolean favorite, Long userId) {
        Prompt prompt = promptRepository.findById(id).orElseThrow();
        prompt.setFavorite(favorite);
        Prompt updated = promptRepository.save(prompt);
        analyticsPublisher.sendAnalyticsEvent(
                favorite ? "MARK_FAVORITE" : "UNMARK_FAVORITE",
                id,
                userId
        );
        return updated;
    }
}
