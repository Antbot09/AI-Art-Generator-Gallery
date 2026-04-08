import { Directive, EventEmitter, HostListener, Output } from '@angular/core';

@Directive({
  selector: 'img[appImageError]',
  standalone: true
})
export class ImageErrorDirective {
  @Output() imgError = new EventEmitter<void>();

  @HostListener('error')
  onError() {
    this.imgError.emit();
  }
}