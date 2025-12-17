import { CommonModule } from '@angular/common';
import { Component, Input, OnInit, Output, EventEmitter } from '@angular/core';

export interface Toast {
  id: number;
  message: string;
  type: 'success' | 'error' | 'warning' | 'info';
  duration?: number;
}

@Component({
  selector: 'app-toast',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './toast.component.html',
  styleUrls: ['./toast.component.css']
})
export class ToastComponent implements OnInit {
  @Input() toast!: Toast;
  @Output() removeToast = new EventEmitter<number>();
  
  ngOnInit(): void {
    if (this.toast.duration && this.toast.duration > 0) {
      setTimeout(() => {
        this.remove();
      }, this.toast.duration);
    }
  }

  remove(): void {
    this.removeToast.emit(this.toast.id);
  }

  getIcon(): string {
    switch (this.toast.type) {
      case 'success': return '✓';
      case 'error': return '✕';
      case 'warning': return '⚠';
      case 'info': return 'ℹ';
      default: return 'ℹ';
    }
  }

  getClasses(): string {
    const baseClasses = 'flex items-center p-4 mb-4 rounded-lg shadow-lg max-w-xs';
    
    switch (this.toast.type) {
      case 'success':
        return `${baseClasses} bg-green-100 text-green-800 border border-green-200`;
      case 'error':
        return `${baseClasses} bg-red-100 text-red-800 border border-red-200`;
      case 'warning':
        return `${baseClasses} bg-yellow-100 text-yellow-800 border border-yellow-200`;
      case 'info':
        return `${baseClasses} bg-blue-100 text-blue-800 border border-blue-200`;
      default:
        return `${baseClasses} bg-gray-100 text-gray-800 border border-gray-200`;
    }
  }
}
