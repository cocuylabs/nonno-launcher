/** C-MASK — PIN progress. Proposal: each digit is a 56 box so "how many left" reads at a glance. */
export interface PinMaskProps {
  length?: number;
  filled?: number;
  /** Danger outline; the error sentence goes in a Help below. */
  error?: boolean;
}
export declare function PinMask(props: PinMaskProps): JSX.Element;
