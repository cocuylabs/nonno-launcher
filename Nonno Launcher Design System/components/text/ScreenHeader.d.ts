/** C-HEADER — screen title, 32 bold. */
export interface ScreenHeaderProps {
  children: React.ReactNode;
  /** 'center' only on S-PIN. */
  align?: 'start' | 'center';
  /** Small line above the title, 20 secondary (e.g. "Vas a abrir"). Proposal. */
  eyebrow?: React.ReactNode;
}
export declare function ScreenHeader(props: ScreenHeaderProps): JSX.Element;
