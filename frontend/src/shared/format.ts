const moneyFormatter = new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY', minimumFractionDigits: 2 });
const tonFormatter = new Intl.NumberFormat('tr-TR', { minimumFractionDigits: 3, maximumFractionDigits: 3 });

export const formatMoney = (value: number): string => moneyFormatter.format(value);
export const formatTon = (value: number): string => `${tonFormatter.format(value)} t`;
