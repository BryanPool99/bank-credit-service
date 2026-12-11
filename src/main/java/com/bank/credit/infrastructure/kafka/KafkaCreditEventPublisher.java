package com.bank.credit.infrastructure.kafka;

import com.bank.credit.application.port.out.CreditEventPublisherPort;
import com.bank.credit.domain.Credit;
import com.bank.credit.domain.DebtEventStatus;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes credit lifecycle events to Kafka.
 */
@Component
public class KafkaCreditEventPublisher implements CreditEventPublisherPort {

	private final KafkaTemplate<String, Object> kafkaTemplate;

	private final String topic;

	/**
	 * Creates the publisher with the configured topic.
	 *
	 * @param kafkaTemplate Kafka template
	 * @param topic overdue-debt topic name
	 */
	public KafkaCreditEventPublisher(
			KafkaTemplate<String, Object> kafkaTemplate,
			@Value("${bank.kafka.topics.overdue-debt}") String topic) {
		this.kafkaTemplate = kafkaTemplate;
		this.topic = topic;
	}

	/**
	 * Publishes an overdue-debt transition keyed by customer.
	 *
	 * @param credit affected credit product
	 * @param status transition that occurred
	 * @param reason human-readable justification
	 */
	@Override
	public void publishOverdueDebt(Credit credit, DebtEventStatus status, String reason) {
		OverdueDebtEvent event = new OverdueDebtEvent(
				UUID.randomUUID().toString(),
				credit.customerId(),
				credit.id(),
				status.name(),
				credit.outstandingDebt(),
				credit.dueDate(),
				reason,
				Instant.now());
		kafkaTemplate.send(topic, credit.customerId(), event);
	}
}
