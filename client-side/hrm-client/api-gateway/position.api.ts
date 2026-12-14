import apiClient from "./axios";

import type {
  PositionRequest,
  PositionResponse,
  PositionPage,
} from "./position.types";

// Get all positions with pagination and search
export async function getPositions(
  page = 0,
  size = 10,
  criteria: Record<string, string> = {}
): Promise<PositionPage> {
  const response = await apiClient.get<PositionPage>("/positions", {
    params: {
      ...criteria,
      page,
      size,
    },
  });

  return response.data;
}

// Get position by ID
export async function getPositionById(
  id: string
): Promise<PositionResponse> {
  const response = await apiClient.get<PositionResponse>(
    `/positions/${id}`
  );

  return response.data;
}

// Create position
export async function createPosition(
  data: PositionRequest
): Promise<PositionResponse> {
  const response = await apiClient.post<PositionResponse>(
    "/positions",
    data
  );

  return response.data;
}

// Update position
export async function updatePosition(
  id: string,
  data: PositionRequest
): Promise<PositionResponse> {
  const response = await apiClient.put<PositionResponse>(
    `/positions/${id}`,
    data
  );

  return response.data;
}

// Delete position
export async function deletePosition(id: string): Promise<void> {
  await apiClient.delete(`/positions/${id}`);
}