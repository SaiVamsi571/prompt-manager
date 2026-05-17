package org.prompt.service.service;

import lombok.RequiredArgsConstructor;
import org.prompt.service.event.AnalyticsEventPublisher;
import org.prompt.service.event.MlEventPublisher;
import org.prompt.service.model.CleanedResponse;
import org.prompt.service.model.Prompt;
import org.prompt.service.repository.PromptRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PromptService {

    private final PromptRepository promptRepository;
    private final AnalyticsEventPublisher analyticsPublisher;
    private final MlEventPublisher mlEventPublisher;
    private final RestTemplate restTemplate = new RestTemplate();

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
        try {
            Map<String, Object> req = Map.of("title", prompt.getTitle() != null ? prompt.getTitle() : "", "content", prompt.getContent() != null ? prompt.getContent() : "");
            ResponseEntity<CleanedResponse> res = restTemplate.postForEntity("http://preprocessing-service:8001/clean-prompt", req, CleanedResponse.class);
            if (res.getBody() != null) {
                prompt.setContent(res.getBody().getCleaned_content());
            }
        } catch (Exception e) {
            System.err.println("Failed to call preprocessing service: " + e.getMessage());
        }

        Prompt updated = promptRepository.save(prompt);
        analyticsPublisher.sendAnalyticsEvent("CREATE_PROMPT", prompt.getId(), prompt.getCreatedBy(), prompt.getTitle());
        mlEventPublisher.sendPromptSavedEvent(prompt.getId(), prompt.getTitle(), prompt.getContent());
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

        try {
            Map<String, Object> req = Map.of("title", updatedPrompt.getTitle() != null ? updatedPrompt.getTitle() : "", "content", updatedPrompt.getContent() != null ? updatedPrompt.getContent() : "", "prompt_id", id);
            ResponseEntity<CleanedResponse> res = restTemplate.postForEntity("http://preprocessing-service:8001/clean-prompt", req, CleanedResponse.class);
            if (res.getBody() != null) {
                updatedPrompt.setContent(res.getBody().getCleaned_content());
            }
        } catch (Exception e) {
            System.err.println("Failed to call preprocessing service: " + e.getMessage());
        }

        // Update fields
        prompt.setTitle(updatedPrompt.getTitle());
        prompt.setContent(updatedPrompt.getContent());
        if (updatedPrompt.getAiTool() != null) {
            prompt.setAiTool(updatedPrompt.getAiTool());
        }

        Prompt saved = promptRepository.save(prompt);

        // Analytics event
        analyticsPublisher.sendAnalyticsEvent(
                "UPDATE_PROMPT",
                id,
                userId,
                updatedPrompt.getTitle()
        );
        mlEventPublisher.sendPromptSavedEvent(prompt.getId(), prompt.getTitle(), prompt.getContent());

        return saved;
    }

}
