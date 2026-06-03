import api from "./api";

export const dangNhapQuanTri = async (duLieuDangNhap) => {
  const phanHoi = await api.post("/xacthuc/quantri/dangnhap", duLieuDangNhap);
  return phanHoi.data;
};

export const dangXuatQuanTri = async () => {
  const phanHoi = await api.post("/xacthuc/quantri/dangxuat");
  return phanHoi.data;
};
