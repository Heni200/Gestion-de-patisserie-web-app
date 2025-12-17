import { DOCUMENT } from '@angular/common';
import { AfterViewInit, Directive, ElementRef, EventEmitter, Inject, OnDestroy, Output } from '@angular/core';
import { filter, fromEvent, Subscription } from 'rxjs';

/**
 * A standalone directive that emits an event when a click occurs outside
 * the host element. Useful for closing dropdowns, modals, tooltips, etc.
 *
 * @example
 * ```HTML
 * <div (clickOutside)="onCloseDropdown()"></div>
 * ```
 *
 * @author Zied DAMMAK
 */
@Directive({
  selector: '[clickOutside]',
  standalone: true,
})
export class ClickOutsideDirective implements AfterViewInit, OnDestroy {
  /**
   * Event emitted when a click occurs outside the host element.
   */
  @Output() clickOutside = new EventEmitter<void>();

  /**
   * Subscription to the global document click event.
   */
  documentClickSubscription: Subscription | undefined;

  /**
   * @param element Reference to the host DOM element.
   * @param document Reference to the global document object (injected).
   */
  constructor(private element: ElementRef, @Inject(DOCUMENT) private document: Document) {}

  /**
   * After the view is initialized, subscribes to document click events
   * and checks if the click occurred outside the host element.
   */
  ngAfterViewInit(): void {
    this.documentClickSubscription = fromEvent(this.document, 'click')
      .pipe(
        filter((event) => {
          return !this.isInside(event.target as HTMLElement);
        }),
      )
      .subscribe(() => {
        this.clickOutside.emit();
      });
  }

  /**
   * Unsubscribes from document click events to prevent memory leaks.
   */
  ngOnDestroy(): void {
    this.documentClickSubscription?.unsubscribe();
  }

  /**
   * Checks whether the clicked element is inside the host element.
   *
   * @param elementToCheck The element that was clicked.
   * @returns `true` if the clicked element is inside the host; otherwise `false`.
   */
  isInside(elementToCheck: HTMLElement): boolean {
    return elementToCheck === this.element.nativeElement || this.element.nativeElement.contains(elementToCheck);
  }
}
