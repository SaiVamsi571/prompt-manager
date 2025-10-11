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
        prompt.setViews(prompt.getViews() + 1); // also count as view
        Prompt updated = promptRepository.save(prompt);
        analyticsPublisher.sendAnalyticsEvent("VIEW_PROMPT", id, userId, prompt.getTitle());
        return updated;
    }

    public Prompt createPrompt(Prompt prompt) {
        Prompt updated = promptRepository.save(prompt);
        analyticsPublisher.sendAnalyticsEvent("CREATE_PROMPT", prompt.getId(), prompt.getCreatedBy(), prompt.getTitle());
        return updated;
    }

    public void deletePrompt(Long id) {
        promptRepository.deleteById(id);
    }

    public Prompt copyPrompt(Long id, Long userId) {
        Prompt prompt = promptRepository.findById(id).orElseThrow();
        prompt.setCopies(prompt.getCopies() + 1);
        Prompt updated = promptRepository.save(prompt);

        analyticsPublisher.sendAnalyticsEvent("COPY_PROMPT", id, userId, prompt.getTitle());
        return updated;
    }


    public Prompt toggleFavorite(Long id, boolean favorite, Long userId) {
        Prompt prompt = promptRepository.findById(id).orElseThrow();
        prompt.setFavorite(favorite);
        Prompt updated = promptRepository.save(prompt);
        analyticsPublisher.sendAnalyticsEvent(
                favorite ? "MARK_FAVORITE" : "UNMARK_FAVORITE",
                id,
                userId,
                prompt.getTitle()
        );
        return updated;
    }
}
