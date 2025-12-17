import { Injectable } from '@angular/core';
import { MessageService, ToastMessageOptions } from 'primeng/api';

/**
 * Union type of all severities supported by the app.
 *
 * @author Zied DAMMAK
 */
export type ToastSeverity = 'success' | 'info' | 'warn' | 'error' | 'contrast' | 'secondary';

/**
 * Service responsible for showing toast notifications across the application.
 *
 * @remarks
 * Relies on PrimeNG's `MessageService`.
 *
 * @example
 * ```ts
 * // Minimal usage
 * this.toastService.show('success', 'Operation completed');
 *
 * // With custom summary
 * this.toast.show('error', 'Could not save record', 'Save failed');
 * ```
 *
 * @author Zied DAMMAK
 */
@Injectable({ providedIn: 'root' })
export class ToastService {
  private readonly TOAST_LIFE: number = 5000;

  constructor(private readonly messageService: MessageService) {}

  /**
   * Displays a toast message.
   *
   * @param severity - Visual style of the toast (`success`, `info`, `warn`, `error`, `contrast`, `secondary`).
   * @param detail   - Main body of the message.
   * @param summary  - Optional heading. Defaults to the capitalized severity.
   */
  show(severity: ToastSeverity, detail: string, summary?: string): void {
    const effectiveSummary = summary ?? severity.charAt(0).toUpperCase() + severity.slice(1);

    const message: ToastMessageOptions = {
      severity,
      summary: effectiveSummary,
      detail,
      life: this.TOAST_LIFE,
    };

    this.messageService.add(message);
  }

  /**
   * Convenience wrapper that shows a **success** toast.
   *
   * @param detail  - Main body of the message.
   * @param summary - Optional heading (defaults to “Success”).
   */
  success(detail: string, summary?: string): void {
    this.show('success', detail, summary);
  }

  /**
   * Convenience wrapper that shows an **error** toast.
   *
   * @param detail  - Main body of the message.
   * @param summary - Optional heading (defaults to “Error”).
   */
  error(detail: string, summary?: string): void {
    this.show('error', detail, summary);
  }
}
