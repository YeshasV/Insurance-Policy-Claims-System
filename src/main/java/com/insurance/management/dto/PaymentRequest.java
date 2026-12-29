
package com.insurance.management.dto;

import com.insurance.management.entity.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public class PaymentRequest {

	@NotNull(message = "Policy ID is required")
	private Long policyId;

	@NotNull(message = "Payment method is required")
	private PaymentMethod paymentMethod;

    public PaymentRequest() {
    }

    public Long getPolicyId() {
        return policyId;
    }

    public void setPolicyId(Long policyId) {
        this.policyId = policyId;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
