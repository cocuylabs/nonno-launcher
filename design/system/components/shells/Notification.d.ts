/** SH-NOTIF — mock of an Android notification posted by Nonno. Level is always a word (Esperada/Aviso/Alerta/Riesgo), never only a color. */
export interface NotificationAction { label: string; onClick?: () => void }
export interface NotificationProps {
  title: React.ReactNode;
  text?: React.ReactNode;
  /** Call warning level. */
  level?: 'verde' | 'amarillo' | 'naranja' | 'rojo';
  /** Max two. First is tonal, second outlined: they differ by shape, not color. */
  actions?: NotificationAction[];
  time?: string;
  onClick?: () => void;
}
export declare function Notification(props: NotificationProps): JSX.Element;
