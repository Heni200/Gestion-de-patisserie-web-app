/**
 * Represents the theme configuration for the application.
 * This includes the color mode (light or dark), the primary color,
 * and the text direction (LTR or RTL).
 *
 * @author Zied DAMMAK
 */
export interface Theme {
  mode: ThemeMode;
  color: ThemeColorName;
  direction: ThemeDirection;
}

/**
 * Defines the available directions for the theme.
 * - 'ltr': Left-to-right.
 * - 'rtl': Right-to-left.
 *
 * @author Zied DAMMAK
 */
export type ThemeDirection = 'ltr' | 'rtl';

/**
 * Defines the available color modes for the theme.
 * - 'light': Light mode.
 * - 'dark': Dark mode.
 *
 * @author Zied DAMMAK
 */
export type ThemeMode = 'light' | 'dark';

/**
 * Represents a theme color with a name from ThemeColorName and its corresponding hex code.
 * Used to define the available color options in the theme configuration.
 *
 * @author Zied DAMMAK
 */
export interface ThemeColors {
  name: ThemeColorName;
  code: string;
}

/**
 * Defines the allowed names for theme colors.
 *
 * These values correspond to the predefined theme color options available
 * for selection in the application's theme configuration.
 *
 * @author Zied DAMMAK
 */
export type ThemeColorName = 'base' | 'yellow' | 'green' | 'blue' | 'orange' | 'red' | 'violet';
