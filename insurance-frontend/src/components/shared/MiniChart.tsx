interface MiniBarChartProps {
  data: { label: string; value: number; color?: string }[];
  height?: number;
}

export function MiniBarChart({ data, height = 160 }: MiniBarChartProps) {
  const max = Math.max(...data.map((d) => d.value), 1);
  const barWidth = Math.min(32, Math.floor(200 / data.length));
  const gap = Math.min(12, Math.floor(60 / data.length));
  const totalWidth = data.length * (barWidth + gap) - gap;

  return (
    <svg viewBox={`0 0 ${totalWidth + 20} ${height + 30}`} className="w-full" style={{ maxHeight: height + 30 }}>
      {data.map((d, i) => {
        const barHeight = (d.value / max) * height;
        const x = 10 + i * (barWidth + gap);
        const y = height - barHeight;
        return (
          <g key={d.label}>
            <rect
              x={x} y={y} width={barWidth} height={barHeight}
              rx={4}
              className={d.color || 'fill-primary/70'}
              style={{ fill: d.color }}
            />
            <text
              x={x + barWidth / 2} y={height + 16}
              textAnchor="middle"
              className="fill-muted-foreground text-[9px]"
            >
              {d.label}
            </text>
            <text
              x={x + barWidth / 2} y={y - 4}
              textAnchor="middle"
              className="fill-foreground text-[9px] font-medium"
            >
              {d.value}
            </text>
          </g>
        );
      })}
    </svg>
  );
}

interface MiniLineChartProps {
  data: number[];
  labels?: string[];
  color?: string;
  height?: number;
}

export function MiniLineChart({ data, labels, color = 'oklch(var(--primary))', height = 120 }: MiniLineChartProps) {
  if (data.length < 2) return null;
  const min = Math.min(...data);
  const max = Math.max(...data);
  const range = max - min || 1;
  const padding = 20;
  const width = 300;
  const chartH = height - padding;

  const points = data.map((v, i) => ({
    x: padding + (i / (data.length - 1)) * (width - padding * 2),
    y: padding / 2 + (1 - (v - min) / range) * chartH,
  }));

  const linePath = points.map((p, i) => `${i === 0 ? 'M' : 'L'} ${p.x} ${p.y}`).join(' ');
  const areaPath = `${linePath} L ${points[points.length - 1].x} ${height} L ${points[0].x} ${height} Z`;

  return (
    <svg viewBox={`0 0 ${width} ${height + (labels ? 20 : 0)}`} className="w-full" style={{ maxHeight: height + (labels ? 20 : 0) }}>
      <defs>
        <linearGradient id={`area-${color.replace(/[^a-z0-9]/g, '')}`} x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stopColor={color} stopOpacity={0.15} />
          <stop offset="100%" stopColor={color} stopOpacity={0} />
        </linearGradient>
      </defs>
      <path d={areaPath} fill={`url(#area-${color.replace(/[^a-z0-9]/g, '')})`} />
      <path d={linePath} fill="none" stroke={color} strokeWidth={2} strokeLinecap="round" strokeLinejoin="round" />
      {points.map((p, i) => (
        <circle key={i} cx={p.x} cy={p.y} r={3} fill="white" stroke={color} strokeWidth={1.5} />
      ))}
      {labels?.map((l, i) => (
        <text
          key={l}
          x={points[i]?.x ?? 0}
          y={height + 14}
          textAnchor="middle"
          className="fill-muted-foreground text-[9px]"
        >
          {l}
        </text>
      ))}
    </svg>
  );
}

interface DonutChartProps {
  segments: { label: string; value: number; color: string }[];
  size?: number;
  centerLabel?: string;
  centerValue?: string;
}

export function DonutChart({ segments, size = 140, centerLabel, centerValue }: DonutChartProps) {
  const total = segments.reduce((s, d) => s + d.value, 0) || 1;
  const radius = size / 2 - 8;
  const circumference = 2 * Math.PI * radius;
  let offset = 0;

  return (
    <div className="flex items-center gap-6">
      <svg width={size} height={size} viewBox={`0 0 ${size} ${size}`}>
        {segments.map((seg) => {
          const pct = seg.value / total;
          const dash = pct * circumference;
          const currentOffset = offset;
          offset += dash;
          return (
            <circle
              key={seg.label}
              cx={size / 2} cy={size / 2} r={radius}
              fill="none" stroke={seg.color} strokeWidth={16}
              strokeDasharray={`${dash} ${circumference - dash}`}
              strokeDashoffset={-currentOffset}
              strokeLinecap="round"
              transform={`rotate(-90 ${size / 2} ${size / 2})`}
            />
          );
        })}
        {centerValue && (
          <>
            <text x={size / 2} y={size / 2 - 4} textAnchor="middle" className="fill-foreground text-lg font-bold">{centerValue}</text>
            {centerLabel && <text x={size / 2} y={size / 2 + 12} textAnchor="middle" className="fill-muted-foreground text-[9px]">{centerLabel}</text>}
          </>
        )}
      </svg>
      <div className="space-y-2">
        {segments.map((seg) => (
          <div key={seg.label} className="flex items-center gap-2 text-xs">
            <div className="h-2.5 w-2.5 rounded-full" style={{ backgroundColor: seg.color }} />
            <span className="text-muted-foreground">{seg.label}</span>
            <span className="font-medium">{seg.value}</span>
          </div>
        ))}
      </div>
    </div>
  );
}
