import React, { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { getTasks, getMyTasks, getProjects, createTask, updateTaskStatus, deleteTask, getAllUsers } from '../services/api';
import { useAuth } from '../context/AuthContext';

const STATUS_COLORS = { TODO: '#6c757d', IN_PROGRESS: '#f77f00', DONE: '#2ec4b6' };
const STATUS_BG = { TODO: '#f8f9fa', IN_PROGRESS: '#fff4e6', DONE: '#e8faf9' };

const s = {
  page: { padding: 32 },
  heading: { fontSize: 24, fontWeight: 700, color: '#1a1a2e', marginBottom: 24 },
  btn: { background: '#e94560', color: '#fff', border: 'none', padding: '10px 20px', borderRadius: 8, cursor: 'pointer', fontWeight: 600, fontSize: 14 },
  table: { width: '100%', borderCollapse: 'collapse', background: '#fff', borderRadius: 12, overflow: 'hidden', boxShadow: '0 2px 12px rgba(0,0,0,0.07)' },
  th: { padding: '14px 16px', textAlign: 'left', fontSize: 12, fontWeight: 700, color: '#888', background: '#fafafa', borderBottom: '1px solid #f0f0f0', textTransform: 'uppercase' },
  td: { padding: '14px 16px', fontSize: 14, color: '#333', borderBottom: '1px solid #f8f8f8' },
  badge: { padding: '3px 10px', borderRadius: 20, fontSize: 11, fontWeight: 700 },
  overlay: { position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.4)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 100 },
  modal: { background: '#fff', borderRadius: 12, padding: 32, width: 440, boxShadow: '0 8px 32px rgba(0,0,0,0.2)' },
  input: { width: '100%', padding: '10px 14px', border: '1px solid #ddd', borderRadius: 8, fontSize: 14, marginBottom: 14 },
  label: { display: 'block', marginBottom: 6, fontSize: 13, fontWeight: 600, color: '#444' },
  select: { width: '100%', padding: '10px 14px', border: '1px solid #ddd', borderRadius: 8, fontSize: 14, marginBottom: 14 },
  smBtn: { padding: '5px 10px', borderRadius: 6, border: 'none', cursor: 'pointer', fontSize: 12, fontWeight: 600 },
};

