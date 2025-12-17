import { effect, Injectable, signal } from '@angular/core';
import { Theme } from '@layouts/models/theme.model';
import { DEFAULT_THEME, LOCAL_STORAGE_THEME_KEY } from '@layouts/constants/theme.constants';

/**
 * A service that manages theme settings including mode, color, and text direction.
 * Automatically syncs theme changes to local storage and updates HTML attributes.
 *
 * @author Zied DAMMAK
 */
@Injectable({
  providedIn: 'root',
})
export class ThemeService {
  /**
   * Signal that holds the current theme configuration.
   * The Default theme is `{ mode: 'dark', color: 'base', direction: 'ltr' }`.
   */
  public theme = signal<Theme>({ ...DEFAULT_THEME });

  constructor() {
    this.loadTheme();

    // Reactive effect that runs whenever `theme` changes.
    effect(() => {
      this.setConfig();
    });
  }

  /**
   * Returns `true` if the current theme mode is 'dark'.
   */
  public get isDark(): boolean {
    return this.theme().mode == 'dark';
  }

  /**
   * Loads the theme configuration from local storage if available.
   * Sets the `theme` signal accordingly.
   */
  private loadTheme() {
    const theme = localStorage.getItem(LOCAL_STORAGE_THEME_KEY);
    if (theme) {
      this.theme.set(JSON.parse(theme));
    }
  }

  /**
   * Applies theme-related configuration:
   * - Updates local storage
   * - Sets HTML theme class and attributes
   * - Sets text direction
   */
  private setConfig() {
    this.setLocalStorage();
    this.setThemeClass();
    this.setRTL();
  }

  /**
   * Updates the HTML element with the current theme mode and color.
   * - `className` is set to theme mode (`'dark'` or `'light'`)
   * - `data-theme` attribute is set to theme color (`'base'`, `'blue'`, etc.)
   */
  private setThemeClass() {
    document.querySelector('html')!.className = this.theme().mode;
    document.querySelector('html')!.setAttribute('data-theme', this.theme().color);
  }

  /**
   * Saves the current theme configuration to local storage.
   */
  private setLocalStorage() {
    localStorage.setItem(LOCAL_STORAGE_THEME_KEY, JSON.stringify(this.theme()));
  }

  /**
   * Sets the text direction on the HTML element.
   * Also ensures the updated theme config is saved to local storage.
   */
  private setRTL() {
    document.querySelector('html')!.setAttribute('dir', this.theme().direction);
    this.setLocalStorage();
  }
}
