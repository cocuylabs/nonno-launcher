/** C-DOCK — classic fixed zone. Proposal: a visible tray at rest (container tone, radius 24) so it never reads as the last row of the page; dashed primary border only while dragging; no title. */
export interface DockProps {
  children?: React.ReactNode;
  /** 4 or 2 as chosen; the app drops to 3 or fewer when a name would not fit whole. */
  columns?: 2 | 3 | 4;
  dragging?: boolean;
  onPhoto?: boolean;
  /** Plan 025, «Aspecto limpio»: no tray. */
  clean?: boolean;
}
export declare function Dock(props: DockProps): JSX.Element;
