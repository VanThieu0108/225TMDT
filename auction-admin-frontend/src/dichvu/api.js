import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8080/api",
  withCredentials: true,
  headers: {
    "Content-Type": "application/json",
  },
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error?.response?.status;
    if (status === 401 || status === 403) {
      localStorage.removeItem("thongTinQuanTri");
      if (window.location.pathname !== "/dangnhap") {
        window.location.href = "/dangnhap";
      }
    }
    return Promise.reject(error);
  }
);

export default api;
