import apiClient from "./axios";

import type {
  LeaveRequestCreateRequest,
  LeaveApprovalRequest,
  LeaveRequestResponse,
  LeaveSearchCriteria,
  LeaveBalanceResponse,
  LeaveTypeRequest,
  LeaveTypeResponse,
} from "./leave.types";

// Create leave request
export async function createLeaveRequest(
  data: LeaveRequestCreateRequest
): Promise<LeaveRequestResponse> {
  const response = await apiClient.post<LeaveRequestResponse>(
    "/leaves/requests",
    data
  );

  return response.data;
}

// Get all leave requests with filters and pagination
export async function getLeaveRequests(
  page = 0,
  size = 10,
  criteria: LeaveSearchCriteria = {}
) {
  const response = await apiClient.get("/leaves/requests", {
    params: { ...criteria, page, size },
  });

  return response.data;
}

// Get one leave request
export async function getLeaveRequestById(
  id: string
): Promise<LeaveRequestResponse> {
  const response = await apiClient.get<LeaveRequestResponse>(
    `/leaves/requests/${id}`
  );

  return response.data;
}

// Get requests belonging to one employee
export async function getEmployeeLeaveRequests(
  employeeId: string
): Promise<LeaveRequestResponse[]> {
  const response = await apiClient.get<LeaveRequestResponse[]>(
    `/leaves/employees/${employeeId}/requests`
  );

  return response.data;
}

// Approve or reject a leave request
export async function decideLeaveRequest(
  requestId: string,
  data: LeaveApprovalRequest
): Promise<LeaveRequestResponse> {
  const response = await apiClient.patch<LeaveRequestResponse>(
    `/leaves/requests/${requestId}/decision`,
    data
  );

  return response.data;
}

// Cancel a pending leave request
export async function cancelLeaveRequest(
  requestId: string
): Promise<void> {
  await apiClient.patch(`/leaves/requests/${requestId}/cancel`);
}

// Get employee leave balances
export async function getEmployeeLeaveBalances(
  employeeId: string,
  year?: number
): Promise<LeaveBalanceResponse[]> {
  const response = await apiClient.get<LeaveBalanceResponse[]>(
    `/leaves/employees/${employeeId}/balances`,
    {
      params: year ? { year } : {},
    }
  );

  return response.data;
}

// Create leave type
export async function createLeaveType(
  data: LeaveTypeRequest
): Promise<LeaveTypeResponse> {
  const response = await apiClient.post<LeaveTypeResponse>(
    "/leaves/types",
    data
  );

  return response.data;
}

// Get all leave types
export async function getLeaveTypes(): Promise<LeaveTypeResponse[]> {
  const response = await apiClient.get<LeaveTypeResponse[]>(
    "/leaves/types"
  );

  return response.data;
}