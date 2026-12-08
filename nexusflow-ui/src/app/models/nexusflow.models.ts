export interface TenantPolicy {
  tenantId: string;
  companyName: string;
  tier: string;
  active: boolean;
  approvalStrategy: string;
  pricingStrategy: string;
  autoApproveLimit: number;
  rateLimitPerMin: number;
  webhookUrl: string;
  featureFlags: Record<string, unknown>;
  uiBranding: {
    primaryColor?: string;
    badge?: string;
  };
}

export interface CreateOrderRequest {
  customerName: string;
  itemSku: string;
  quantity: number;
  unitPrice: number;
  metadata?: Record<string, unknown>;
}

export interface OrderResponse {
  id: string;
  tenantId: string;
  customerName: string;
  itemSku: string;
  quantity: number;
  baseAmount: number;
  taxAmount: number;
  finalAmount: number;
  status: string;
  appliedPricingStrategy: string;
  appliedApprovalStrategy: string;
  metadata: Record<string, unknown>;
  createdAt: string;
}