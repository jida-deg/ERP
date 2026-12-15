export type LeaveStatus =
  | "PENDING"
  | "APPROVED"
  | "REJECTED"
  | "CANCELLED";

export interface LeaveRequestCreateRequest {
  employeeId: string;
  leaveTypeId: string;
  startDate: string;
  endDate: string;
  reason: string;
}

export interface LeaveApprovalRequest {
  approved: boolean;
  rejectionReason?: string;
}

export interface LeaveRequestResponse {
  id: string;

  employeeId: string;
  employeeCode: string;
  employeeName: string;

  leaveTypeId: string;
  leaveTypeName: string;

  startDate: string;
  endDate: string;

  totalDays: number;
  reason: string;

  status: LeaveStatus;

  approvedBy: string | null;
  approvedAt: string | null;

  rejectionReason: string | null;

  createdAt: string;
  updatedAt: string;
}

export interface LeaveSearchCriteria {
  employeeId?: string;
  leaveTypeId?: string;
  status?: LeaveStatus;
  startDate?: string;
  endDate?: string;
}

export interface LeaveBalanceResponse {
  id: string;

  employeeId: string;
  employeeCode: string;
  employeeName: string;

  leaveTypeId: string;
  leaveTypeName: string;

  year: number;

  entitledDays: number;
  usedDays: number;
  remainingDays: number;
}

export interface LeaveTypeRequest {
  code: string;
  name: string;
  description?: string;
  defaultDays: number;
  paid: boolean;
  active: boolean;
}

export interface LeaveTypeResponse {
  id: string;
  code: string;
  name: string;
  description: string | null;
  defaultDays: number;
  paid: boolean;
  active: boolean;
}