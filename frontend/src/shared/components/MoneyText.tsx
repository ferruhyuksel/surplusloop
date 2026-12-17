import { formatMoney } from '../format';

export function MoneyText({ value }: { value: number }) {
  return <span>{formatMoney(value)}</span>;
}
