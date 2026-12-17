import { useEffect, useState } from 'react';
import { BlockRenderer } from './BlockRenderer';
import type { Block } from './BlockRenderer';

const API = 'http://localhost:8082';

export default function App() {
  const [token, setToken] = useState<string | null>(localStorage.getItem('pps_token'));

  const [email, setEmail] = useState('editor1@demo.com');
  const [password, setPassword] = useState('Password@123');
  const [storefronts, setStorefronts] = useState<any[]>([]);
  const [sfId, setSfId] = useState<number | null>(null);
  const [products, setProducts] = useState<any[]>([]);
  const [selectedProduct, setSelectedProduct] = useState<any>(null);
  const [blocks, setBlocks] = useState<Block[]>([]);
  const [version, setVersion] = useState<number>(0);
  const [selectedIndex, setSelectedIndex] = useState<number | null>(null);
  const [message, setMessage] = useState('');

  const params = new URLSearchParams(window.location.search);
  const publicMode = params.get('public');
  const [publicData, setPublicData] = useState<any>(null);

  useEffect(() => {
    if (publicMode) {
      const [sf, slug] = publicMode.split('/');
      fetch(`${API}/api/public/${sf}/${slug}`).then(r => r.json()).then(setPublicData);
    }
  }, [publicMode]);

  const authHeaders: any = token ? { Authorization: `Bearer ${token}` } : {};

  async function login() {
    const res = await fetch(`${API}/api/auth/login`, {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password })
    });
    const data = await res.json();
    if (data.token) { setToken(data.token); localStorage.setItem('pps_token', data.token); }
    else setMessage('Login failed');
  }

  useEffect(() => {
    if (token && !publicMode) {
      fetch(`${API}/api/storefronts`, { headers: authHeaders }).then(r => r.json()).then((sfs) => {
        setStorefronts(sfs);
        if (sfs.length && sfId === null) setSfId(sfs[0].id);
      });
    }
  }, [token]);

  useEffect(() => {
    if (token && sfId) {
      fetch(`${API}/api/products?storefrontId=${sfId}`, { headers: authHeaders }).then(r => r.json()).then(setProducts);
    }
  }, [token, sfId]);

  async function loadDraft(productId: number) {
    const res = await fetch(`${API}/api/drafts?storefrontId=${sfId}&productId=${productId}`, { headers: authHeaders });
    const data = await res.json();
    setSelectedProduct(products.find(p => p.id === productId));
    try { setBlocks(JSON.parse(data.contentJson)); } catch { setBlocks([]); }
    setVersion(data.version);
  }

  async function saveDraft() {
    const res = await fetch(`${API}/api/drafts?storefrontId=${sfId}&productId=${selectedProduct.id}`, {
      method: 'PUT', headers: { ...authHeaders, 'Content-Type': 'application/json' },
      body: JSON.stringify({ contentJson: JSON.stringify(blocks), schemaVersion: 1, version })
    });
    if (res.status === 409) { setMessage('Stale draft: reload latest'); return; }
    const data = await res.json();
    setVersion(data.version);
    setMessage('Saved');
  }

  async function submit() {
    await fetch(`${API}/api/drafts/submit?storefrontId=${sfId}&productId=${selectedProduct.id}`, {
      method: 'POST', headers: authHeaders
    });
    setMessage('Submitted');
  }

  function addBlock(type: string) {
    const data = type === 'comparisonTable' ? { title: 'Title', rows: [] } :
      type === 'imageCarousel' ? { images: [] } : { steps: ['', '', ''] };
    setBlocks([...blocks, { type, data }]);
  }

  function removeBlock(i: number) {
    setBlocks(blocks.filter((_, idx) => idx !== i));
    setSelectedIndex(null);
  }

  function move(i: number, dir: number) {
    const j = i + dir;
    if (j < 0 || j >= blocks.length) return;
    const copy = [...blocks];
    [copy[i], copy[j]] = [copy[j], copy[i]];
    setBlocks(copy);
  }

  if (publicMode) {
    if (!publicData) return <div>Loading...</div>;
    let blocks: Block[] = [];
    try { blocks = JSON.parse(publicData.contentJson); } catch {}
    return (
      <div style={{ padding: 20 }}>
        <h1>{publicData.product}</h1>
        <BlockRenderer blocks={blocks} />
      </div>
    );
  }

  if (!token) {
    return (
      <div style={{ padding: 40 }}>
        <h2>Login</h2>
        <input value={email} onChange={e => setEmail(e.target.value)} placeholder="email" /><br />
        <input type="password" value={password} onChange={e => setPassword(e.target.value)} placeholder="password" /><br />
        <button onClick={login}>Login</button>
        <p>{message}</p>
      </div>
    );
  }

  return (
    <div style={{ display: 'grid', gridTemplateColumns: '220px 1fr 320px', height: '100vh' }}>
      <div style={{ borderRight: '1px solid #ddd', padding: 12, overflow: 'auto' }}>
        <h3>Storefronts</h3>
        <select value={sfId ?? ''} onChange={e => setSfId(Number(e.target.value))}>
          {storefronts.map(sf => <option key={sf.id} value={sf.id}>{sf.name}</option>)}
        </select>
        <h3>Products</h3>
        {products.map(p => (
          <div key={p.id} onClick={() => loadDraft(p.id)} style={{ cursor: 'pointer', padding: 4, background: selectedProduct?.id === p.id ? '#eee' : '' }}>
            {p.name} ({p.slug})
          </div>
        ))}
      </div>
      <div style={{ padding: 12, overflow: 'auto' }}>
        <h3>Preview</h3>
        <div style={{ display: 'flex', gap: 8, marginBottom: 8 }}>
          <button onClick={() => addBlock('comparisonTable')}>+ Comparison</button>
          <button onClick={() => addBlock('imageCarousel')}>+ Carousel</button>
          <button onClick={() => addBlock('threeStepGuide')}>+ Guide</button>
        </div>
        <BlockRenderer blocks={blocks} />
        <div style={{ marginTop: 12 }}>
          <button onClick={saveDraft}>Save draft</button>
          <button onClick={submit} style={{ marginLeft: 8 }}>Submit</button>
          <span style={{ marginLeft: 12 }}>{message}</span>
        </div>
      </div>
      <div style={{ borderLeft: '1px solid #ddd', padding: 12, overflow: 'auto' }}>
        <h3>Blocks</h3>
        {blocks.map((b, i) => (
          <div key={i} style={{ padding: 6, border: '1px solid #eee', marginBottom: 4, background: selectedIndex === i ? '#f0f8ff' : '' }}>
            <div onClick={() => setSelectedIndex(i)} style={{ cursor: 'pointer' }}>{b.type}</div>
            <div>
              <button onClick={() => move(i, -1)}>↑</button>
              <button onClick={() => move(i, 1)}>↓</button>
              <button onClick={() => removeBlock(i)}>×</button>
            </div>
          </div>
        ))}
        {selectedIndex !== null && (
          <div style={{ marginTop: 12 }}>
            <h4>Settings</h4>
            <textarea
              style={{ width: '100%', height: 160 }}
              value={JSON.stringify(blocks[selectedIndex].data, null, 2)}
              onChange={e => {
                try {
                  const data = JSON.parse(e.target.value);
                  const copy = [...blocks];
                  copy[selectedIndex] = { ...copy[selectedIndex], data };
                  setBlocks(copy);
                } catch {}
              }}
            />
          </div>
        )}
      </div>
    </div>
  );
}
