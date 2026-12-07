/** C-FIELD — single-line input. Error is text, not just color. */
export interface FieldProps {
  label?: React.ReactNode;
  value?: string;
  onChange?: (value: string) => void;
  placeholder?: string;
  /** Big centered digits (PIN-or-code, pairing code, phone number confirm). */
  code?: boolean;
  error?: React.ReactNode;
  help?: React.ReactNode;
  inputMode?: 'text' | 'numeric' | 'tel' | 'search';
  type?: string;
  id?: string;
}
export declare function Field(props: FieldProps): JSX.Element;
