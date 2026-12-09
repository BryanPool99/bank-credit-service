package com.bank.credit.infrastructure.persistence.mongo;

import com.bank.credit.domain.CreditStatus;
import com.bank.credit.domain.CreditType;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * MongoDB representation of an active credit product.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "credits")
public class CreditDocument {

	@Id
	private String id;

	@Indexed
	private String customerId;

	private CreditType creditType;

	private BigDecimal creditLimit;

	private BigDecimal availableBalance;

	private BigDecimal outstandingDebt;

	private String cardNumber;

	private LocalDate dueDate;

	@Indexed
	private CreditStatus status;
}
