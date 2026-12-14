export type AttendanceStatus =
  | "PRESENT"
  | "LATE"
  | "ABSENT"
  | "HALF_DAY"
  | "ON_LEAVE";

export interface AttendanceCheckInRequest {
  employeeId: string;
  checkInTime: string;
  remarks?: string;
  status?: AttendanceStatus;
}

export interface AttendanceCheckOutRequest {
  employeeId: string;
  checkOutTime: string;
  remarks?: string;
  status?: AttendanceStatus;
}

export interface AttendanceResponse {
  id: string;
  employeeId: string;
  employeeCode: string;
  attendanceDate: string;
  checkIn: string | null;
  checkOut: string | null;
  checkInRemarks: string | null;
  checkOutRemarks: string | null;
  workingHours: number | null;
  overtimeHours: number | null;
  status: AttendanceStatus;
  createdAt: string;
  updatedAt: string;
}

export interface AttendanceSearchCriteria {
  employeeId?: string;
  startDate?: string;
  endDate?: string;
  status?: AttendanceStatus;
}

export interface AttendancePage {
  content: AttendanceResponse[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
}