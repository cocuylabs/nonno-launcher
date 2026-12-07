/** C-HELP — secondary sentence, 20. */
export interface HelpProps {
  children: React.ReactNode;
  /** danger/ok are for error and result text; the words must say it too. */
  tone?: 'secondary' | 'danger' | 'ok' | 'default';
  align?: 'start' | 'center';
}
export declare function Help(props: HelpProps): JSX.Element;
