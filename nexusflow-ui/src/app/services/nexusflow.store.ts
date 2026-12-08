import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { CreateOrderRequest, OrderResponse, TenantPolicy } from '../models/nexusflow.models';

@Injectable({ providedIn: 'root' })
export class NexusFlowStore {
  private readonly http = inject(HttpClient);
  private readonly tenantApi = 'http://localhost:8081/api/v1/tenants';
  private readonly orderApi = 'http://localhost:8082/api/v1/orders';

  readonly activeTenantId = signal<string>('swiftmart');
  readonly tenants = signal<TenantPolicy[]>([]);
  readonly activePolicy = signal<TenantPolicy | null>(null);
  readonly orders = signal<OrderResponse[]>([]);
  readonly loading = signal<boolean>(false);
  readonly errorMessage = signal<string | null>(null);

  readonly brandColor = computed(() =>
    this.activePolicy()?.uiBranding?.primaryColor ?? '#0f766e'
  );

  readonly requiresDrugLicense = computed(() =>
    Boolean(this.activePolicy()?.featureFlags?.['requireLicenseId'])
  );

  async initialize(): Promise<void> {
    const all = await firstValueFrom(this.http.get<TenantPolicy[]>(this.tenantApi));
    this.tenants.set(all);
    await this.switchTenant(this.activeTenantId());
  }

  async switchTenant(tenantId: string): Promise<void> {
    this.activeTenantId.set(tenantId);
    this.errorMessage.set(null);
    await this.refreshTenantWorkspace();
  }

  async refreshTenantWorkspace(): Promise<void> {
    this.loading.set(true);
    try {
      const [policy, tenantOrders] = await Promise.all([
        firstValueFrom(this.http.get<TenantPolicy>(`${this.tenantApi}/current/policy`)),
        firstValueFrom(this.http.get<OrderResponse[]>(this.orderApi))
      ]);
      this.activePolicy.set(policy);
      this.orders.set(tenantOrders);
    } catch (err: any) {
      this.errorMessage.set(err?.error?.detail ?? 'Failed to load tenant workspace.');
    } finally {
      this.loading.set(false);
    }
  }

  async submitOrder(payload: CreateOrderRequest): Promise<boolean> {
    this.errorMessage.set(null);
    try {
      await firstValueFrom(this.http.post<OrderResponse>(this.orderApi, payload));
      await this.refreshTenantWorkspace();
      return true;
    } catch (err: any) {
      this.errorMessage.set(err?.error?.detail ?? 'Order rejected by tenant policy.');
      return false;
    }
  }

  async approveOrder(orderId: string): Promise<void> {
    this.errorMessage.set(null);
    try {
      await firstValueFrom(this.http.patch<OrderResponse>(`${this.orderApi}/${orderId}/approve`, {}));
      await this.refreshTenantWorkspace();
    } catch (err: any) {
      this.errorMessage.set(err?.error?.detail ?? 'Failed to approve order.');
    }
  }
}