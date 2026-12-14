export interface PositionRequest {
  positionCode: string;
  title: string;
  description?: string;
  departmentId: string;
}

export interface PositionResponse {
  id: string;
  positionCode: string;
  title: string;
  description: string | null;
  departmentId: string;
  departmentName: string;
  status: string;
  createdAt: string;
  updatedAt: string;
}

export interface PositionPage {
  content: PositionResponse[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
}