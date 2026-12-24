/**
 * C-FEATURE — one catalog feature in Ajustes (plan 018): its control, the note, and «Así se ve».
 * Every switch or choice in Settings is drawn with this piece; the preview uses the feature's real components.
 */
export interface FeatureToggleProps {
  title?: React.ReactNode;
  /** The short line or the explanation, in a C-NOTE-INFO. */
  note?: React.ReactNode;
  /** What TalkBack reads for the sample, in words. */
  example?: string;
  kind?: 'switch' | 'choice';
  checked?: boolean;
  onChange?: (value: any) => void;
  options?: { value: string; label: React.ReactNode; drawing?: React.ReactNode }[];
  value?: string;
  columns?: 1 | 2;
  /** The live sample: gets true/false for a switch, the chosen value for a choice. */
  preview?: (state: any) => React.ReactNode;
}
export declare function FeatureToggle(props: FeatureToggleProps): JSX.Element;
