export type CommissionStrategyType = 'PERCENTAGE' | 'TIERED' | 'FIXED_PLUS_PERCENTAGE';
export type CommissionPayer = 'SELLER' | 'BUYER' | 'SPLIT';
export type CommissionRecordStatus = 'ESTIMATED' | 'FINAL' | 'VOIDED';

export interface CommissionTier {
  upTo: number | null;
  rate: number;
}

export interface CommissionResult {
  amountTry: number;
  strategyType: CommissionStrategyType;
  parametersJson: string;
  payer: CommissionPayer;
}

export interface CommissionConfigResponse {
  id: number;
  strategyType: CommissionStrategyType;
  parameters: Record<string, unknown>;
  parametersJson: string;
  payer: CommissionPayer;
  active: boolean;
  validFrom: string;
  createdBy: number | null;
}

export interface CommissionConfigOverviewResponse {
  active: CommissionConfigResponse;
  history: CommissionConfigResponse[];
}

export interface CreateCommissionConfigRequest {
  strategyType: CommissionStrategyType;
  parameters: Record<string, unknown>;
  payer: CommissionPayer;
}

export interface CommissionRecordResponse {
  id: number;
  agreementId: number;
  baseAmountTry: number;
  commissionAmountTry: number;
  strategyType: CommissionStrategyType;
  parametersJson: string;
  payer: CommissionPayer;
  status: CommissionRecordStatus;
  calculatedAt: string;
}
