package org.prompt.service.controller;

import lombok.RequiredArgsConstructor;
import org.prompt.service.model.Prompt;
import org.prompt.service.repository.PromptRepository;
import org.prompt.service.service.PromptService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.awt.print.Pageable;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prompts")
@RequiredArgsConstructor
@CrossOrigin
public class PromptController {

    private final PromptService promptService;
    private final PromptRepository promptRepository;

    @GetMapping
    public Page<Prompt> getFilteredPrompts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String aiTool,
            @RequestParam(required = false) Boolean favorite,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size
    ) {
        return promptService.getFilteredPrompts(search, aiTool, favorite, page, size);
    }

    @GetMapping("/search")
    public Page<Prompt> searchPrompts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String aiTool,
            @RequestParam(required = false) Boolean favorite,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size
    ) {
        return promptService.getFilteredPrompts(search, aiTool, favorite, page, size);
    }

    @GetMapping("/{id}")
    public Prompt getPromptById(@PathVariable Long id, @RequestParam Long userId) {
        return promptService.getPromptById(id, userId);
    }

    @PutMapping("/{id}")
    public Prompt updatePrompt(
            @PathVariable Long id,
            @RequestParam Long userId,
            @RequestBody Prompt updatedPrompt
    ) {
        return promptService.updatePrompt(id, updatedPrompt, userId);
    }

    @GetMapping("/{id}/copy")
    public Prompt copyPromptById(@PathVariable Long id, @RequestParam Long userId) {
        return promptService.copyPrompt(id, userId);
    }

    @PostMapping
    public Prompt createPrompt(@RequestBody Prompt prompt) {
        return promptService.createPrompt(prompt);
    }

    @PutMapping("/{id}/favorite")
    public Prompt toggleFavorite(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body
    ) {
        boolean favorite = (boolean) body.get("favorite");
        Long userId = Long.parseLong(body.get("userId").toString());
        return promptService.toggleFavorite(id, favorite, userId);
    }

    @DeleteMapping("/{id}")
    public void deletePrompt(@PathVariable Long id) {
        promptService.deletePrompt(id);
    }

    @GetMapping("/stats")
    public Map<String, Long> getPromptStats() {
        long totalPrompts = promptRepository.count();
        long totalFavorites = promptRepository.countByFavoriteTrue();
        long totalCopies = promptRepository.sumCopies();
        long totalViews = promptRepository.sumViews();

        return Map.of(
                "totalPrompts", totalPrompts,
                "totalFavorites", totalFavorites,
                "totalCopies", totalCopies,
                "totalViews", totalViews
        );
    }

    @GetMapping("/stats/tool-count")
    public List<Map<String, Object>> getPromptCountByTool() {
        return promptRepository.countPromptsGroupedByAiTool();
    }

    @GetMapping("/stats/top-favorites")
    public List<Map<String, Object>> getTopFavoritedPrompts() {
        return promptRepository.topFavoritedPrompts(PageRequest.of(0, 5));
    }

    @GetMapping("/stats/top-views")
    public List<Map<String, Object>> getTopViewedPrompts() {
        return promptRepository.topViewedPrompts(PageRequest.of(0, 5));
    }

    @GetMapping("/stats/top-copies")
    public List<Map<String, Object>> getTopCopiedPrompts() {
        return promptRepository.topCopiedPrompts(PageRequest.of(0, 5));
    }

}
