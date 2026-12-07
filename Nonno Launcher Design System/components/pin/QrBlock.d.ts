/** C-QR — 240 QR + the same secret in big letters. The QR image is produced by the app (QrCode.kt); mocks pass qrSrc or show a labeled placeholder. */
export interface QrBlockProps {
  secret: string;
  /** Rendered QR bitmap if available. */
  qrSrc?: string;
}
export declare function QrBlock(props: QrBlockProps): JSX.Element;
