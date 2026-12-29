/** C-DOTS — page indicator for the classic home. Only when there is more than one page. */
export interface PageDotsProps {
  count?: number;
  active?: number;
  onSelect?: (index: number) => void;
  /** A page with its own mark in place of its dot: { 0: { glyph: 'today', label: 'Hoy' } }. */
  marks?: Record<number, { glyph: import('../core/Glyph').GlyphName; label: string }>;
}
export declare function PageDots(props: PageDotsProps): JSX.Element | null;
