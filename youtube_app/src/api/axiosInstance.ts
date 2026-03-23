import axios from 'axios';

const axiosInstance = axios.create({
  baseURL: 'http://localhost:8082/api', // adjust to your backend URL
  withCredentials: true, // send cookies for session-based auth
});

export default axiosInstance;