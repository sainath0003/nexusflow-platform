import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { NexusFlowStore } from '../services/nexusflow.store';

export const tenantInterceptor: HttpInterceptorFn = (req, next) => {
  const store = inject(NexusFlowStore);
  const tenantId = store.activeTenantId();

  const cloned = req.clone({
    setHeaders: {
      'X-Tenant-ID': tenantId
    }
  });
  return next(cloned);
};