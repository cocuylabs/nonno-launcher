/** C-BACKDROP — home background. Photo never leaves the phone. Parent must be position:relative. */
export interface BackdropProps {
  /** Local photo URL. */
  src?: string;
  /** Mock-only: striped stand-in for a family photo. */
  placeholder?: boolean;
}
export declare function Backdrop(props: BackdropProps): JSX.Element;
