import { ChartCard, PieChart } from "./ChartCard";

function AuctionPieChart({ data }) {
  return (
    <ChartCard title="Trạng thái phiên đấu giá" subtitle="Phân bổ phiên đấu giá">
      <PieChart data={data} />
    </ChartCard>
  );
}

export default AuctionPieChart;
