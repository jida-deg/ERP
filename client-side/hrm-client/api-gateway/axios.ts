import axios from 'axios';

const apiClient = axios.create({
  baseURL: process.env.PUBLIC_API_URL, // Replace with your API base URL
  timeout: 10000, // Set a timeout for requests (in milliseconds)
  headers: {
    'Content-Type': 'application/json',
    // Add any other default headers you need here
  },
});

export default apiClient;