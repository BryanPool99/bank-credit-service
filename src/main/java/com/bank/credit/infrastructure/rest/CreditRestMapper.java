package com.bank.credit.infrastructure.rest;

import com.bank.credit.domain.Credit;
import com.bank.credit.domain.CreditOpening;
import com.bank.credit.domain.CreditType;
import com.bank.credit.domain.CreditUpdate;
import com.bank.credit.infrastructure.rest.generated.model.CreditRequest;
import com.bank.credit.infrastructure.rest.generated.model.CreditResponse;
import com.bank.credit.infrastructure.rest.generated.model.CreditUpdateRequest;
import org.springframework.stereotype.Component;

/**
 * Maps generated REST models to and from credit domain objects.
 */
@Component
public class CreditRestMapper {

	/**
	 * Converts an API create request into credit opening data.
	 *
	 * @param request generated credit request
	 * @return credit opening command
	 */
	public CreditOpening toOpening(CreditRequest request) {
		return new CreditOpening(
				request.getCustomerId(),
				CreditType.valueOf(request.getCreditType().name()),
				request.getCreditLimit(),
				request.getAvailableBalance(),
				request.getOutstandingDebt(),
				request.getCardNumber(),
				request.getDueDate());
	}

	/**
	 * Converts a partial update request into domain update data.
	 *
	 * @param request generated update request
	 * @return credit update command
	 */
	public CreditUpdate toUpdate(CreditUpdateRequest request) {
		return new CreditUpdate(
				request.getCreditLimit(),
				request.getAvailableBalance(),
				request.getOutstandingDebt(),
				request.getDueDate());
	}

	/**
	 * Converts a domain credit into its generated API response.
	 *
	 * @param credit domain credit
	 * @return generated API response
	 */
	public CreditResponse toResponse(Credit credit) {
		CreditResponse response = new CreditResponse(
				credit.customerId(),
				CreditResponse.CreditTypeEnum.valueOf(credit.creditType().name()),
				credit.creditLimit());
		response.setId(credit.id());
		response.setAvailableBalance(credit.availableBalance());
		response.setOutstandingDebt(credit.outstandingDebt());
		response.setCardNumber(credit.cardNumber());
		response.setDueDate(credit.dueDate());
		response.setStatus(CreditResponse.StatusEnum.valueOf(credit.status().name()));
		return response;
	}
}
