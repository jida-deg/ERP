export type PayrollStatus =
  | "DRAFT"
  | "PROCESSED"
  | "SUBMITTED"
  | "APPROVED"
  | "CANCELED"
  | "REJECTED";

export type PayrollPeriodStatus =
  | "DRAFT"
  | "PROCESSING"
  | "PROCESSED"
  | "APPROVED"
  | "CLOSED";

export type SalaryAssignmentStatus =
  | "ACTIVE"
  | "INACTIVE"
  | "EXPIRED";

export type ComponentType =
  | "EARNING"
  | "DEDUCTION";

export type CalculationType =
  | "FIXED"
  | "PERCENTAGE";


export interface PayrollItemRequest {
  payrollRecordId: string;
  salaryComponentId?: string | null;
  componentName: string;
  componentType: ComponentType;
  calculationType: CalculationType;
  baseAmount?: number | null;
  rate?: number | null;
  amount: number;
  taxable: boolean;
}

export interface PayrollItemResponse {
  id: string;
  payrollRecordId: string;
  salaryComponentId: string | null;
  componentName: string;
  componentType: ComponentType;
  calculationType: CalculationType;
  baseAmount: number | null;
  rate: number | null;
  amount: number;
  taxable: boolean;
}

export interface PayrollPeriodResponse {
  id: string;
  periodName: string;
  startDate: string;
  endDate: string;
  status: PayrollPeriodStatus;
  processedAt: string | null;
  approvedAt: string | null;
  approvedBy: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface PayrollPeriodRequest {
  periodName: string;
  startDate: string;
  endDate: string;
}

export interface PayrollRecordResponse {
  id: string;
  payrollPeriodId: string;
  periodName: string;
  employeeId: string;
  employeeCode: string;
  employeeName: string;
  basicSalary: number;
  totalEarnings: number;
  totalDeductions: number;
  netSalary: number;
  currency: string;
  status: PayrollStatus;
  processedAt: string | null;
  createdAt: string;
}

export interface SalaryAssignmentRequest {
  employeeId: string;
  salaryStructureId: string;
  effectiveFrom: string;
  effectiveTo?: string | null;
}

export interface SalaryAssignmentResponse {
  id: string;
  employeeId: string;
  employeeCode: string;
  employeeName: string;
  salaryStructureId: string;
  salaryStructureName: string;
  currency: string;
  effectiveFrom: string;
  effectiveTo: string | null;
  status: SalaryAssignmentStatus;
  assignedBy: string;
  createdAt: string;
  updatedAt: string;
}

export interface SalaryComponentRequest {
  salaryStructureId: string;
  componentName: string;
  componentType: ComponentType;
  calculationType: CalculationType;
  amount?: number | null;
  percentage?: number | null;
  taxable?: boolean | null;
  active?: boolean | null;
}

export interface SalaryComponentResponse {
  id: string;
  salaryStructureId: string;
  salaryStructureName: string;
  componentName: string;
  componentType: ComponentType;
  calculationType: CalculationType;
  amount: number | null;
  percentage: number | null;
  taxable: boolean | null;
  active: boolean | null;
}

export interface SalaryStructureRequest {
  name: string;
  description?: string;
  currency: string;
  active?: boolean;
}

export interface SalaryStructureResponse {
  id: string;
  name: string;
  description: string | null;
  currency: string;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

