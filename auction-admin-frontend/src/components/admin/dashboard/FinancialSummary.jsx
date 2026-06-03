const dinhDangTien = (value) =>
  new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
    maximumFractionDigits: 0,
  }).format(Number(value || 0));

const FINANCE_CARDS = [
  ["doanhThuPhiSan", "Doanh thu phí sàn", "Phí nền tảng từ thanh toán thành công"],
  ["tongSoDuHeThong", "Số dư trong hệ thống", "Tổng ví khả dụng, đặt cọc và đóng băng"],
  ["tongEscrowDangGiu", "Escrow đang tạm giữ", "Tiền đang giữ chờ giao dịch hoàn tất"],
  ["tongGiaTriThanhToan", "Giá trị thanh toán", "Tổng thanh toán thành công"],
];

function FinancialSummary({ data, loading }) {
  const soThanhToan = Number(data?.soThanhToanThanhCong || 0).toLocaleString("vi-VN");
  const max = Math.max(...FINANCE_CARDS.map(([key]) => Number(data?.[key] || 0)), 1);

  return (
    <section className="finance-panel" aria-label="Báo cáo tài chính">
      <div className="finance-panel__header">
        <div>
          <h2>Báo cáo tài chính</h2>
          <p>Doanh thu phí sàn, số dư ví và tiền đang tạm giữ trong Escrow.</p>
        </div>
        <span>{loading ? "Đang tải" : `${soThanhToan} thanh toán`}</span>
      </div>

      <div className="finance-grid">
        {FINANCE_CARDS.map(([key, label, description]) => {
          const value = Number(data?.[key] || 0);
          return (
            <article className="finance-card" key={key}>
              <span>{label}</span>
              <strong>{loading ? "..." : dinhDangTien(value)}</strong>
              <p>{description}</p>
              <div className="finance-card__bar">
                <i style={{ width: `${loading ? 18 : Math.max((value / max) * 100, value > 0 ? 6 : 0)}%` }} />
              </div>
            </article>
          );
        })}
      </div>
    </section>
  );
}

export default FinancialSummary;
