package com.nexusflow.order.strategy;

import com.nexusflow.order.dto.CreateOrderRequest;
import com.nexusflow.order.dto.TenantPolicy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component("STANDARD_GST")
public class StandardGstPricingStrategy implements PricingStrategy {

    private static final BigDecimal GST_RATE = new BigDecimal("0.18");
    private static final BigDecimal BULK_DISCOUNT_RATE = new BigDecimal("0.10");

    @Override
    public PricingCalculation calculate(CreateOrderRequest request, TenantPolicy policy) {
        BigDecimal gross = request.unitPrice().multiply(BigDecimal.valueOf(request.quantity()));

        BigDecimal base = (policy.isFeatureEnabled("bulkDiscount") && request.quantity() >= 10)
                ? gross.subtract(gross.multiply(BULK_DISCOUNT_RATE))
                : gross;

        base = base.setScale(2, RoundingMode.HALF_UP);
        BigDecimal tax = base.multiply(GST_RATE).setScale(2, RoundingMode.HALF_UP);
        return new PricingCalculation(base, tax, base.add(tax));
    }
}