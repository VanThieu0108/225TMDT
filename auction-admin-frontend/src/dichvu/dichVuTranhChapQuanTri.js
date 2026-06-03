import api from "./api";

const layDuLieu = (phanHoi) => phanHoi.data.duLieu;

export const layThongKeTranhChap = async () => {
  const phanHoi = await api.get("/admin/disputes/statistics");
  return layDuLieu(phanHoi);
};

export const layTrangThaiTranhChap = async () => {
  const phanHoi = await api.get("/admin/disputes/statuses");
  return layDuLieu(phanHoi);
};

export const layDanhSachTranhChap = async (params) => {
  const phanHoi = await api.get("/admin/disputes", { params });
  return layDuLieu(phanHoi);
};

export const layChiTietTranhChap = async (id) => {
  const phanHoi = await api.get(`/admin/disputes/${id}`);
  return layDuLieu(phanHoi);
};

export const layKyQuyTranhChap = async (id) => {
  const phanHoi = await api.get(`/admin/disputes/${id}/escrow-deposit`);
  return layDuLieu(phanHoi);
};

export const xuLyTranhChap = async (id, payload) => {
  const phanHoi = await api.post(`/admin/disputes/${id}/resolve`, payload);
  return layDuLieu(phanHoi);
};
