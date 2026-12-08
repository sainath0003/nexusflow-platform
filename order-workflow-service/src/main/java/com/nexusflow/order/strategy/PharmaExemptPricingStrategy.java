package com.nexusflow.order.strategy;

import com.nexusflow.order.dto.CreateOrderRequest;
import com.nexusflow.order.dto.TenantPolicy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component("PHARMA_EXEMPT")
public class PharmaExemptPricingStrategy implements PricingStrategy {

    private static final BigDecimal ESSENTIAL_MED_TAX = new BigDecimal("0.05");

    @Override
    public PricingCalculation calculate(CreateOrderRequest request, TenantPolicy policy) {
        BigDecimal base = request.unitPrice()
                .multiply(BigDecimal.valueOf(request.quantity()))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal tax = base.multiply(ESSENTIAL_MED_TAX).setScale(2, RoundingMode.HALF_UP);
        return new PricingCalculation(base, tax, base.add(tax));
    }
}