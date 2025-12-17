import { Theme, ThemeColors, ThemeDirection, ThemeMode } from '@layouts/models/theme.model';

/**
 * Default theme configuration.
 *
 * @author Zied DAMMAK
 */
export const DEFAULT_THEME: Theme = {
  mode: 'light',
  color: 'base',
  direction: 'ltr',
};

/**
 * Available theme modes supported by the application.
 * - 'light': Light mode theme.
 * - 'dark': Dark mode theme.
 */
export const themeMode: ThemeMode[] = ['light', 'dark'];

/**
 * Available text directions for layout.
 * - 'ltr': Left-to-right text direction.
 * - 'rtl': Right-to-left text direction (used in RTL languages).
 */
export const themeDirection: ThemeDirection[] = ['ltr', 'rtl'];

/**
 * List of predefined theme color options.
 * Each color has a unique name and corresponding hex code.
 */
export const themeColors: ThemeColors[] = [
  {
    name: 'base',
    code: '#e11d48',
  },
  {
    name: 'yellow',
    code: '#f59e0b',
  },
  {
    name: 'green',
    code: '#22c55e',
  },
  {
    name: 'blue',
    code: '#3b82f6',
  },
  {
    name: 'orange',
    code: '#ea580c',
  },
  {
    name: 'red',
    code: '#cc0022',
  },
  {
    name: 'violet',
    code: '#6d28d9',
  },
];

/**
 * LocalStorage key for saving theme settings.
 */
export const LOCAL_STORAGE_THEME_KEY = 'theme';
