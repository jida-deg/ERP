import apiClient from "./axios";

import type {
  PayrollItemRequest,
  PayrollItemResponse,
  PayrollPeriodRequest,
  PayrollPeriodResponse,
  PayrollRecordResponse,
  PayrollStatus,
  PayrollPeriodStatus,
  SalaryAssignmentRequest,
  SalaryAssignmentResponse,
  SalaryComponentRequest,
  SalaryComponentResponse,
  SalaryStructureRequest,
  SalaryStructureResponse,
} from "./payroll.types";

// Generic Spring Boot Page response
export interface PayrollPage<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

// ========================================
// SALARY STRUCTURES
// ========================================

export const createSalaryStructure = async (
  data: SalaryStructureRequest
): Promise<SalaryStructureResponse> => {
  const response = await apiClient.post("/payroll/structures", data);
  return response.data;
};

export const updateSalaryStructure = async (
  id: string,
  data: SalaryStructureRequest
): Promise<SalaryStructureResponse> => {
  const response = await apiClient.put(`/payroll/structures/${id}`, data);
  return response.data;
};

export const getSalaryStructureById = async (
  id: string
): Promise<SalaryStructureResponse> => {
  const response = await apiClient.get(`/payroll/structures/${id}`);
  return response.data;
};

export const getSalaryStructures = async (): Promise<
  SalaryStructureResponse[]
> => {
  const response = await apiClient.get("/payroll/structures");
  return response.data;
};

// ========================================
// SALARY COMPONENTS
// ========================================

export const createSalaryComponent = async (
  data: SalaryComponentRequest
): Promise<SalaryComponentResponse> => {
  const response = await apiClient.post("/payroll/components", data);
  return response.data;
};

export const updateSalaryComponent = async (
  id: string,
  data: SalaryComponentRequest
): Promise<SalaryComponentResponse> => {
  const response = await apiClient.put(`/payroll/components/${id}`, data);
  return response.data;
};

export const getSalaryComponents = async (
  structureId: string
): Promise<SalaryComponentResponse[]> => {
  const response = await apiClient.get(
    `/payroll/structures/${structureId}/components`
  );
  return response.data;
};

// ========================================
// PAYROLL PERIODS
// ========================================

export const createPayrollPeriod = async (
  data: PayrollPeriodRequest
): Promise<PayrollPeriodResponse> => {
  const response = await apiClient.post("/payroll/periods", data);
  return response.data;
};

export const getPayrollPeriodById = async (
  id: string
): Promise<PayrollPeriodResponse> => {
  const response = await apiClient.get(`/payroll/periods/${id}`);
  return response.data;
};

export const getPayrollPeriods = async (): Promise<
  PayrollPeriodResponse[]
> => {
  const response = await apiClient.get("/payroll/periods");
  return response.data;
};

// ========================================
// PAYROLL RECORDS
// ========================================

export const getPayrollRecordById = async (
  recordId: string
): Promise<PayrollRecordResponse> => {
  const response = await apiClient.get(`/payroll/records/${recordId}`);
  return response.data;
};

export const getPayrollRecords = async (
  page = 0,
  size = 20,
  filters?: {
    employeeId?: string;
    payrollPeriodId?: string;
    status?: PayrollStatus;
    currency?: string;
  }
): Promise<PayrollPage<PayrollRecordResponse>> => {
  const response = await apiClient.get("/payroll/records", {
    params: { page, size, ...filters },
  });

  return response.data;
};

export const getEmployeePayrollRecords = async (
  employeeId: string,
  page = 0,
  size = 20
): Promise<PayrollPage<PayrollRecordResponse>> => {
  const response = await apiClient.get(
    `/payroll/records/employee/${employeeId}`,
    { params: { page, size } }
  );

  return response.data;
};

export const getPayrollPeriodRecords = async (
  payrollPeriodId: string,
  page = 0,
  size = 20
): Promise<PayrollPage<PayrollRecordResponse>> => {
  const response = await apiClient.get(
    `/payroll/records/period/${payrollPeriodId}`,
    { params: { page, size } }
  );

  return response.data;
};

// ========================================
// PAYROLL CALCULATIONS
// ========================================

export const calculatePayroll = async (
  payrollPeriodId: string
): Promise<void> => {
  await apiClient.post(
    `/payroll/calculations/periods/${payrollPeriodId}`
  );
};

export const calculateEmployeePayroll = async (
  payrollPeriodId: string,
  employeeId: string
): Promise<void> => {
  await apiClient.post(
    `/payroll/calculations/periods/${payrollPeriodId}/employees/${employeeId}`
  );
};

export const recalculatePayroll = async (
  payrollRecordId: string
): Promise<void> => {
  await apiClient.post(
    `/payroll/calculations/records/${payrollRecordId}/recalculate`
  );
};

// ========================================
// PAYROLL APPROVAL
// ========================================

export const approvePayroll = async (
  payrollPeriodId: string
): Promise<void> => {
  await apiClient.post(
    `/payroll/approval/periods/${payrollPeriodId}`
  );
};

// ========================================
// PAYROLL ITEMS
// ========================================

export const createPayrollItem = async (
  data: PayrollItemRequest
): Promise<PayrollItemResponse> => {
  const response = await apiClient.post("/payroll/items", data);
  return response.data;
};

export const getPayrollItemById = async (
  itemId: string
): Promise<PayrollItemResponse> => {
  const response = await apiClient.get(`/payroll/items/${itemId}`);
  return response.data;
};

export const getPayrollItemsByRecord = async (
  payrollRecordId: string
): Promise<PayrollItemResponse[]> => {
  const response = await apiClient.get(
    `/payroll/items/record/${payrollRecordId}`
  );
  return response.data;
};

export const deletePayrollItem = async (
  itemId: string
): Promise<void> => {
  await apiClient.delete(`/payroll/items/${itemId}`);
};

// ========================================
// SALARY ASSIGNMENTS
// ========================================

export const createSalaryAssignment = async (
  data: SalaryAssignmentRequest
): Promise<SalaryAssignmentResponse> => {
  const response = await apiClient.post("/payroll/assignments", data);
  return response.data;
};

export const getSalaryAssignmentById = async (
  assignmentId: string
): Promise<SalaryAssignmentResponse> => {
  const response = await apiClient.get(
    `/payroll/assignments/${assignmentId}`
  );
  return response.data;
};

export const getEmployeeSalaryAssignments = async (
  employeeId: string
): Promise<SalaryAssignmentResponse[]> => {
  const response = await apiClient.get(
    `/payroll/assignments/employee/${employeeId}`
  );
  return response.data;
};

export const getEffectiveSalaryAssignment = async (
  employeeId: string,
  date: string
): Promise<SalaryAssignmentResponse> => {
  const response = await apiClient.get(
    `/payroll/assignments/employee/${employeeId}/effective`,
    { params: { date } }
  );

  return response.data;
};

export const deactivateSalaryAssignment = async (
  assignmentId: string
): Promise<SalaryAssignmentResponse> => {
  const response = await apiClient.patch(
    `/payroll/assignments/${assignmentId}/deactivate`
  );

  return response.data;
};