import { animate, state, style, transition, trigger } from '@angular/animations';
import { NgClass } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AngularSvgIconModule } from 'angular-svg-icon';
import { ThemeService } from '@layouts/services/theme.service';
import { ClickOutsideDirective } from '@shared/directives/click-outside.directive';
import { themeColors, themeDirection, themeMode } from '@layouts/constants/theme.constants';
import { Theme, ThemeColorName, ThemeDirection } from '@layouts/models/theme.model';
import { AuthService } from '@core/auth/services/auth.service';

@Component({
  selector: 'app-profile-menu',
  templateUrl: './profile-menu.component.html',
  styleUrls: ['./profile-menu.component.css'],
  imports: [ClickOutsideDirective, NgClass, AngularSvgIconModule],
  animations: [
    trigger('openClose', [
      state(
        'open',
        style({
          opacity: 1,
          transform: 'translateY(0)',
          visibility: 'visible',
        }),
      ),
      state(
        'closed',
        style({
          opacity: 0,
          transform: 'translateY(-20px)',
          visibility: 'hidden',
        }),
      ),
      transition('open => closed', [animate('0.2s')]),
      transition('closed => open', [animate('0.2s')]),
    ]),
  ],
})
export class ProfileMenuComponent implements OnInit {
  public isOpen = false;
  public profileMenu = [
    {
      title: 'Your Profile',
      icon: './assets/icons/heroicons/outline/user-circle.svg',
      link: '/profile',
      action: null
    },
    {
      title: 'Settings',
      icon: './assets/icons/heroicons/outline/cog-6-tooth.svg',
      link: '/settings',
      action: null
    },
    {
      title: 'Log out',
      icon: './assets/icons/heroicons/outline/logout.svg',
      link: null,
      action: 'logout'
    },
  ];
  protected readonly themeDirection = themeDirection;
  protected readonly themeMode = themeMode;
  protected readonly themeColors = themeColors;

  constructor(
    public themeService: ThemeService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {}

  public handleMenuAction(item: any): void {
    if (item.action === 'logout') {
      this.logout();
    } else if (item.link) {
      this.router.navigate([item.link]);
    }
    this.isOpen = false;
  }

  private logout(): void {
    console.log('Logging out...');
    this.authService.clear();
    console.log('Token cleared, navigating to sign-in');
    this.router.navigate(['/auth/sign-in']);
  }

  public toggleMenu(): void {
    this.isOpen = !this.isOpen;
  }

  toggleThemeMode() {
    this.themeService.theme.update((theme) => {
      const mode = !this.themeService.isDark ? 'dark' : 'light';
      return { ...theme, mode: mode };
    });
  }

  toggleThemeColor(color: ThemeColorName) {
    this.themeService.theme.update((theme) => {
      return { ...theme, color: color };
    });
  }

  setDirection(value: ThemeDirection) {
    this.themeService.theme.update((theme: Theme) => {
      return { ...theme, direction: value };
    });
  }
}
