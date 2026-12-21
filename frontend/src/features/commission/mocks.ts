import type {
  CommissionConfigOverviewResponse,
  CommissionRecordResponse,
  CommissionResult,
} from './types';

export function mockCommissionPreview(amount: number): CommissionResult {
  return {
    amountTry: Math.round(amount * 0.03 * 100) / 100,
    strategyType: 'PERCENTAGE',
    parametersJson: '{"rate":0.03}',
    payer: 'SELLER',
  };
}

export const MOCK_COMMISSION_OVERVIEW: CommissionConfigOverviewResponse = {
  active: {
    id: 1,
    strategyType: 'PERCENTAGE',
    parameters: { rate: 0.03 },
    parametersJson: '{"rate":0.03}',
    payer: 'SELLER',
    active: true,
    validFrom: new Date().toISOString(),
    createdBy: 1,
  },
  history: [
    {
      id: 1,
      strategyType: 'PERCENTAGE',
      parameters: { rate: 0.03 },
      parametersJson: '{"rate":0.03}',
      payer: 'SELLER',
      active: true,
      validFrom: new Date().toISOString(),
      createdBy: 1,
    },
  ],
};

export const MOCK_COMMISSION_RECORDS: CommissionRecordResponse[] = [
  {
    id: 3201,
    agreementId: 3001,
    baseAmountTry: 82000,
    commissionAmountTry: 2460,
    strategyType: 'PERCENTAGE',
    parametersJson: '{"rate":0.03}',
    payer: 'SELLER',
    status: 'FINAL',
    calculatedAt: new Date().toISOString(),
  },
];
