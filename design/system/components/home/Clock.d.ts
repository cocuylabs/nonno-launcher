/** C-CLOCK — fixed at the top of both homes; never scrolls away. */
export interface ClockProps {
  time?: string;
  /** Own line so 200 % text never strands the day number. */
  weekday?: string;
  date?: string;
  /** Wraps the clock in a cream pill over C-BACKDROP. */
  onPhoto?: boolean;
  /** large = 72 (brief); medium = 56 (code today). */
  size?: 'large' | 'medium';
  /** Proposal: one status line under the date (e.g. delivery window). */
  status?: React.ReactNode;
}
export declare function Clock(props: ClockProps): JSX.Element;