const Tasks = () => {
  const { isAdmin } = useAuth();
  const [searchParams] = useSearchParams();
  const projectFilter = searchParams.get('project');

  const [tasks, setTasks] = useState([]);
  const [projects, setProjects] = useState([]);
  const [users, setUsers] = useState([]);
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState({ title: '', description: '', status: 'TODO', dueDate: '', projectId: '', assignedToId: '' });

  const load = async () => {
    try {
      if (projectFilter) {
        // Viewing a specific project's tasks
        const r = await getTasks(projectFilter);
        setTasks(r.data);
      } else if (isAdmin()) {
        // Admin with no filter: load tasks from ALL projects
        const projectsRes = await getProjects();
        const allProjects = projectsRes.data;
        if (allProjects.length === 0) { setTasks([]); return; }
        const results = await Promise.all(allProjects.map(p => getTasks(p.id)));
        const all = results.flatMap(r => r.data);
        // deduplicate by id
        const unique = Array.from(new Map(all.map(t => [t.id, t])).values());
        setTasks(unique);
      } else {
        // Member: only tasks assigned to them
        const r = await getMyTasks();
        setTasks(r.data);
      }
    } catch (err) {
      console.error('Failed to load tasks', err);
    }
  };

  useEffect(() => {
    load();
    getProjects().then(r => setProjects(r.data)).catch(() => {});
    if (isAdmin()) getAllUsers().then(r => setUsers(r.data)).catch(() => {});
  }, [projectFilter]);

  const handleCreate = async (e) => {
    e.preventDefault();
    await createTask({
      ...form,
      projectId: Number(form.projectId),
      assignedToId: form.assignedToId ? Number(form.assignedToId) : null,
    });
    setShowModal(false);
    setForm({ title: '', description: '', status: 'TODO', dueDate: '', projectId: '', assignedToId: '' });
    load();
  };

  const handleStatusChange = async (id, status) => {
    await updateTaskStatus(id, status);
    load();
  };

  const handleDelete = async (id) => {
    if (window.confirm('Delete this task?')) {
      await deleteTask(id);
      load();
    }
  };

  return (
    <div style={s.page}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 24 }}>
        <h1 style={s.heading}>{projectFilter ? 'Project Tasks' : isAdmin() ? 'All Tasks' : 'My Tasks'}</h1>
        {isAdmin() && <button style={s.btn} onClick={() => setShowModal(true)}>+ New Task</button>}
      </div>

      <table style={s.table}>
        <thead>
          <tr>
            <th style={s.th}>Title</th>
            <th style={s.th}>Project</th>
            <th style={s.th}>Assigned To</th>
            <th style={s.th}>Status</th>
            <th style={s.th}>Due Date</th>
            <th style={s.th}>Actions</th>
          </tr>
        </thead>
        <tbody>
          {tasks.length === 0 && (
            <tr><td colSpan={6} style={{ ...s.td, textAlign: 'center', color: '#aaa' }}>No tasks found</td></tr>
          )}
          {tasks.map(t => (
            <tr key={t.id}>
              <td style={s.td}><strong>{t.title}</strong><br /><span style={{ color: '#aaa', fontSize: 12 }}>{t.description}</span></td>
              <td style={s.td}>{t.projectName}</td>
              <td style={s.td}>{t.assignedTo?.name || '—'}</td>
              <td style={s.td}>
                <span style={{ ...s.badge, background: STATUS_BG[t.status], color: STATUS_COLORS[t.status] }}>
                  {t.status}
                </span>
              </td>
              <td style={s.td}>{t.dueDate || '—'}</td>
              <td style={s.td}>
                <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                  {['TODO', 'IN_PROGRESS', 'DONE'].filter(st => st !== t.status).map(st => (
                    <button key={st} style={{ ...s.smBtn, background: STATUS_BG[st], color: STATUS_COLORS[st] }}
                      onClick={() => handleStatusChange(t.id, st)}>{st.replace('_', ' ')}</button>
                  ))}
                  {isAdmin() && (
                    <button style={{ ...s.smBtn, background: '#ffe0e0', color: '#e94560' }}
                      onClick={() => handleDelete(t.id)}>Delete</button>
                  )}
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {showModal && (
        <div style={s.overlay}>
          <div style={s.modal}>
            <h2 style={{ marginBottom: 20, color: '#1a1a2e' }}>New Task</h2>
            <form onSubmit={handleCreate}>
              <label style={s.label}>Title</label>
              <input style={s.input} value={form.title}
                onChange={e => setForm({ ...form, title: e.target.value })} required />
              <label style={s.label}>Description</label>
              <textarea style={{ ...s.input, height: 70, resize: 'vertical' }} value={form.description}
                onChange={e => setForm({ ...form, description: e.target.value })} />
              <label style={s.label}>Project</label>
              <select style={s.select} value={form.projectId}
                onChange={e => setForm({ ...form, projectId: e.target.value })} required>
                <option value="">Select project</option>
                {projects.map(p => <option key={p.id} value={p.id}>{p.name}</option>)}
              </select>
              <label style={s.label}>Assign To</label>
              <select style={s.select} value={form.assignedToId}
                onChange={e => setForm({ ...form, assignedToId: e.target.value })}>
                <option value="">Unassigned</option>
                {users.map(u => <option key={u.id} value={u.id}>{u.name}</option>)}
              </select>
              <label style={s.label}>Status</label>
              <select style={s.select} value={form.status}
                onChange={e => setForm({ ...form, status: e.target.value })}>
                <option value="TODO">TODO</option>
                <option value="IN_PROGRESS">IN PROGRESS</option>
                <option value="DONE">DONE</option>
              </select>
              <label style={s.label}>Due Date</label>
              <input style={s.input} type="date" value={form.dueDate}
                onChange={e => setForm({ ...form, dueDate: e.target.value })} />
              <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end' }}>
                <button type="button" style={{ ...s.smBtn, background: '#f0f0f0', color: '#333', padding: '8px 16px' }}
                  onClick={() => setShowModal(false)}>Cancel</button>
                <button type="submit" style={{ ...s.smBtn, background: '#e94560', color: '#fff', padding: '8px 16px' }}>Create</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default Tasks;
