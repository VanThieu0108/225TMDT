const layGiaTri = (item) => Number(item?.giaTri || item?.soLuong || 0);

function EmptyState({ text = "Chưa có dữ liệu" }) {
  return <div className="dashboard-empty">{text}</div>;
}

export function ChartCard({ title, subtitle, children }) {
  return (
    <article className="chart-card">
      <div className="chart-card__header">
        <div>
          <h2>{title}</h2>
          {subtitle && <p>{subtitle}</p>}
        </div>
      </div>
      {children}
    </article>
  );
}

export function LineChart({ data = [], color = "#2F80ED" }) {
  if (!data.length) return <EmptyState />;
  const width = 520;
  const height = 210;
  const max = Math.max(...data.map(layGiaTri), 1);
  const step = data.length > 1 ? width / (data.length - 1) : width;
  const points = data.map((item, index) => {
    const x = index * step;
    const y = height - (layGiaTri(item) / max) * (height - 24) - 8;
    return `${x},${y}`;
  });

  return (
    <div className="svg-chart">
      <svg viewBox={`0 0 ${width} ${height}`} role="img">
        <defs>
          <linearGradient id={`lineFill-${color.replace("#", "")}`} x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stopColor={color} stopOpacity="0.24" />
            <stop offset="100%" stopColor={color} stopOpacity="0" />
          </linearGradient>
        </defs>
        <polyline className="svg-chart__grid" points={`0,${height - 1} ${width},${height - 1}`} />
        <polygon
          fill={`url(#lineFill-${color.replace("#", "")})`}
          points={`0,${height} ${points.join(" ")} ${width},${height}`}
        />
        <polyline fill="none" stroke={color} strokeWidth="4" strokeLinecap="round" strokeLinejoin="round" points={points.join(" ")} />
        {data.map((item, index) => {
          const [x, y] = points[index].split(",");
          return <circle key={`${item.nhan}-${index}`} cx={x} cy={y} r="4" fill="#FFFFFF" stroke={color} strokeWidth="3" />;
        })}
      </svg>
      <div className="chart-labels">
        <span>{data[0]?.nhan}</span>
        <span>{data[data.length - 1]?.nhan}</span>
      </div>
    </div>
  );
}

export function BarChart({ data = [], color = "#1E5AA8" }) {
  if (!data.length) return <EmptyState />;
  const max = Math.max(...data.map(layGiaTri), 1);
  return (
    <div className="bar-chart">
      {data.map((item, index) => (
        <div className="bar-chart__item" key={`${item.nhan}-${index}`}>
          <div className="bar-chart__track">
            <span style={{ height: `${Math.max((layGiaTri(item) / max) * 100, 3)}%`, background: color }} />
          </div>
          <small title={item.nhan}>{item.nhan}</small>
        </div>
      ))}
    </div>
  );
}

