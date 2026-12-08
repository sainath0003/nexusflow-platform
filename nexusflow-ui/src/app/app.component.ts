import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe, KeyValuePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { NexusFlowStore } from './services/nexusflow.store';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [FormsModule, CurrencyPipe, KeyValuePipe],
  template: `
    <div class="shell" [style.--brand]="store.brandColor()">
      <header class="topbar">
        <div class="brand">
          <span class="logo">NF</span>
          <div>
            <h1>NexusFlow Multi-Tenant Engine</h1>
            <small>X-Tenant-ID Isolation &bull; Strategy Rule Engine &bull; Transactional Outbox</small>
          </div>
        </div>

        <div class="tenant-switcher">
          <label for="tenantSelect">Active Company:</label>
          <select
            id="tenantSelect"
            [ngModel]="store.activeTenantId()"
            (ngModelChange)="onTenantChange($event)">
            @for (t of store.tenants(); track t.tenantId) {
              <option [value]="t.tenantId">{{ t.companyName }} ({{ t.tier }})</option>
            }
          </select>
        </div>
      </header>

      @if (store.activePolicy(); as policy) {
        <section class="policy-banner">
          <div>
            <span class="badge">{{ policy.uiBranding.badge || policy.tier }}</span>
            <h2>{{ policy.companyName }}</h2>
            <p class="meta">
              Pricing Strategy: <strong>{{ policy.pricingStrategy }}</strong> &bull;
              Approval Strategy: <strong>{{ policy.approvalStrategy }}</strong> &bull;
              Auto-Approve Limit: <strong>{{ policy.autoApproveLimit | currency:'INR' }}</strong> &bull;
              Quota: <strong>{{ policy.rateLimitPerMin }} req/min</strong>
            </p>
          </div>
          <div class="flags">
            @for (entry of policy.featureFlags | keyvalue; track entry.key) {
              <span class="flag-chip">{{ entry.key }}: {{ entry.value }}</span>
            }
          </div>
        </section>
      }

      @if (store.errorMessage(); as err) {
        <div class="alert-error">
          <strong>Policy / Validation Alert:</strong> {{ err }}
        </div>
      }

      <main class="grid">
        <section class="card">
          <h3>Create Tenant Order</h3>
          <form (ngSubmit)="createOrder()" class="form-stack">
            <label>
              Customer / Hospital Name
              <input type="text" [(ngModel)]="customerName" name="customerName" required />
            </label>

            <label>
              Item SKU
              <input type="text" [(ngModel)]="itemSku" name="itemSku" required />
            </label>

            <div class="row-2">
              <label>
                Quantity
                <input type="number" [(ngModel)]="quantity" name="quantity" min="1" required />
              </label>

              <label>
                Unit Price (INR)
                <input type="number" [(ngModel)]="unitPrice" name="unitPrice" min="1" required />
              </label>
            </div>

            @if (store.requiresDrugLicense()) {
              <label class="compliance-field">
                Drug License No (Mandatory for Regulated Pharma)
                <input
                  type="text"
                  [(ngModel)]="drugLicenseNo"
                  name="drugLicenseNo"
                  placeholder="e.g. DL-AP-2026-9981" />
              </label>
            }

            <button type="submit" class="btn-primary">Submit Order</button>
          </form>
        </section>

        <section class="card">
          <div class="card-header">
            <h3>Isolated Tenant Order Ledger ({{ store.orders().length }})</h3>
            <button type="button" class="btn-secondary" (click)="store.refreshTenantWorkspace()">Refresh</button>
          </div>

          @if (store.orders().length === 0) {
            <p class="empty">No orders recorded for this tenant yet.</p>
          } @else {
            <div class="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Customer</th>
                    <th>SKU &times; Qty</th>
                    <th>Base</th>
                    <th>Tax</th>
                    <th>Final</th>
                    <th>Status</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  @for (o of store.orders(); track o.id) {
                    <tr>
                      <td>
                        <strong>{{ o.customerName }}</strong><br />
                        <small class="mono">{{ o.id.slice(0, 8) }}</small>
                      </td>
                      <td>{{ o.itemSku }} &times; {{ o.quantity }}</td>
                      <td>{{ o.baseAmount | currency:'INR' }}</td>
                      <td>{{ o.taxAmount | currency:'INR' }}</td>
                      <td><strong>{{ o.finalAmount | currency:'INR' }}</strong></td>
                      <td>
                        <span class="status-pill" [attr.data-status]="o.status">{{ o.status }}</span>
                      </td>
                      <td>
                        @if (o.status.startsWith('PENDING')) {
                          <button type="button" class="btn-approve" (click)="store.approveOrder(o.id)">
                            Approve
                          </button>
                        } @else {
                          <span class="done-text">Settled</span>
                        }
                      </td>
                    </tr>
                  }
                </tbody>
              </table>
            </div>
          }
        </section>
      </main>
    </div>
  `,
  styles: [`
    :host { font-family: system-ui, -apple-system, sans-serif; color: #0f172a; }
    .shell { --brand: #0f766e; min-height: 100vh; background: #f8fafc; padding: 24px; }
    .topbar { display: flex; justify-content: space-between; align-items: center; background: #fff; padding: 16px 24px; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.08); border-left: 6px solid var(--brand); }
    .brand { display: flex; align-items: center; gap: 14px; }
    .logo { background: var(--brand); color: #fff; font-weight: 700; padding: 10px 12px; border-radius: 8px; }
    .brand h1 { margin: 0; font-size: 1.2rem; }
    .brand small { color: #64748b; }
    .tenant-switcher { display: flex; align-items: center; gap: 10px; }
    select, input { padding: 8px 12px; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 0.95rem; }
    .policy-banner { margin-top: 18px; background: #fff; padding: 18px 24px; border-radius: 12px; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.06); }
    .policy-banner h2 { margin: 6px 0; font-size: 1.15rem; }
    .badge { background: var(--brand); color: #fff; font-size: 0.75rem; font-weight: 600; padding: 3px 10px; border-radius: 999px; }
    .meta { margin: 0; color: #475569; font-size: 0.9rem; }
    .flags { display: flex; gap: 8px; flex-wrap: wrap; }
    .flag-chip { background: #f1f5f9; border: 1px solid #e2e8f0; padding: 4px 10px; border-radius: 6px; font-size: 0.8rem; font-family: monospace; }
    .alert-error { margin-top: 16px; background: #fef2f2; border: 1px solid #fecaca; color: #991b1b; padding: 12px 16px; border-radius: 10px; }
    .grid { margin-top: 18px; display: grid; grid-template-columns: 360px 1fr; gap: 20px; align-items: start; }
    @media (max-width: 960px) { .grid { grid-template-columns: 1fr; } }
    .card { background: #fff; padding: 20px; border-radius: 12px; box-shadow: 0 1px 3px rgba(0,0,0,0.06); }
    .card h3 { margin-top: 0; }
    .card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
    .card-header h3 { margin: 0; }
    .form-stack { display: flex; flex-direction: column; gap: 12px; }
    .form-stack label { display: flex; flex-direction: column; gap: 4px; font-size: 0.88rem; font-weight: 600; color: #334155; }
    .row-2 { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; }
    .compliance-field { background: #eff6ff; padding: 10px; border-radius: 8px; border: 1px solid #bfdbfe; }
    .btn-primary { background: var(--brand); color: #fff; border: none; padding: 10px 16px; border-radius: 8px; font-weight: 600; cursor: pointer; }
    .btn-secondary { background: #f1f5f9; border: 1px solid #cbd5e1; padding: 6px 12px; border-radius: 8px; cursor: pointer; }
    .btn-approve { background: #16a34a; color: #fff; border: none; padding: 5px 10px; border-radius: 6px; cursor: pointer; font-size: 0.8rem; }
    .table-wrap { overflow-x: auto; }
    table { width: 100%; border-collapse: collapse; font-size: 0.9rem; }
    th, td { text-align: left; padding: 10px 8px; border-bottom: 1px solid #e2e8f0; }
    .mono { font-family: monospace; color: #64748b; }
    .status-pill { padding: 3px 8px; border-radius: 6px; font-size: 0.75rem; font-weight: 600; background: #fef3c7; color: #92400e; }
    .status-pill[data-status="AUTO_APPROVED"], .status-pill[data-status="MANUALLY_APPROVED"] { background: #dcfce7; color: #166534; }
    .done-text { color: #64748b; font-size: 0.82rem; }
    .empty { color: #64748b; text-align: center; padding: 24px 0; }
  `]
})
export class AppComponent implements OnInit {
  readonly store = inject(NexusFlowStore);

  customerName = 'Arjun Rao';
  itemSku = 'LAPTOP-STAND-01';
  quantity = 10;
  unitPrice = 1000;
  drugLicenseNo = '';

  async ngOnInit(): Promise<void> {
    await this.store.initialize();
  }

  async onTenantChange(tenantId: string): Promise<void> {
    this.drugLicenseNo = '';
    if (tenantId === 'medcore') {
      this.customerName = 'City Care Hospital';
      this.itemSku = 'INSULIN-VIAL-50';
    } else {
      this.customerName = 'Arjun Rao';
      this.itemSku = 'LAPTOP-STAND-01';
    }
    await this.store.switchTenant(tenantId);
  }

  async createOrder(): Promise<void> {
    const metadata: Record<string, unknown> = {};
    if (this.drugLicenseNo.trim()) {
      metadata['drugLicenseNo'] = this.drugLicenseNo.trim();
    }

    await this.store.submitOrder({
      customerName: this.customerName,
      itemSku: this.itemSku,
      quantity: Number(this.quantity),
      unitPrice: Number(this.unitPrice),
      metadata
    });
  }
}