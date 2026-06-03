import api from "./api";

const layDuLieu = (phanHoi) => phanHoi.data.duLieu;

export const layBoLocNguoiDung = async () => {
  const phanHoi = await api.get("/admin/users/filters");
  return layDuLieu(phanHoi);
};

export const layDanhSachNguoiDung = async (boLoc) => {
  const phanHoi = await api.get("/admin/users", { params: boLoc });
  return layDuLieu(phanHoi);
};

export const layChiTietNguoiDung = async (id) => {
  const phanHoi = await api.get(`/admin/users/${id}`);
  return layDuLieu(phanHoi);
};

export const layHoatDongNguoiDung = async (id) => {
  const phanHoi = await api.get(`/admin/users/${id}/activity`);
  return layDuLieu(phanHoi);
};

export const layGiaoDichNguoiDung = async (id) => {
  const phanHoi = await api.get(`/admin/users/${id}/transactions`);
  return layDuLieu(phanHoi);
};

export const laySoDuNguoiDung = async (id) => {
  const phanHoi = await api.get(`/admin/users/${id}/balance`);
  return layDuLieu(phanHoi);
};

export const layLichSuDatCoc = async (id) => {
  const phanHoi = await api.get(`/admin/users/${id}/deposit-history`);
  return layDuLieu(phanHoi);
};

export const layUyTinNguoiDung = async (id) => {
  const phanHoi = await api.get(`/admin/users/${id}/reputation`);
  return layDuLieu(phanHoi);
};

export const khoaNguoiDung = async (id, lyDo) => {
  const phanHoi = await api.post(`/admin/users/${id}/lock`, { lyDo });
  return layDuLieu(phanHoi);
};

export const moKhoaNguoiDung = async (id) => {
  const phanHoi = await api.post(`/admin/users/${id}/unlock`);
  return layDuLieu(phanHoi);
};

export const resetMatKhauNguoiDung = async (id) => {
  const phanHoi = await api.post(`/admin/users/${id}/reset-password`);
  return layDuLieu(phanHoi);
};

export const xoaMemNguoiDung = async (id, lyDo) => {
  const phanHoi = await api.post(`/admin/users/${id}/soft-delete`, { lyDo });
  return layDuLieu(phanHoi);
};
