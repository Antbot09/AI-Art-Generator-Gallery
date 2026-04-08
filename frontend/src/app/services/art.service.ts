import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

export interface ArtworkResponse {
  id: string;
  title: string;
  prompt: string;
  imageUrl: string;
  filename: string;
  likes: number;
  createdAt: string;
}

@Injectable({
  providedIn: 'root'
})
export class ArtService {
  private apiUrl = 'http://localhost:8080/api';
  private baseUrl = 'http://localhost:8080';  // Base URL for static resources
  private uploadsUrl = `${this.baseUrl}/uploads`; // URL for uploads directory

  constructor(private http: HttpClient) { }

  generateArt(data: { title: string; prompt: string }): Observable<Blob> {
    console.log('Making API request to generate art:', {
      url: `${this.apiUrl}/generate`,
      data: data
    });
    
    return this.http.post(`${this.apiUrl}/generate`, data, { 
      responseType: 'blob',
      headers: {
        'Accept': 'image/png',
        'Content-Type': 'application/json'
      }
    }).pipe(
      map(response => {
        console.log('Received response from server:', {
          isBlob: response instanceof Blob,
          size: response instanceof Blob ? response.size : 'N/A',
          type: response instanceof Blob ? response.type : typeof response
        });

        if (!response || !(response instanceof Blob)) {
          throw new Error('Invalid response received - expected Blob but got: ' + typeof response);
        }

        if (response.size === 0) {
          throw new Error('Empty response received (zero bytes)');
        }

        // Return the blob directly with content-type verification
        if (response.type !== 'image/png') {
          return new Blob([response], { type: 'image/png' });
        }
        return response;

        // Only create a new blob if the type is different
        const imageBlob = new Blob([response], { type: 'image/png' });
        console.log('Created new image blob:', {
          size: imageBlob.size,
          type: imageBlob.type,
          originalType: response.type
        });

        if (imageBlob.size === 0) {
          throw new Error('Failed to create image blob - zero bytes');
        }

        return imageBlob;
      })
    );
  }

  getRecentArtworks(): Observable<ArtworkResponse[]> {
    return this.http.get<ArtworkResponse[]>(`${this.apiUrl}/gallery/recent`)
      .pipe(
        map(artworks => artworks.map(artwork => ({
          ...artwork,
          imageUrl: this.ensureAbsoluteUrl(artwork.imageUrl) // Convert relative URLs to absolute
        })))
      );
  }

  getPopularArtworks(): Observable<ArtworkResponse[]> {
    return this.http.get<ArtworkResponse[]>(`${this.apiUrl}/gallery/popular`)
      .pipe(
        map(artworks => artworks.map(artwork => ({
          ...artwork,
          imageUrl: this.ensureAbsoluteUrl(artwork.imageUrl) // Convert relative URLs to absolute
        })))
      );
  }

  likeArtwork(artworkId: string): Observable<ArtworkResponse> {
    return this.http.post<ArtworkResponse>(`${this.apiUrl}/artwork/${artworkId}/like`, {});
  }

  private ensureAbsoluteUrl(url: string): string {
    if (!url) return '';
    if (url.startsWith('http://') || url.startsWith('https://')) {
      return url;
    }
    if (url.startsWith('/uploads/')) {
      return `${this.baseUrl}${url}`;
    }
    return `${this.uploadsUrl}/${url}`;
  }
}