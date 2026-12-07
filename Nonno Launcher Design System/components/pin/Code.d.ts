/** C-CODE — big code block. Recovery (8 digits → 2 lines of 4), approval (6 → 2 lines of 3), pairing secret. */
export interface CodeProps {
  value: string;
  /** Characters per line. 4 for the recovery code, 3 for the 6-digit approval code. */
  groupSize?: number;
  /** Small line above, e.g. "Código de recuperación". */
  label?: React.ReactNode;
  /** Dashed "paper" frame — reads as something to copy. */
  framed?: boolean;
}
export declare function Code(props: CodeProps): JSX.Element;
