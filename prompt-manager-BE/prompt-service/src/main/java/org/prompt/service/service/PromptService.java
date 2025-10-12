package org.prompt.service.service;

import lombok.RequiredArgsConstructor;
import org.prompt.service.event.AnalyticsEventPublisher;
import org.prompt.service.model.Prompt;
import org.prompt.service.repository.PromptRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Pageable;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PromptService {

    private final PromptRepository promptRepository;
    private final AnalyticsEventPublisher analyticsPublisher;

    public List<Prompt> getAllPrompts() {
        return promptRepository.findAll();
    }

    public Page<Prompt> getFilteredPrompts(String search, String aiTool, Boolean favorite, int page, int size) {
        return promptRepository.findFilteredPrompts(search, aiTool, favorite, (Pageable) PageRequest.of(page, size));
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

    public Prompt updatePrompt(Long id, Prompt updatedPrompt, Long userId) {
        Prompt prompt = promptRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Prompt not found"));

        // Update fields — you can selectively update fields
        prompt.setTitle(updatedPrompt.getTitle());
        prompt.setContent(updatedPrompt.getContent());

        Prompt saved = promptRepository.save(prompt);

        // Analytics event
        analyticsPublisher.sendAnalyticsEvent(
                "UPDATE_PROMPT",
                id,
                userId,
                updatedPrompt.getTitle()
        );

        return saved;
    }

}
