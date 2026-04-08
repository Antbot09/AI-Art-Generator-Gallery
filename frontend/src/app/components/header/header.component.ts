import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  selector: 'app-header',
  template: `
    <header>
      <div class="header-content">
        <h1 routerLink="/">AI Art Gallery</h1>
        <nav>
          <a routerLink="/gallery" routerLinkActive="active">Gallery</a>
          <a routerLink="/generator" routerLinkActive="active">Generate Art</a>
        </nav>
      </div>
    </header>
  `,
  styles: [`
    header {
      background: white;
      box-shadow: 0 2px 4px rgba(0,0,0,0.1);
      margin-bottom: 20px;
    }

    .header-content {
      max-width: 1200px;
      margin: 0 auto;
      padding: 16px 20px;
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    h1 {
      margin: 0;
      font-size: 24px;
      cursor: pointer;
      color: #333;
      
      &:hover {
        color: #4CAF50;
      }
    }

    nav {
      display: flex;
      gap: 20px;

      a {
        text-decoration: none;
        color: #666;
        font-weight: 500;
        padding: 8px 16px;
        border-radius: 20px;
        
        &:hover {
          color: #4CAF50;
        }
        
        &.active {
          background: #4CAF50;
          color: white;
        }
      }
    }
  `],
  standalone: true,
  imports: [RouterLink, RouterLinkActive]
})
export class HeaderComponent { }