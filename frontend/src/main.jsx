import React, { useEffect, useMemo, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './styles.css';

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8082';

async function api(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    credentials: 'include',
    headers: {
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...options.headers,
    },
    ...options,
  });

  const text = await response.text();
  if (!response.ok) throw new Error(text || `請求失敗 (${response.status})`);
  if (!text) return null;
  try { return JSON.parse(text); } catch { return text; }
}

const emptyProject = { name: '', description: '' };
const emptyTask = { title: '', description: '', status: 0, priority: 1, dueDate: '' };

const statusMeta = {
  0: { label: '待處理', className: 'status-todo' },
  1: { label: '進行中', className: 'status-doing' },
  2: { label: '已完成', className: 'status-done' },
};

const priorityMeta = {
  0: { label: '低', className: 'priority-low' },
  1: { label: '中', className: 'priority-medium' },
  2: { label: '高', className: 'priority-high' },
};

function Modal({ title, children, onClose, wide = false }) {
  return (
    <div className="modal-backdrop" onMouseDown={onClose}>
      <section className={`modal ${wide ? 'modal-wide' : ''}`} onMouseDown={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h2>{title}</h2>
          <button className="icon-button" onClick={onClose} aria-label="關閉">×</button>
        </div>
        {children}
      </section>
    </div>
  );
}

function AuthScreen({ onAuthenticated }) {
  const [mode, setMode] = useState('login');
  const [form, setForm] = useState({ email: '', password: '' });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');

  async function submit(e) {
    e.preventDefault();
    setLoading(true); setError(''); setMessage('');
    try {
      if (mode === 'register') {
        await api('/register', { method: 'POST', body: JSON.stringify(form) });
        setMessage('註冊成功，現在可以登入。');
        setMode('login');
      } else {
        const email = await api('/login', { method: 'POST', body: JSON.stringify(form) });
        onAuthenticated(email);
      }
    } catch (err) { setError(err.message); }
    finally { setLoading(false); }
  }

  return (
    <main className="auth-page">
      <section className="auth-brand">
        <div className="brand-mark">TF</div>
        <p className="eyebrow">PROJECT COLLABORATION</p>
        <h1>把團隊的工作，<br />放進同一張地圖。</h1>
        <p>建立專案、安排任務、控制成員權限。所有人看見同一份進度。</p>
        <div className="feature-row"><span>01</span><div><b>Project Space</b><small>每個專案都是獨立協作空間</small></div></div>
        <div className="feature-row"><span>02</span><div><b>Role Control</b><small>OWNER、EDITOR、VIEWER 三級權限</small></div></div>
        <div className="feature-row"><span>03</span><div><b>Task Flow</b><small>從待處理一路推進到完成</small></div></div>
      </section>

      <section className="auth-panel">
        <div className="auth-card">
          <p className="eyebrow">WELCOME TO TASKFLOW</p>
          <h2>{mode === 'login' ? '登入工作區' : '建立新帳號'}</h2>
          <p className="muted">{mode === 'login' ? '繼續管理你的專案與任務。' : '密碼至少需要 8 個字元。'}</p>
          <form onSubmit={submit}>
            <label>Email<input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} placeholder="you@example.com" required /></label>
            <label>密碼<input type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} placeholder="至少 8 個字元" required /></label>
            {error && <div className="alert error">{error}</div>}
            {message && <div className="alert success">{message}</div>}
            <button className="primary full" disabled={loading}>{loading ? '處理中…' : mode === 'login' ? '登入' : '註冊'}</button>
          </form>
          <button className="text-button" onClick={() => { setMode(mode === 'login' ? 'register' : 'login'); setError(''); setMessage(''); }}>
            {mode === 'login' ? '還沒有帳號？建立帳號' : '已經有帳號？返回登入'}
          </button>
        </div>
      </section>
    </main>
  );
}

function ProjectForm({ initial = emptyProject, onSubmit, onCancel, submitLabel }) {
  const [form, setForm] = useState(initial);
  return <form onSubmit={(e) => { e.preventDefault(); onSubmit(form); }} className="form-stack">
    <label>專案名稱<input maxLength="50" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required /></label>
    <label>專案描述<textarea maxLength="500" rows="5" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} required /></label>
    <div className="form-actions"><button type="button" className="secondary" onClick={onCancel}>取消</button><button className="primary">{submitLabel}</button></div>
  </form>;
}

