export type ContractStatus =
  | "DRAFT"
  | "ACTIVE"
  | "EXPIRED"
  | "TERMINATED"
  | "RENEWED";

export type ContractType =
  | "PERMANENT"
  | "FIXED_TERM"
  | "TEMPORARY"
  | "INTERNSHIP";

export type EmploymentType =
  | "FULL_TIME"
  | "PART_TIME"
  | "CONTRACT"
  | "INTERN";

export interface EmploymentContractRequest {
  employeeId: string;
  contractNumber: string;
  contractType: ContractType;
  employmentType: EmploymentType;
  startDate: string;
  endDate?: string | null;
  probationStartDate?: string | null;
  probationEndDate?: string | null;
  basicSalary?: number | null;
  currency: string;
  jobDescription?: string;
  termsAndConditions?: string;
}

export interface EmploymentContractResponse {
  id: string;
  employeeId: string;
  employeeCode: string;
  employeeName: string;
  contractNumber: string;
  contractType: ContractType;
  employmentType: EmploymentType;
  startDate: string;
  endDate: string | null;
  probationStartDate: string | null;
  probationEndDate: string | null;
  basicSalary: number | null;
  currency: string;
  status: ContractStatus;
  jobDescription: string | null;
  termsAndConditions: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface EmploymentHistoryResponse {
  id: string;
  employeeId: string;
  employeeCode: string;
  employeeName: string;
  contractId: string | null;
  changeType: EmploymentChangeType;
  previousValue: string | null;
  newValue: string | null;
  effectiveDate: string;
  reason: string | null;
  changedBy: string;
  createdAt: string;
}

export interface EmploymentSearchCriteria {
  employeeId?: string;
  status?: ContractStatus;
  contractType?: ContractType;
  employmentType?: EmploymentType;
  startDate?: string;
  endDate?: string;
}

export interface EmploymentPage {
  content: EmploymentContractResponse[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
}

export type EmploymentChangeType = string;
