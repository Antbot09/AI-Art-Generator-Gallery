import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ImageErrorDirective } from '../../directives/image-error.directive';

interface Artwork {
  id: string;
  title: string;
  prompt: string;
  imageUrl: string;
  likes: number;
  createdAt: string;
}

@Component({
  standalone: true,
  imports: [CommonModule, ImageErrorDirective],
  selector: 'app-art-card',
  template: `
    <div class="art-card">
      <img [src]="artwork.imageUrl" [alt]="artwork.title" class="art-image" appImageError (imgError)="onImageError()">
      <div class="art-info">
        <h3>{{ artwork.title }}</h3>
        <p class="prompt">{{ artwork.prompt }}</p>
        <div class="actions">
          <button class="like-button" (click)="like()">
            ❤️ {{ artwork.likes }}
          </button>
          <span class="date">{{ artwork.createdAt | date:'mediumDate' }}</span>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .art-card {
      background: white;
      border-radius: 8px;
      overflow: hidden;
      box-shadow: 0 2px 8px rgba(0,0,0,0.1);
      transition: transform 0.2s;
      
      &:hover {
        transform: translateY(-4px);
      }
    }

    .art-image {
      width: 100%;
      aspect-ratio: 1;
      object-fit: contain;
      background: #f9f9f9;
    }

    .art-info {
      padding: 16px;

      h3 {
        margin: 0 0 8px;
        font-size: 18px;
      }

      .prompt {
        color: #666;
        font-size: 14px;
        margin: 0 0 16px;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
    }

    .actions {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .like-button {
      background: none;
      border: none;
      padding: 8px;
      cursor: pointer;
      display: flex;
      align-items: center;
      gap: 4px;
      
      &:hover {
        opacity: 0.8;
      }
    }

    .date {
      color: #999;
      font-size: 14px;
    }
  `]
})
export class ArtCardComponent {
  @Input() artwork!: Artwork;
  @Output() onLike = new EventEmitter<string>();

  onImageError() {
    console.error(`Failed to load image for artwork: ${this.artwork.title}`);
    // You could set a default/fallback image here if needed
  }

  like() {
    this.onLike.emit(this.artwork.id);
  }
}