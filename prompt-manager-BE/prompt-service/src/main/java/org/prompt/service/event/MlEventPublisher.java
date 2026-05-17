package org.prompt.service.event;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class MlEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void sendPromptSavedEvent(Long promptId, String title, String content) {
        Map<String, Object> event = Map.of(
                "id", promptId,
                "title", title != null ? title : "",
                "content", content != null ? content : ""
        );
        rabbitTemplate.convertAndSend("prompt.saved", event);
    }
}
