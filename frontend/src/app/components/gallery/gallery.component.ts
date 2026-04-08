import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ArtService } from '../../services/art.service';
import { ArtCardComponent } from '../art-card/art-card.component';

@Component({
  selector: 'app-gallery',
  standalone: true,
  imports: [CommonModule, ArtCardComponent],
  template: `
    <div class="gallery">
      <div class="gallery-header">
        <h2>Community Gallery</h2>
        <div class="filters">
          <button [class.active]="currentView === 'recent'"
                  (click)="setView('recent')">Recent</button>
          <button [class.active]="currentView === 'popular'"
                  (click)="setView('popular')">Popular</button>
        </div>
      </div>

      <div class="loading" *ngIf="isLoading">Loading gallery...</div>

      <div class="gallery-grid" *ngIf="!isLoading">
        <app-art-card
          *ngFor="let artwork of artworks"
          [artwork]="artwork"
          (onLike)="likeArtwork($event)">
        </app-art-card>
      </div>
    </div>
  `,
  styles: [`
    .gallery {
      max-width: 1200px;
      margin: 0 auto;
    }

    .gallery-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 30px;
    }

    .filters button {
      background: none;
      border: none;
      padding: 8px 16px;
      margin-left: 10px;
      cursor: pointer;
      border-radius: 20px;
      
      &.active {
        background: #4CAF50;
        color: white;
      }
    }

    .gallery-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
      gap: 20px;
      padding: 20px 0;
    }

    .loading {
      text-align: center;
      padding: 40px;
      font-size: 18px;
      color: #666;
    }
  `]
})
export class GalleryComponent implements OnInit {
  artworks: any[] = [];
  currentView: 'recent' | 'popular' = 'recent';
  isLoading = true;

  constructor(private artService: ArtService) {}

  ngOnInit() {
    this.loadArtworks();
  }

  setView(view: 'recent' | 'popular') {
    this.currentView = view;
    this.loadArtworks();
  }

  loadArtworks() {
    this.isLoading = true;
    const request = this.currentView === 'recent' 
      ? this.artService.getRecentArtworks()
      : this.artService.getPopularArtworks();

    request.subscribe({
      next: (artworks) => {
        this.artworks = artworks;
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Error loading artworks:', error);
        this.isLoading = false;
      }
    });
  }

  likeArtwork(artworkId: string) {
    this.artService.likeArtwork(artworkId).subscribe({
      next: (updatedArtwork) => {
        this.artworks = this.artworks.map(art => 
          art.id === artworkId ? updatedArtwork : art
        );
      },
      error: (error) => console.error('Error liking artwork:', error)
    });
  }
}