function TaskForm({ initial = emptyTask, onSubmit, onCancel, submitLabel }) {
  const [form, setForm] = useState(initial);
  return <form onSubmit={(e) => { e.preventDefault(); onSubmit({ ...form, status: Number(form.status), priority: Number(form.priority) }); }} className="form-stack">
    <label>任務標題<input maxLength="50" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required /></label>
    <label>詳細描述<textarea maxLength="500" rows="4" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} required /></label>
    <div className="form-grid">
      <label>狀態<select value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}><option value="0">待處理</option><option value="1">進行中</option><option value="2">已完成</option></select></label>
      <label>優先級<select value={form.priority} onChange={(e) => setForm({ ...form, priority: e.target.value })}><option value="0">低</option><option value="1">中</option><option value="2">高</option></select></label>
    </div>
    <label>截止日期<input type="date" value={form.dueDate} onChange={(e) => setForm({ ...form, dueDate: e.target.value })} required /></label>
    <div className="form-actions"><button type="button" className="secondary" onClick={onCancel}>取消</button><button className="primary">{submitLabel}</button></div>
  </form>;
}

function MembersPanel({ projectId, onClose, notify }) {
  const [members, setMembers] = useState([]);
  const [form, setForm] = useState({ email: '', role: 'EDITOR' });
  const [loading, setLoading] = useState(true);

  async function load() {
    try { setMembers(await api(`/projects/${projectId}/members`)); }
    catch (err) { notify(err.message, 'error'); }
    finally { setLoading(false); }
  }
  useEffect(() => { load(); }, [projectId]);

  async function addMember(e) {
    e.preventDefault();
    try { await api(`/projects/${projectId}/members`, { method: 'POST', body: JSON.stringify(form) }); setForm({ email: '', role: 'EDITOR' }); await load(); notify('成員已加入'); }
    catch (err) { notify(err.message, 'error'); }
  }

  async function changeRole(userId, role) {
    try { await api(`/projects/${projectId}/members/${userId}`, { method: 'PUT', body: JSON.stringify({ role }) }); await load(); notify('角色已更新'); }
    catch (err) { notify(err.message, 'error'); }
  }

  async function remove(userId) {
    if (!confirm('確定移除此成員？')) return;
    try { await api(`/projects/${projectId}/members/${userId}`, { method: 'DELETE' }); await load(); notify('成員已移除'); }
    catch (err) { notify(err.message, 'error'); }
  }

  return <Modal title="專案成員與權限" onClose={onClose} wide>
    <form className="member-add" onSubmit={addMember}>
      <input type="email" placeholder="輸入已註冊成員的 Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required />
      <select value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value })}><option value="EDITOR">EDITOR</option><option value="VIEWER">VIEWER</option></select>
      <button className="primary">加入成員</button>
    </form>
    <div className="member-list">
      {loading ? <div className="empty">載入中…</div> : members.map(member => <div className="member-row" key={member.userId}>
        <div className="avatar">{member.email.slice(0, 1).toUpperCase()}</div>
        <div className="member-info"><b>{member.email}</b><small>User ID · {member.userId}</small></div>
        {member.role === 'OWNER' ? <span className="role owner">OWNER</span> : <select value={member.role} onChange={(e) => changeRole(member.userId, e.target.value)}><option value="EDITOR">EDITOR</option><option value="VIEWER">VIEWER</option></select>}
        {member.role !== 'OWNER' && <button className="danger-text" onClick={() => remove(member.userId)}>移除</button>}
      </div>)}
    </div>
  </Modal>;
}

