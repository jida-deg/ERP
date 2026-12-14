

export interface DepartmentRequest {
  departmentCode: string;
  name: string;
  description?: string;
  parentDepartmentId?: string | null;
}

export interface DepartmentResponse {
  id: string;
  departmentCode: string;
  name: string;
  description: string | null;
  parentDepartmentId: string | null;
  parentDepartmentName: string | null;
  status: string;
  createdAt: string;
  updatedAt: string;
}

export interface DepartmentPage {
  content: DepartmentResponse[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
}
