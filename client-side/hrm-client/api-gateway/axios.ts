import axios from 'axios';
import keycloak from '@/auth/keycloak';
const apiClient = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_URL,
  timeout: 10000, // Set a timeout for requests (in milliseconds)
  headers: {
    'Content-Type': 'application/json',
    // Add any other default headers you need here
  },
});


// Attach Keycloak access token to every API request
apiClient.interceptors.request.use(
  async (config) => {
    if (!keycloak.authenticated) {
      throw new Error("User is not authenticated");
    }

    // Refresh token if it expires within 30 seconds
    await keycloak.updateToken(30);

    config.headers.set(
      "Authorization",
      `Bearer ${keycloak.token}`
    );

    return config;
  },
  (error) => Promise.reject(error)
);

// export default apiClient;
export default apiClient;