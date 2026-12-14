import apiClient from "./axios";

import type {
  DepartmentRequest,
  DepartmentResponse,
  DepartmentPage,
} from "./department.types";

// Get all departments (paginated)
export async function getDepartments(
  page = 0,
  size = 10
): Promise<DepartmentPage> {
  const response = await apiClient.get<DepartmentPage>(
    "/departments",
    {
      params: { page, size },
    }
  );

  return response.data;
}

// Get department by ID
export async function getDepartmentById(
  id: string
): Promise<DepartmentResponse> {
  const response = await apiClient.get<DepartmentResponse>(
    `/departments/${id}`
  );

  return response.data;
}

// Create department
export async function createDepartment(
  data: DepartmentRequest
): Promise<DepartmentResponse> {
  const response = await apiClient.post<DepartmentResponse>(
    "/departments",
    data
  );

  return response.data;
}

// Update department
export async function updateDepartment(
  id: string,
  data: DepartmentRequest
): Promise<DepartmentResponse> {
  const response = await apiClient.put<DepartmentResponse>(
    `/departments/${id}`,
    data
  );

  return response.data;
}

// Activate or deactivate department
export async function updateDepartmentStatus(
  id: string,
  active: boolean
): Promise<DepartmentResponse> {
  const response = await apiClient.patch<DepartmentResponse>(
    `/departments/${id}/status`,
    null,
    {
      params: { active },
    }
  );

  return response.data;
}

// Delete department
export async function deleteDepartment(
  id: string
): Promise<void> {
  await apiClient.delete(`/departments/${id}`);
}

// Search departments
export async function searchDepartments(
  criteria: Record<string, string>,
  page = 0,
  size = 10
): Promise<DepartmentPage> {
  const response = await apiClient.get<DepartmentPage>(
    "/departments/search",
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