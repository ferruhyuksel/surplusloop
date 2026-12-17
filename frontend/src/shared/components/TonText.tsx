import { formatTon } from '../format';

export function TonText({ value }: { value: number }) {
  return <span>{formatTon(value)}</span>;
}
