import { Component, OnInit } from '@angular/core';
import { AngularSvgIconModule } from 'angular-svg-icon';
import { NavbarMenuComponent } from '@layouts/components/navbar/navbar-menu/navbar-menu.component';
import { ProfileMenuComponent } from '@layouts/components/navbar/profile-menu/profile-menu.component';
import { NavbarMobileComponent } from '@layouts/components/navbar/navbar-mobile/navbar-mobilecomponent';
import { MenuService } from '@layouts/services/menu.service';

@Component({
  selector: 'app-navbar',
  templateUrl: './navbar.component.html',
  styleUrls: ['./navbar.component.css'],
  imports: [AngularSvgIconModule, NavbarMenuComponent, ProfileMenuComponent, NavbarMobileComponent],
})
export class NavbarComponent implements OnInit {
  constructor(private menuService: MenuService) {}

  ngOnInit(): void {}

  public toggleMobileMenu(): void {
    this.menuService.showMobileMenu = true;
  }
}
