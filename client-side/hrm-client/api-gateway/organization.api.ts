import apiClient from "@/api-gateway/axios";

interface PageResponse<T> {
  content: T[];
  totalPages: number;
}

export interface DepartmentOption {
  id: string;
  name: string;
  status: string;
}

export interface PositionOption {
  id: string;
  title: string;
  departmentId: string | null;
  status: string;
}

async function getAllPages<T>(path: string): Promise<T[]> {
  const items: T[] = [];
  let page = 0;
  let totalPages = 1;

  while (page < totalPages) {
    const response = await apiClient.get<PageResponse<T>>(path, {
      params: { page, size: 100 },
    });
    items.push(...response.data.content);
    totalPages = response.data.totalPages;
    page += 1;
  }

  return items;
}

export async function getActiveDepartments(): Promise<DepartmentOption[]> {
  const departments =
    await getAllPages<DepartmentOption>("/departments");
  return departments.filter((department) => department.status === "ACTIVE");
}

export async function getActivePositions(): Promise<PositionOption[]> {
  const positions = await getAllPages<PositionOption>("/positions");
  return positions.filter((position) => position.status === "ACTIVE");
}
