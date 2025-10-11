package org.prompt.service.event;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class AnalyticsEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.analytics.queue}")
    private String analyticsQueue;

    public void sendAnalyticsEvent(String eventType, Long promptId, Long userId, String title) {
        Map<String, Object> event = Map.of(
                "eventType", eventType,
                "promptId", promptId,
                "userId", userId,
                "title", title,
                "timestamp", System.currentTimeMillis()
        );
        rabbitTemplate.convertAndSend(analyticsQueue, event);
    }
}
