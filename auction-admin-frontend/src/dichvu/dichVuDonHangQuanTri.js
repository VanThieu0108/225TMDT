import api from "./api";

const layDuLieu = (phanHoi) => phanHoi.data.duLieu;

export const layThongKeDonHang = async () => {
  const phanHoi = await api.get("/admin/orders/statistics");
  return layDuLieu(phanHoi);
};

export const layTrangThaiDonHang = async () => {
  const phanHoi = await api.get("/admin/orders/statuses");
  return layDuLieu(phanHoi);
};

export const layDanhSachDonHang = async (params) => {
  const phanHoi = await api.get("/admin/orders", { params });
  return layDuLieu(phanHoi);
};

export const layChiTietDonHang = async (id) => {
  const phanHoi = await api.get(`/admin/orders/${id}`);
  return layDuLieu(phanHoi);
};

export const capNhatTrangThaiDonHang = async (id, payload) => {
  const phanHoi = await api.post(`/admin/orders/${id}/update-status`, payload);
  return layDuLieu(phanHoi);
};

export const hoanTienDonHang = async (id, payload) => {
  const phanHoi = await api.post(`/admin/orders/${id}/refund`, payload);
  return layDuLieu(phanHoi);
};

export const huyDonHang = async (id, payload) => {
  const phanHoi = await api.post(`/admin/orders/${id}/cancel`, payload);
  return layDuLieu(phanHoi);
};

export const capNhatVanChuyenDonHang = async (id, payload) => {
  const phanHoi = await api.put(`/admin/orders/${id}/shipping`, payload);
  return layDuLieu(phanHoi);
};

export const giaiNganEscrowDonHang = async (id, payload) => {
  const phanHoi = await api.post(`/admin/orders/${id}/release-escrow`, payload);
  return layDuLieu(phanHoi);
};