export function RadarChart({ data = [], color = "#1E5AA8" }) {
  if (!data.length) return <EmptyState />;

  const width = 300;
  const height = 260;
  const centerX = width / 2;
  const centerY = 124;
  const radius = 92;
  const max = Math.max(...data.map(layGiaTri), 1);
  const labelInterval = Math.max(Math.ceil(data.length / 12), 1);

  const layToaDo = (index, value = max, labelOffset = 0) => {
    const angle = -Math.PI / 2 + (index * Math.PI * 2) / data.length;
    const pointRadius = (layGiaTri({ giaTri: value }) / max) * radius + labelOffset;
    return {
      x: centerX + Math.cos(angle) * pointRadius,
      y: centerY + Math.sin(angle) * pointRadius,
    };
  };

  const polygonPoints = data
    .map((item, index) => {
      const { x, y } = layToaDo(index, layGiaTri(item));
      return `${x},${y}`;
    })
    .join(" ");

  const gridLevels = [0.25, 0.5, 0.75, 1];
  const tongLuotTraGia = data.reduce((sum, item) => sum + layGiaTri(item), 0);
  const diemCaoNhat = data.reduce((maxItem, item) => (layGiaTri(item) > layGiaTri(maxItem) ? item : maxItem), data[0]);

  return (
    <div className="radar-chart">
      <svg viewBox={`0 0 ${width} ${height}`} role="img">
        <defs>
          <radialGradient id={`radarFill-${color.replace("#", "")}`} cx="50%" cy="44%" r="60%">
            <stop offset="0%" stopColor={color} stopOpacity="0.34" />
            <stop offset="100%" stopColor={color} stopOpacity="0.08" />
          </radialGradient>
        </defs>

        {gridLevels.map((level) => (
          <polygon
            key={level}
            className="radar-chart__grid"
            points={data
              .map((_, index) => {
                const { x, y } = layToaDo(index, max * level);
                return `${x},${y}`;
              })
              .join(" ")}
          />
        ))}

        {data.map((item, index) => {
          const outer = layToaDo(index);
          const label = layToaDo(index, max, 20);
          const canShowLabel = index % labelInterval === 0 || index === data.length - 1;
          const anchor = label.x < centerX - 12 ? "end" : label.x > centerX + 12 ? "start" : "middle";

          return (
            <g key={`${item.nhan}-${index}`}>
              <line className="radar-chart__axis" x1={centerX} y1={centerY} x2={outer.x} y2={outer.y} />
              {canShowLabel && (
                <text className="radar-chart__label" x={label.x} y={label.y} textAnchor={anchor}>
                  {item.nhan}
                </text>
              )}
            </g>
          );
        })}

        <polygon className="radar-chart__area" fill={`url(#radarFill-${color.replace("#", "")})`} stroke={color} points={polygonPoints} />

        {data.map((item, index) => {
          const { x, y } = layToaDo(index, layGiaTri(item));
          return (
            <circle key={`${item.nhan}-${index}-point`} cx={x} cy={y} r="3.5" fill="#ffffff" stroke={color} strokeWidth="2.5">
              <title>{`${item.nhan}: ${layGiaTri(item).toLocaleString("vi-VN")} lượt trả giá`}</title>
            </circle>
          );
        })}
      </svg>
      <div className="radar-chart__summary">
        <span>Tổng lượt trả giá: {tongLuotTraGia.toLocaleString("vi-VN")}</span>
        <span>Cao nhất: {diemCaoNhat?.nhan} ({layGiaTri(diemCaoNhat).toLocaleString("vi-VN")})</span>
      </div>
    </div>
  );
}

export function HorizontalBars({ data = [] }) {
  if (!data.length) return <EmptyState />;
  const max = Math.max(...data.map(layGiaTri), 1);
  return (
    <div className="horizontal-bars">
      {data.map((item, index) => (
        <div className="horizontal-bars__row" key={`${item.nhan}-${index}`}>
          <span title={item.nhan}>{item.nhan}</span>
          <div><i style={{ width: `${(layGiaTri(item) / max) * 100}%` }} /></div>
          <strong>{layGiaTri(item).toLocaleString("vi-VN")}</strong>
        </div>
      ))}
    </div>
  );
}

export function PieChart({ data = [] }) {
  if (!data.length) return <EmptyState />;
  const tong = data.reduce((sum, item) => sum + Number(item.soLuong || 0), 0) || 1;
  const segments = data.map((item, index) => {
    const percent = (Number(item.soLuong || 0) / tong) * 100;
    const previous = data.slice(0, index).reduce((sum, current) => sum + (Number(current.soLuong || 0) / tong) * 100, 0);
    return {
      item,
      dash: `${percent} ${100 - percent}`,
      offset: 25 - previous,
    };
  });

  return (
    <div className="pie-layout">
      <svg className="pie-chart" viewBox="0 0 42 42" role="img">
        {segments.map(({ item, dash, offset }) => (
          <circle
            key={item.trangThai}
            r="15.915"
            cx="21"
            cy="21"
            fill="transparent"
            stroke={item.mau}
            strokeWidth="7"
            strokeDasharray={dash}
            strokeDashoffset={offset}
          />
        ))}
      </svg>
      <div className="pie-legend">
        {data.map((item) => (
          <span key={item.trangThai}>
            <i style={{ background: item.mau }} />
            {item.trangThai}: {item.soLuong}
          </span>
        ))}
      </div>
    </div>
  );
}

export function Heatmap({ data = [] }) {
  if (!data.length) return <EmptyState />;
  const max = Math.max(...data.map((item) => Number(item.giaTri || 0)), 1);
  return (
    <div className="heatmap">
      {data.slice(0, 84).map((item, index) => (
        <span
          key={`${item.ngay}-${item.gio}-${index}`}
          title={`${item.ngay} ${item.gio}:00 - ${item.giaTri}`}
          style={{ opacity: 0.18 + (Number(item.giaTri || 0) / max) * 0.82 }}
        />
      ))}
    </div>
  );
}
