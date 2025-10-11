package org.prompt.service.controller;

import lombok.RequiredArgsConstructor;
import org.prompt.service.model.Prompt;
import org.prompt.service.service.PromptService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prompts")
@RequiredArgsConstructor
@CrossOrigin
public class PromptController {

    private final PromptService promptService;

    @GetMapping
    public List<Prompt> getAllPrompts() {
        return promptService.getAllPrompts();
    }

    @GetMapping("/{id}")
    public Prompt getPromptById(@PathVariable Long id, @RequestParam Long userId) {
        return promptService.getPromptById(id, userId);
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
}
