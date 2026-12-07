/** C-ROW — list row for S-TILES, S-ALLOWED, S-SILENCE. */
export interface ListRowAction { label: string; onClick?: () => void; disabled?: boolean; danger?: boolean }
export interface ListRowProps {
  title: React.ReactNode;
  /** Where it came from, since when… */
  detail?: React.ReactNode;
  /** One or more Chip. */
  status?: React.ReactNode;
  /** AppMark on the left. */
  mark?: React.ReactNode;
  /** A bare switch or a small control on the right. */
  trailing?: React.ReactNode;
  /** Text buttons under the row (Subir, Bajar, Ocultar, Quitar…). Each is ≥56 high. */
  actions?: ListRowAction[];
  divider?: boolean;
}
export declare function ListRow(props: ListRowProps): JSX.Element;
