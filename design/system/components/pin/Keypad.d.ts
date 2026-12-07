/** C-KEYPAD — 72 high keys. Never shows digits back. */
export interface KeypadProps {
  onDigit?: (digit: string) => void;
  onDelete?: () => void;
  /** While waiting after several wrong tries. */
  disabled?: boolean;
}
export declare function Keypad(props: KeypadProps): JSX.Element;
