export type GlyphName = 'family' | 'help' | 'sos' | 'storage' | 'delivery' | 'shield' | 'phone' | 'messages' | 'camera' | 'photos' | 'store' | 'browser' | 'files' | 'settings' | 'calculator' | 'radio' | 'game' | 'music' | 'video' | 'today' | 'news' | 'medicine' | 'chevron-right' | 'chevron-left' | 'chevron-down' | 'chevron-up';
/** Nonno's own drawn marks (from res/drawable) plus Material Icons stand-ins for system apps in mocks (the phone shows the real icon). */
export interface GlyphProps {
  name: GlyphName;
  /** px; 24 default, 32 inside a logo plate, 36 inside a 64 classic mark */
  size?: number;
  color?: string;
  /** Only when the glyph is the sole label (rare). Otherwise hidden from TalkBack. */
  label?: string;
  style?: React.CSSProperties;
}
export declare function Glyph(props: GlyphProps): JSX.Element | null;
