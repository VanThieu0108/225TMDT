import { ChartCard, LineChart } from "./ChartCard";

function RevenueChart({ data }) {
  return (
    <ChartCard title="Doanh thu phí nền tảng" subtitle="Theo bộ lọc thời gian đang chọn">
      <LineChart data={data} color="#2F80ED" />
    </ChartCard>
  );
}

export default RevenueChart;