function Dashboard({ email, onLogout }) {
  const [projects, setProjects] = useState([]);
  const [selectedId, setSelectedId] = useState(null);
  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [modal, setModal] = useState(null);
  const [toast, setToast] = useState(null);
  const [query, setQuery] = useState('');
  const [statusFilter, setStatusFilter] = useState('all');

  const selectedProject = projects.find(p => p.projectId === selectedId);
  const filteredTasks = useMemo(() => tasks.filter(task => {
    const matchesQuery = `${task.title} ${task.description}`.toLowerCase().includes(query.toLowerCase());
    const matchesStatus = statusFilter === 'all' || String(task.status) === statusFilter;
    return matchesQuery && matchesStatus;
  }), [tasks, query, statusFilter]);

  function notify(message, type = 'success') {
    setToast({ message, type });
    setTimeout(() => setToast(null), 3000);
  }

  async function loadProjects() {
    try {
      const data = await api('/projects');
      setProjects(data);
      setSelectedId(current => data.some(p => p.projectId === current) ? current : data[0]?.projectId ?? null);
    } catch (err) { notify(err.message, 'error'); }
    finally { setLoading(false); }
  }

  async function loadTasks(projectId) {
    if (!projectId) { setTasks([]); return; }
    try { setTasks(await api(`/projects/${projectId}/tasks`)); }
    catch (err) { setTasks([]); notify(err.message, 'error'); }
  }

  useEffect(() => { loadProjects(); }, []);
  useEffect(() => { loadTasks(selectedId); }, [selectedId]);

  async function saveProject(form, id) {
    try {
      await api(id ? `/projects/${id}` : '/projects', { method: id ? 'PUT' : 'POST', body: JSON.stringify(form) });
      setModal(null); await loadProjects(); notify(id ? '專案已更新' : '專案已建立');
    } catch (err) { notify(err.message, 'error'); }
  }

  async function deleteProject() {
    if (!selectedProject || !confirm(`確定刪除「${selectedProject.name}」？專案內任務也會一併刪除。`)) return;
    try { await api(`/projects/${selectedId}`, { method: 'DELETE' }); setSelectedId(null); await loadProjects(); notify('專案已刪除'); }
    catch (err) { notify(err.message, 'error'); }
  }

  async function saveTask(form, id) {
    try {
      await api(id ? `/projects/${selectedId}/tasks/${id}` : `/projects/${selectedId}/tasks`, { method: id ? 'PUT' : 'POST', body: JSON.stringify(form) });
      setModal(null); await loadTasks(selectedId); notify(id ? '任務已更新' : '任務已新增');
    } catch (err) { notify(err.message, 'error'); }
  }

  async function deleteTask(task) {
    if (!confirm(`確定刪除任務「${task.title}」？`)) return;
    try { await api(`/projects/${selectedId}/tasks/${task.taskId}`, { method: 'DELETE' }); await loadTasks(selectedId); notify('任務已刪除'); }
    catch (err) { notify(err.message, 'error'); }
  }

  async function logout() {
    try { await api('/logout', { method: 'POST' }); onLogout(); }
    catch (err) { notify(err.message, 'error'); }
  }

  return <div className="app-shell">
    <aside className="sidebar">
      <div className="sidebar-brand"><div className="brand-mark small">TF</div><div><b>TaskFlow</b><small>COLLABORATION</small></div></div>
      <div className="sidebar-section-title"><span>你的專案</span><button className="mini-add" onClick={() => setModal({ type: 'newProject' })}>＋</button></div>
      <nav className="project-nav">
        {projects.map(project => <button key={project.projectId} className={selectedId === project.projectId ? 'active' : ''} onClick={() => setSelectedId(project.projectId)}><span className="project-dot" /> <span>{project.name}</span></button>)}
        {!loading && projects.length === 0 && <p className="sidebar-empty">尚未建立專案</p>}
      </nav>
      <div className="account-card"><div className="avatar">{email.slice(0, 1).toUpperCase()}</div><div><b>{email}</b><small>已登入</small></div><button onClick={logout} title="登出">↪</button></div>
    </aside>

    <main className="workspace">
      {!selectedProject ? <section className="welcome-empty">
        <div className="empty-illustration">＋</div><p className="eyebrow">START YOUR WORKSPACE</p><h1>建立第一個專案</h1><p>專案會成為任務與成員權限的共同容器。</p><button className="primary" onClick={() => setModal({ type: 'newProject' })}>新增專案</button>
      </section> : <>
        <header className="topbar">
          <div><p className="eyebrow">PROJECT · {selectedProject.projectId}</p><h1>{selectedProject.name}</h1><p>{selectedProject.description}</p></div>
          <div className="top-actions"><button className="secondary" onClick={() => setModal({ type: 'members' })}>成員</button><button className="secondary" onClick={() => setModal({ type: 'editProject' })}>編輯專案</button><button className="danger-outline" onClick={deleteProject}>刪除</button></div>
        </header>

        <section className="metrics">
          <article><small>全部任務</small><strong>{tasks.length}</strong></article>
          <article><small>進行中</small><strong>{tasks.filter(t => t.status === 1).length}</strong></article>
          <article><small>已完成</small><strong>{tasks.filter(t => t.status === 2).length}</strong></article>
          <article><small>高優先級</small><strong>{tasks.filter(t => t.priority === 2).length}</strong></article>
        </section>

        <section className="task-section">
          <div className="task-toolbar">
            <div><h2>任務清單</h2><p>管理目前專案的所有工作項目。</p></div>
            <div className="toolbar-controls"><input className="search" placeholder="搜尋任務…" value={query} onChange={(e) => setQuery(e.target.value)} /><select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}><option value="all">全部狀態</option><option value="0">待處理</option><option value="1">進行中</option><option value="2">已完成</option></select><button className="primary" onClick={() => setModal({ type: 'newTask' })}>＋ 新增任務</button></div>
          </div>

          <div className="task-table-wrap">
            <table className="task-table"><thead><tr><th>任務</th><th>狀態</th><th>優先級</th><th>截止日期</th><th></th></tr></thead>
              <tbody>{filteredTasks.map(task => <tr key={task.taskId}>
                <td><div className="task-title"><b>{task.title}</b><small>{task.description}</small></div></td>
                <td><span className={`badge ${statusMeta[task.status]?.className}`}>{statusMeta[task.status]?.label}</span></td>
                <td><span className={`badge ${priorityMeta[task.priority]?.className}`}>{priorityMeta[task.priority]?.label}</span></td>
                <td>{task.dueDate}</td>
                <td><div className="row-actions"><button onClick={() => setModal({ type: 'editTask', task })}>編輯</button><button className="danger-text" onClick={() => deleteTask(task)}>刪除</button></div></td>
              </tr>)}</tbody>
            </table>
            {filteredTasks.length === 0 && <div className="empty"><b>沒有符合條件的任務</b><span>新增任務，或調整目前的搜尋條件。</span></div>}
          </div>
        </section>
      </>}
    </main>

    {modal?.type === 'newProject' && <Modal title="建立新專案" onClose={() => setModal(null)}><ProjectForm onSubmit={(form) => saveProject(form)} onCancel={() => setModal(null)} submitLabel="建立專案" /></Modal>}
    {modal?.type === 'editProject' && <Modal title="編輯專案" onClose={() => setModal(null)}><ProjectForm initial={{ name: selectedProject.name, description: selectedProject.description }} onSubmit={(form) => saveProject(form, selectedId)} onCancel={() => setModal(null)} submitLabel="儲存修改" /></Modal>}
    {modal?.type === 'newTask' && <Modal title="新增任務" onClose={() => setModal(null)}><TaskForm onSubmit={(form) => saveTask(form)} onCancel={() => setModal(null)} submitLabel="新增任務" /></Modal>}
    {modal?.type === 'editTask' && <Modal title="編輯任務" onClose={() => setModal(null)}><TaskForm initial={{ title: modal.task.title, description: modal.task.description, status: modal.task.status, priority: modal.task.priority, dueDate: modal.task.dueDate }} onSubmit={(form) => saveTask(form, modal.task.taskId)} onCancel={() => setModal(null)} submitLabel="儲存修改" /></Modal>}
    {modal?.type === 'members' && <MembersPanel projectId={selectedId} onClose={() => setModal(null)} notify={notify} />}
    {toast && <div className={`toast ${toast.type}`}>{toast.message}</div>}
  </div>;
}

function App() {
  const [checking, setChecking] = useState(true);
  const [email, setEmail] = useState(null);
  useEffect(() => { api('/me').then(setEmail).catch(() => setEmail(null)).finally(() => setChecking(false)); }, []);
  if (checking) return <div className="boot-screen"><div className="brand-mark">TF</div><p>正在連接工作區…</p></div>;
  return email ? <Dashboard email={email} onLogout={() => setEmail(null)} /> : <AuthScreen onAuthenticated={setEmail} />;
}

createRoot(document.getElementById('root')).render(<React.StrictMode><App /></React.StrictMode>);
