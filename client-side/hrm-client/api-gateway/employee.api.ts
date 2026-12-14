import employeeSchema from "@/app/employees/new/employee.schema";
import type { z } from "zod";
import apiClient from "@/api-gateway/axios";


export interface EmployeeResponse {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber?: string;
  position: string;
  department: string;
  startDate: string; // Assuming the API returns dates as strings
  hireDate: string; // Assuming the API returns dates as strings
  salary: number;
}

export const createEmployee = async (employeeData: z.infer<typeof employeeSchema>): Promise<EmployeeResponse> => {
  const response = await apiClient.post<EmployeeResponse>("/employees", employeeData);
  return response.data;
};