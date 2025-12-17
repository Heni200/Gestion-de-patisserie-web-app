import { Component, OnInit } from '@angular/core';
import { Event, NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { NavbarComponent } from '@layouts/components/navbar/navbar.component';
import { SidebarComponent } from '@layouts/components/sidebar/sidebar.component';
import { FooterComponent } from '@layouts/components/footer/footer.component';
import { ToastContainerComponent } from '@app/shared/components/toast-container/toast-container.component';

@Component({
  selector: 'app-layout',
  templateUrl: './main-layout.component.html',
  styleUrls: ['./main-layout.component.css'],
  imports: [SidebarComponent, NavbarComponent, RouterOutlet, FooterComponent, ToastContainerComponent],
})
export class MainLayoutComponent implements OnInit {
  private mainContent: HTMLElement | null = null;

  constructor(private router: Router) {
    this.router.events.subscribe((event: Event) => {
      if (event instanceof NavigationEnd) {
        if (this.mainContent) {
          this.mainContent!.scrollTop = 0;
        }
      }
    });
  }

  ngOnInit(): void {
    this.mainContent = document.getElementById('main-content');
  }
}
