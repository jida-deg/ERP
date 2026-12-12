import axios from "axios";
import employeeSchema from "@/app/employees/new/employee.schema";
import z from "zod";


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
  try {
    const response = await axios.post<EmployeeResponse>(`${process.env.PUBLIC_API_URL}/employees`, employeeData);
    return response.data;
  } catch (error) {
    console.error("Error creating employee:", error);
    throw error; // Rethrow the error to be handled by the caller
  }
};