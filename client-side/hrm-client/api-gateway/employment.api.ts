import apiClient from "./axios";

import type {
  EmploymentContractRequest,
  EmploymentContractResponse,
  EmploymentHistoryResponse,
  EmploymentSearchCriteria,
  EmploymentPage,
  ContractStatus,
} from "./employment.types";

// Get all employment contracts
export async function getEmploymentContracts(
  page = 0,
  size = 20,
  criteria: EmploymentSearchCriteria = {}
): Promise<EmploymentPage> {
  const response = await apiClient.get<EmploymentPage>(
    "/employment/contracts",
    {
      params: { ...criteria, page, size },
    }
  );

  return response.data;
}

// Get one employment contract
export async function getEmploymentContractById(
  contractId: string
): Promise<EmploymentContractResponse> {
  const response = await apiClient.get<EmploymentContractResponse>(
    `/employment/contracts/${contractId}`
  );

  return response.data;
}

// Create employment contract
export async function createEmploymentContract(
  data: EmploymentContractRequest
): Promise<EmploymentContractResponse> {
  const response = await apiClient.post<EmploymentContractResponse>(
    "/employment/contracts",
    data
  );

  return response.data;
}

// Update draft employment contract
export async function updateEmploymentContract(
  contractId: string,
  data: EmploymentContractRequest
): Promise<EmploymentContractResponse> {
  const response = await apiClient.put<EmploymentContractResponse>(
    `/employment/contracts/${contractId}`,
    data
  );

  return response.data;
}

// Change contract status
export async function updateEmploymentContractStatus(
  contractId: string,
  status: ContractStatus
): Promise<EmploymentContractResponse> {
  const response = await apiClient.patch<EmploymentContractResponse>(
    `/employment/contracts/${contractId}/status`,
    null,
    { params: { status } }
  );

  return response.data;
}

// Delete draft contract
export async function deleteEmploymentContract(
  contractId: string
): Promise<void> {
  await apiClient.delete(`/employment/contracts/${contractId}`);
}

// Get contracts belonging to one employee
export async function getEmployeeContracts(
  employeeId: string
): Promise<EmploymentContractResponse[]> {
  const response = await apiClient.get<EmploymentContractResponse[]>(
    `/employment/employees/${employeeId}/contracts`
  );

  return response.data;
}

// Get employee employment history
export async function getEmployeeEmploymentHistory(
  employeeId: string
): Promise<EmploymentHistoryResponse[]> {
  const response = await apiClient.get<EmploymentHistoryResponse[]>(
    `/employment/employees/${employeeId}/history`
  );

  return response.data;
}

// Get contract employment history
export async function getContractEmploymentHistory(
  contractId: string
): Promise<EmploymentHistoryResponse[]> {
  const response = await apiClient.get<EmploymentHistoryResponse[]>(
    `/employment/contracts/${contractId}/history`
  );

  return response.data;
}