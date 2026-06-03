import api from "./api";

const layDuLieu = (phanHoi) => phanHoi.data.duLieu;

export const layThongKeAuditLog = async () => {
  const phanHoi = await api.get("/admin/audit-logs/statistics");
  return layDuLieu(phanHoi);
};

export const layHanhDongAuditLog = async () => {
  const phanHoi = await api.get("/admin/audit-logs/actions");
  return layDuLieu(phanHoi);
};

export const layDanhSachAuditLog = async (params) => {
  const phanHoi = await api.get("/admin/audit-logs", { params });
  return layDuLieu(phanHoi);
};

export const layChiTietAuditLog = async (id) => {
  const phanHoi = await api.get(`/admin/audit-logs/${id}`);
  return layDuLieu(phanHoi);
};

export const layDanhSachCanhBaoGianLan = async (params) => {
  const phanHoi = await api.get("/admin/fraud-alerts", { params });
  return layDuLieu(phanHoi);
};

export const danhDauCanhBaoDaXem = async (id) => {
  const phanHoi = await api.post(`/admin/fraud-alerts/${id}/mark-reviewed`);
  return layDuLieu(phanHoi);
};
