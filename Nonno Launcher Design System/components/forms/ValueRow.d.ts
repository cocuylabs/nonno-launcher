/** C-VALUE — opens a setting. Title, current value, chevron. */
export interface ValueRowProps {
  title: React.ReactNode;
  value?: React.ReactNode;
  onClick?: () => void;
  /** Optional Chip before the chevron. */
  status?: React.ReactNode;
}
export declare function ValueRow(props: ValueRowProps): JSX.Element;
