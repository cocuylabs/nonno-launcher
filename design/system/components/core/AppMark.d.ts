import type { GlyphName } from './Glyph';
/** Logo plate. Real app icon (src) when the phone has it; Nonno glyph for Nonno's actions; first letter is the code's fallback. */
export interface AppMarkProps {
  glyph?: GlyphName;
  /** Fallback when there is no icon (the app does this too). */
  letter?: string;
  /** Real app icon bitmap. */
  src?: string;
  /** 48 on a basic tile, 48–64 on a classic icon. */
  size?: number;
  /** Classic marks are circles. */
  round?: boolean;
  /** Colored mark (classic drawn marks). Omit for the cream plate. */
  tone?: 'primary' | 'action' | 'danger' | 'warning' | 'quiet';
  /** 2 dp container ring so a cream plate still reads on a cream or container ground. */
  outlined?: boolean;
}
export declare function AppMark(props: AppMarkProps): JSX.Element;
