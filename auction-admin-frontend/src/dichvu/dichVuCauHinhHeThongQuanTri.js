import api from "./api";

const layDuLieu = (phanHoi) => phanHoi.data.duLieu;

export const layCauHinhHeThong = async () => {
  const phanHoi = await api.get("/admin/system-configs");
  return layDuLieu(phanHoi);
};

export const capNhatCauHinhHeThong = async (id, payload) => {
  const phanHoi = await api.put(`/admin/system-configs/${id}`, payload);
  return layDuLieu(phanHoi);
};

export const capNhatCauHinhTheoKhoa = async (khoa, payload) => {
  const phanHoi = await api.put(`/admin/system-configs/by-key/${encodeURIComponent(khoa)}`, payload);
  return layDuLieu(phanHoi);
};

export const layCauHinhThongBao = async () => {
  const phanHoi = await api.get("/admin/notification-configs");
  return layDuLieu(phanHoi);
};

export const layDanhMucHeThong = async () => {
  const phanHoi = await api.get("/admin/categories");
  return layDuLieu(phanHoi);
};

export const themDanhMucHeThong = async (payload) => {
  const phanHoi = await api.post("/admin/categories", payload);
  return layDuLieu(phanHoi);
};

export const capNhatDanhMucHeThong = async (id, payload) => {
  const phanHoi = await api.put(`/admin/categories/${id}`, payload);
  return layDuLieu(phanHoi);
};

export const anDanhMucHeThong = async (id) => {
  const phanHoi = await api.patch(`/admin/categories/${id}/hide`);
  return layDuLieu(phanHoi);
};

export const hienDanhMucHeThong = async (id) => {
  const phanHoi = await api.patch(`/admin/categories/${id}/show`);
  return layDuLieu(phanHoi);
};

export const layNoiDungTinh = async () => {
  const phanHoi = await api.get("/admin/static-contents");
  return layDuLieu(phanHoi);
};

export const themNoiDungTinh = async (payload) => {
  const phanHoi = await api.post("/admin/static-contents", payload);
  return layDuLieu(phanHoi);
};

export const capNhatNoiDungTinh = async (id, payload) => {
  const phanHoi = await api.put(`/admin/static-contents/${id}`, payload);
  return layDuLieu(phanHoi);
};

export const anNoiDungTinh = async (id) => {
  const phanHoi = await api.patch(`/admin/static-contents/${id}/hide`);
  return layDuLieu(phanHoi);
};

export const hienNoiDungTinh = async (id) => {
  const phanHoi = await api.patch(`/admin/static-contents/${id}/show`);
  return layDuLieu(phanHoi);
};
