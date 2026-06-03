import api from "./api";

const layDuLieu = async (url, params) => {
  const phanHoi = await api.get(url, { params });
  return phanHoi.data.duLieu;
};

export const layDashboardAdmin = async (khoang = "30d") => {
  const [
    tongQuan,
    taiChinh,
    doanhThu,
    auctionStatus,
    pendingProducts,
    disputes,
    endingSoon,
    recentActivity,
  ] = await Promise.all([
    layDuLieu("/admin/dashboard/tong-quan"),
    layDuLieu("/admin/dashboard/tai-chinh"),
    layDuLieu("/admin/dashboard/doanh-thu", { khoang }),
    layDuLieu("/admin/dashboard/auction-status"),
    layDuLieu("/admin/dashboard/pending-products"),
    layDuLieu("/admin/dashboard/disputes"),
    layDuLieu("/admin/dashboard/ending-soon"),
    layDuLieu("/admin/dashboard/recent-activity"),
  ]);

  return {
    tongQuan,
    taiChinh,
    doanhThu,
    auctionStatus,
    pendingProducts,
    disputes,
    endingSoon,
    recentActivity,
  };
};
