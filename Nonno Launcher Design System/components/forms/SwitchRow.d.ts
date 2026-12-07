/** C-SWITCH — full-row toggle. Proposal: the state word sits under the switch so the position is not the only signal. */
export interface SwitchRowProps {
  title: React.ReactNode;
  help?: React.ReactNode;
  checked?: boolean;
  onChange?: (checked: boolean) => void;
  disabled?: boolean;
  /** [off, on] words. Default Apagado / Encendido. */
  stateWords?: [string, string];
}
export declare function SwitchRow(props: SwitchRowProps): JSX.Element;
