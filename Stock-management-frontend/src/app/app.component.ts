import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { ResponsiveHelperComponent } from '@shared/components/responsive-helper/responsive-helper.component';
import { Toast } from 'primeng/toast';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css'],
  imports: [RouterOutlet, ResponsiveHelperComponent, Toast],
})
export class AppComponent {
  title = 'HM Stock';

  constructor() {}
}
