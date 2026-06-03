import { ChartCard, RadarChart } from "./ChartCard";

function BidChart({ data }) {
  return (
    <ChartCard title="Lượt trả giá" subtitle="Số lượt trả giá theo thời gian">
      <RadarChart data={data} color="#1E5AA8" />
    </ChartCard>
  );
}

export default BidChart;
