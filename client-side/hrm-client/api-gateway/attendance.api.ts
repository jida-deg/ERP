import apiClient from "./axios";

import type {
  AttendanceCheckInRequest,
  AttendanceCheckOutRequest,
  AttendanceResponse,
  AttendancePage,
  AttendanceSearchCriteria,
} from "./attendance.types";

// Employee check-in
export async function checkIn(
  data: AttendanceCheckInRequest
): Promise<AttendanceResponse> {
  const response = await apiClient.post<AttendanceResponse>(
    "/attendance/check-in",
    data
  );

  return response.data;
}

// Employee check-out
export async function checkOut(
  data: AttendanceCheckOutRequest
): Promise<AttendanceResponse> {
  const response = await apiClient.post<AttendanceResponse>(
    "/attendance/check-out",
    data
  );

  return response.data;
}

// Get attendance by ID
export async function getAttendanceById(
  id: string
): Promise<AttendanceResponse> {
  const response = await apiClient.get<AttendanceResponse>(
    `/attendance/${id}`
  );

  return response.data;
}

// Get all attendance records with filtering and pagination
export async function getAttendance(
  page = 0,
  size = 10,
  criteria: AttendanceSearchCriteria = {}
): Promise<AttendancePage> {
  const response = await apiClient.get<AttendancePage>(
    "/attendance",
    {
      params: {
        ...criteria,
        page,
        size,
      },
    }
  );

  return response.data;
}

// Get attendance history for a specific employee
export async function getEmployeeAttendance(
  employeeId: string,
  page = 0,
  size = 10
): Promise<AttendancePage> {
  const response = await apiClient.get<AttendancePage>(
    `/attendance/employee/${employeeId}`,
    {
      params: { page, size },
    }
  );

  return response.data;
}