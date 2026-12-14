import employeeSchema from "@/app/employees/new/employee.schema";
import type { z } from "zod";
import apiClient from "@/api-gateway/axios";


export interface EmployeeResponse {
  id: string;
  employeeCode: string;
  firstName: string;
  lastName: string;
  birthDate: string;
  email: string;
  phoneNumber?: string;
  hireDate: string;
  employmentStatus: string;
  employmentType: string;
  departmentId: string | null;
  positionId: string | null;
  createdAt: string;
  updatedAt: string;
}

interface EmployeePage {
  content: EmployeeResponse[];
  totalPages: number;
}

export async function getEmployees(): Promise<EmployeeResponse[]> {
  const employees: EmployeeResponse[] = [];
  let page = 0;
  let totalPages = 1;

  while (page < totalPages) {
    const response = await apiClient.get<EmployeePage>("/employees", {
      params: { page, size: 100 },
    });

    employees.push(...response.data.content);
    totalPages = response.data.totalPages;
    page += 1;
  }

  return employees;
}

export const createEmployee = async (employeeData: z.infer<typeof employeeSchema>): Promise<EmployeeResponse> => {
  const response = await apiClient.post<EmployeeResponse>("/employees", employeeData);
  return response.data;
};