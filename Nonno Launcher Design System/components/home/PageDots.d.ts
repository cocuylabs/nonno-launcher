/** C-DOTS — page indicator for the classic home. Only when there is more than one page. */
export interface PageDotsProps {
  count?: number;
  active?: number;
  onSelect?: (index: number) => void;
}
export declare function PageDots(props: PageDotsProps): JSX.Element | null;
