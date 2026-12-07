/** C-CHOICE — radio cards, two per row. */
export interface ChoiceOption {
  value: string;
  label: React.ReactNode;
  /** One help line, e.g. "Hasta las 15:40". */
  hint?: React.ReactNode;
  /** Small drawing above the label (mode previews). */
  drawing?: React.ReactNode;
}
export interface ChoiceProps {
  options: ChoiceOption[];
  value?: string;
  onChange?: (value: string) => void;
  columns?: 1 | 2;
  name?: string;
}
export declare function Choice(props: ChoiceProps): JSX.Element;
