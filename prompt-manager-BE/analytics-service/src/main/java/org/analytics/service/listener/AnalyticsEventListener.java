package org.analytics.service.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.analytics.service.model.AnalyticsEvent;
import org.analytics.service.repository.AnalyticsEventRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import static org.analytics.service.config.RabbitMQConfig.ANALYTICS_QUEUE;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsEventListener {

    private final AnalyticsEventRepository repository;

    // Directly receive AnalyticsEvent now (JSON → AnalyticsEvent automatic conversion)
    @RabbitListener(queues = ANALYTICS_QUEUE)
    public void handleAnalyticsEvent(AnalyticsEvent event) {
        log.info("📩 Received event: {}", event);
        repository.save(event);
        log.info("Saved analytics event with ID {}", event.getId());
    }
}
