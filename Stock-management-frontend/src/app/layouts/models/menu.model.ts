/**
 * Represents a main menu item group, which contains one or more submenu items.
 *
 * @author Zied DAMMAK
 */
export interface MenuItem {
  group: string;
  separator?: boolean;
  selected?: boolean;
  active?: boolean;
  items: Array<SubMenuItem>;
}

/**
 * Represents an individual submenu item, which can also have nested children.
 *
 * @author Zied DAMMAK
 */
export interface SubMenuItem {
  icon?: string;
  label?: string;
  route?: string | null;
  expanded?: boolean;
  active?: boolean;
  children?: Array<SubMenuItem>;
}
