import { Component, NgZone } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';
import { ArtService } from '../../services/art.service';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-generator',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="generator">
      <h2>Create AI Art</h2>
      <form [formGroup]="artForm" (ngSubmit)="generateArt()">
        <div class="form-group">
          <label for="title">Title</label>
          <input id="title" type="text" formControlName="title" 
                 placeholder="Give your artwork a title">
          <div class="error-message" *ngIf="artForm.get('title')?.touched && artForm.get('title')?.errors?.['required']">
            Title is required
          </div>
        </div>
        <div class="form-group">
          <label for="prompt">Prompt</label>
          <textarea id="prompt" formControlName="prompt" rows="4"
                   placeholder="A detailed description of the image you want to generate..."></textarea>
          <div class="error-message" *ngIf="artForm.get('prompt')?.touched && artForm.get('prompt')?.errors?.['required']">
            Prompt is required
          </div>
          <div class="error-message" *ngIf="artForm.get('prompt')?.touched && artForm.get('prompt')?.errors?.['minlength']">
            Prompt must be at least 10 characters
          </div>
        </div>
        <button type="submit" [disabled]="artForm.invalid || isGenerating" class="generate-button">
          {{ isGenerating ? 'Generating...' : 'Generate Art' }}
        </button>
      </form>

      <div class="preview">
        <h3>{{ artForm.get('title')?.value || 'Generated Art' }}</h3>
        <div class="image-container" [class.loading]="isLoading">
          <div class="image-wrapper">
            <img #artImage
                 *ngIf="imageBlobUrl"
                 [attr.src]="getSafeUrl(imageBlobUrl)" 
                 [alt]="artForm.get('title')?.value || 'Generated Art'"
                 (error)="handleImageError($event)"
                 (load)="handleImageLoad($event)"
                 style="display: block; max-width: 100%; width: auto; height: auto; margin: 0 auto;"
                 [class.hidden]="isLoading"
                 crossorigin="anonymous"
                 decoding="async"
                 fetchpriority="high"
                 loading="eager">
          </div>
          <div class="loading-overlay" *ngIf="isLoading">
            <div class="loading-spinner"></div>
            <span>{{ isGenerating ? 'Generating art...' : 'Loading image...' }}</span>
          </div>
        </div>
        <div *ngIf="imageError" class="error-message">
          {{ imageError }}
        </div>
        <div *ngIf="debugInfo" class="debug-info">
          <p>Image size: {{ debugInfo.size }} bytes</p>
          <p>Content type: {{ debugInfo.type }}</p>
          <p>Image URL: {{ imageBlobUrl }}</p>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .generator {
      max-width: 800px;
      margin: 0 auto;
      padding: 20px;
    }

    h2 {
      color: #333;
      margin-bottom: 30px;
      text-align: center;
      font-size: 2rem;
    }
    
    .form-group {
      margin-bottom: 24px;
    }
    
    label {
      display: block;
      margin-bottom: 8px;
      font-weight: 500;
      color: #444;
    }
    
    input, textarea {
      width: 100%;
      padding: 12px;
      border: 2px solid #e0e0e0;
      border-radius: 8px;
      font-size: 16px;
      transition: border-color 0.3s;
      
      &:focus {
        outline: none;
        border-color: #4CAF50;
      }
    }

    textarea {
      min-height: 120px;
      resize: vertical;
    }
    
    .generate-button {
      background: #4CAF50;
      color: white;
      padding: 14px 28px;
      border: none;
      border-radius: 8px;
      font-size: 16px;
      cursor: pointer;
      width: 100%;
      transition: background-color 0.3s;
      
      &:hover:not(:disabled) {
        background: #45a049;
      }
      
      &:disabled {
        background: #cccccc;
        cursor: not-allowed;
      }
    }

    .error-message {
      color: #dc3545;
      font-size: 14px;
      margin-top: 6px;
    }

    .hidden {
      display: none !important;
    }

    .preview {
      margin-top: 40px;
      text-align: center;

      h3 {
        color: #333;
        margin-bottom: 20px;
      }

      .image-container {
        position: relative;
        width: 100%;
        max-width: 800px;
        min-height: 400px;
        margin: 0 auto;
        background: #ffffff;
        border-radius: 12px;
        overflow: hidden;
        border: 1px solid #e0e0e0;

        &.loading {
          min-height: 300px;
          background: #f8f9fa;
          border: 2px dashed #dee2e6;
        }

        .image-wrapper {
          width: 100%;
          height: 100%;
          display: flex;
          align-items: center;
          justify-content: center;
          padding: 20px;

          img {
            max-width: 100%;
            max-height: 600px;
            width: auto;
            height: auto;
            object-fit: contain;
            border-radius: 8px;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
          }
        }

        .loading-overlay {
          position: absolute;
          top: 0;
          left: 0;
          right: 0;
          bottom: 0;
          background: rgba(255, 255, 255, 0.9);
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          font-size: 1.2em;
          color: #666;
          gap: 1rem;

          .loading-spinner {
            width: 40px;
            height: 40px;
            border: 4px solid #f3f3f3;
            border-top: 4px solid #4CAF50;
            border-radius: 50%;
            animation: spin 1s linear infinite;
          }
        }
      }

      .debug-info {
        margin-top: 20px;
        padding: 15px;
        background: #f8f9fa;
        border-radius: 8px;
        font-family: monospace;
        text-align: left;
      }

      @keyframes spin {
        0% { transform: rotate(0deg); }
        100% { transform: rotate(360deg); }
      }
    }
  `]
})
export class GeneratorComponent {
  public artForm: FormGroup;
  public isGenerating = false;
  public isLoading = false;
  public imageBlobUrl: string | null = null;
  public imageError: string | null = null;
  public debugInfo: { size: number; type: string } | null = null;

  constructor(
    private fb: FormBuilder, 
    private artService: ArtService,
    private sanitizer: DomSanitizer,
    private zone: NgZone
  ) {
    this.artForm = this.fb.group({
      title: ['', Validators.required],
      prompt: ['', [Validators.required, Validators.minLength(10)]]
    });
  }

  public generateArt(): void {
    // Reset the form state if it's invalid
    if (this.artForm.invalid) {
      this.artForm.markAllAsTouched();
      return;
    }

    // Reset state before generating
    this.zone.run(() => {
      this.imageError = null;
      this.debugInfo = null;
      this.isGenerating = true;
      this.isLoading = true;
      
      // Clean up previous blob URL if it exists
      if (this.imageBlobUrl) {
        URL.revokeObjectURL(this.imageBlobUrl);
        console.log('Revoked previous blob URL:', this.imageBlobUrl);
        this.imageBlobUrl = null;
      }
    });

    console.log('Calling art service to generate image...', this.artForm.value);
    
    this.artService.generateArt(this.artForm.value).subscribe({
      next: (blob: Blob) => {
        console.log('Received response from server:', {
          size: blob.size,
          type: blob.type
        });
        
        if (!blob || blob.size === 0) {
          this.handleError(new Error('Received empty image data'));
          return;
        }

        try {
          // Verify blob content
          console.log('Creating blob from data:', {
            blobSize: blob.size,
            blobType: blob.type,
            isBlob: blob instanceof Blob
          });

          // Read the blob content to verify it's valid image data
          const reader = new FileReader();
          reader.onload = () => {
            // Log the first few bytes to verify PNG signature
            const array = new Uint8Array(reader.result as ArrayBuffer);
            console.log('Image data verification:', {
              first8Bytes: Array.from(array.slice(0, 8)).map(b => b.toString(16).padStart(2, '0')).join(' '),
              totalBytes: array.length,
              contentType: blob.type
            });
          };
          reader.readAsArrayBuffer(blob);

          // Create blob URL
          const objectUrl = URL.createObjectURL(blob);
          console.log('Created blob URL:', objectUrl);
          
          this.zone.run(() => {
            this.debugInfo = {
              size: blob.size,
              type: blob.type
            };
            
            // Set the image URL and mark as not loading
            this.imageBlobUrl = objectUrl;
            this.isLoading = false;
            this.isGenerating = false;
            
            console.log('Updated UI with image URL:', this.imageBlobUrl);
          });
        } catch (error: unknown) {
          console.error('Error creating blob URL:', error);
          this.handleError(error instanceof Error ? error : new Error('Error processing image'));
        }
      },
      error: (error: HttpErrorResponse) => {
        console.error('Error from art service:', error);
        this.handleError(error);
      }
    });
  }

  public handleImageError(event: Event): void {
    console.error('Image load error:', event);
    this.zone.run(() => {
      this.imageError = 'Failed to load the generated image';
      this.isLoading = false;
      this.isGenerating = false;
    });
  }

  public handleImageLoad(event: Event): void {
    const img = event.target as HTMLImageElement;
    // Only log once when image is initially loaded
    if (this.isLoading) {
      console.log('Image displayed in UI:', {
        width: img.width,
        height: img.height,
        naturalWidth: img.naturalWidth,
        naturalHeight: img.naturalHeight
      });
      this.zone.run(() => {
        this.isLoading = false;
        this.isGenerating = false;
      });
    }
  }

  private handleError(error: Error | HttpErrorResponse): void {
    this.zone.run(() => {
      console.error('Error:', error);
      
      // Clean up any existing image URL
      if (this.imageBlobUrl) {
        URL.revokeObjectURL(this.imageBlobUrl);
        this.imageBlobUrl = null;
      }
      
      this.imageError = error instanceof HttpErrorResponse
        ? error.error?.message || error.message || 'Failed to generate image'
        : error.message || 'Error processing image';
      this.isLoading = false;
      this.isGenerating = false;
      this.debugInfo = null;
    });
  }

  public getSafeUrl(url: string | null): SafeUrl | null {
    if (!url) return null;
    return this.sanitizer.bypassSecurityTrustUrl(url);
  }
}