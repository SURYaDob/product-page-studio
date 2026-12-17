
export type Block = { type: string; data: any };

export function BlockRenderer({ blocks }: { blocks: Block[] }) {
  return (
    <div>
      {blocks.map((b, i) => {
        if (b.type === 'comparisonTable') {
          return (
            <section key={i} style={{ marginBottom: 16 }}>
              <h3>{b.data.title}</h3>
              <table style={{ width: '100%', borderCollapse: 'collapse' }}>
                <tbody>
                  {(b.data.rows || []).map((row: string[], r: number) => (
                    <tr key={r}>{row.map((c: string, cidx: number) => <td key={cidx} style={{ border: '1px solid #ccc', padding: 6 }}>{c}</td>)}</tr>
                  ))}
                </tbody>
              </table>
            </section>
          );
        }
        if (b.type === 'imageCarousel') {
          return (
            <section key={i} style={{ marginBottom: 16 }}>
              <div style={{ display: 'flex', gap: 8, overflowX: 'auto' }}>
                {(b.data.images || []).map((src: string, idx: number) => (
                  <img key={idx} src={src} alt="" style={{ width: 160, height: 100, objectFit: 'cover', borderRadius: 8 }} />
                ))}
              </div>
            </section>
          );
        }
        if (b.type === 'threeStepGuide') {
          return (
            <section key={i} style={{ marginBottom: 16 }}>
              <ol>{(b.data.steps || []).map((s: string, idx: number) => <li key={idx}>{s}</li>)}</ol>
            </section>
          );
        }
        return null;
      })}
    </div>
  );
}
