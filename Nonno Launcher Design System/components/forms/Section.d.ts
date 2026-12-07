/** C-SECTION — collapsible group in S-OPTIONS. One open at a time (the parent decides). */
export interface SectionProps {
  title: React.ReactNode;
  /** Closed summary, one line: "Básico · texto grande". */
  summary?: React.ReactNode;
  /** Shows «! Mira esto» in danger + a danger outline. Words, not only color. */
  needsLook?: boolean;
  open?: boolean;
  onToggle?: () => void;
  children?: React.ReactNode;
}
export declare function Section(props: SectionProps): JSX.Element;
