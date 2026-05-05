import React, { useEffect, useState } from 'react';
import { getProjects, createProject, deleteProject, getAllUsers, addMember, removeMember } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

const s = {
  page: { padding: 32 },
  heading: { fontSize: 24, fontWeight: 700, color: '#1a1a2e', marginBottom: 24 },
  btn: { background: '#e94560', color: '#fff', border: 'none', padding: '10px 20px', borderRadius: 8, cursor: 'pointer', fontWeight: 600, fontSize: 14 },
  grid: { display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))', gap: 20, marginTop: 24 },
  card: { background: '#fff', borderRadius: 12, padding: 24, boxShadow: '0 2px 12px rgba(0,0,0,0.07)' },
  cardTitle: { fontSize: 17, fontWeight: 700, color: '#1a1a2e', marginBottom: 8 },
  cardDesc: { fontSize: 13, color: '#888', marginBottom: 16 },
  meta: { fontSize: 12, color: '#aaa', marginBottom: 12 },
  actions: { display: 'flex', gap: 8, flexWrap: 'wrap' },
  smBtn: { padding: '6px 12px', borderRadius: 6, border: 'none', cursor: 'pointer', fontSize: 12, fontWeight: 600 },
  overlay: { position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.4)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 100 },
  modal: { background: '#fff', borderRadius: 12, padding: 32, width: 420, boxShadow: '0 8px 32px rgba(0,0,0,0.2)' },
  input: { width: '100%', padding: '10px 14px', border: '1px solid #ddd', borderRadius: 8, fontSize: 14, marginBottom: 14 },
  label: { display: 'block', marginBottom: 6, fontSize: 13, fontWeight: 600, color: '#444' },
  modalBtns: { display: 'flex', gap: 10, justifyContent: 'flex-end', marginTop: 8 },
};

const Projects = () => {
  const { isAdmin } = useAuth();
  const navigate = useNavigate();
  const [projects, setProjects] = useState([]);
  const [users, setUsers] = useState([]);
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState({ name: '', description: '' });
  const [memberModal, setMemberModal] = useState(null); // projectId

  const load = () => getProjects().then(r => setProjects(r.data));

  useEffect(() => {
    load();
    if (isAdmin()) getAllUsers().then(r => setUsers(r.data));
  }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    await createProject(form);
    setShowModal(false);
    setForm({ name: '', description: '' });
    load();
  };

  const handleDelete = async (id) => {
    if (window.confirm('Delete this project?')) {
      await deleteProject(id);
      load();
    }
  };

  const handleAddMember = async (projectId, userId) => {
    await addMember(projectId, userId);
    load();
  };

  const handleRemoveMember = async (projectId, userId) => {
    await removeMember(projectId, userId);
    load();
  };

  return (
    <div style={s.page}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h1 style={s.heading}>Projects</h1>
        {isAdmin() && <button style={s.btn} onClick={() => setShowModal(true)}>+ New Project</button>}
      </div>

      <div style={s.grid}>
        {projects.map(p => (
          <div key={p.id} style={s.card}>
            <div style={s.cardTitle}>{p.name}</div>
            <div style={s.cardDesc}>{p.description || 'No description'}</div>
            <div style={s.meta}>
              Created by: {p.createdBy?.name} &bull; {p.taskCount} tasks &bull; {p.members?.length || 0} members
            </div>
            <div style={s.actions}>
              <button style={{ ...s.smBtn, background: '#4361ee', color: '#fff' }}
                onClick={() => navigate(`/tasks?project=${p.id}`)}>View Tasks</button>
              {isAdmin() && (
                <>
                  <button style={{ ...s.smBtn, background: '#f0f0f0', color: '#333' }}
                    onClick={() => setMemberModal(p)}>Members</button>
                  <button style={{ ...s.smBtn, background: '#ffe0e0', color: '#e94560' }}
                    onClick={() => handleDelete(p.id)}>Delete</button>
                </>
              )}
            </div>
          </div>
        ))}
      </div>

      {/* Create Project Modal */}
      {showModal && (
        <div style={s.overlay}>
          <div style={s.modal}>
            <h2 style={{ marginBottom: 20, color: '#1a1a2e' }}>New Project</h2>
            <form onSubmit={handleCreate}>
              <label style={s.label}>Name</label>
              <input style={s.input} value={form.name}
                onChange={e => setForm({ ...form, name: e.target.value })} required />
              <label style={s.label}>Description</label>
              <textarea style={{ ...s.input, height: 80, resize: 'vertical' }} value={form.description}
                onChange={e => setForm({ ...form, description: e.target.value })} />
              <div style={s.modalBtns}>
                <button type="button" style={{ ...s.smBtn, background: '#f0f0f0', color: '#333', padding: '8px 16px' }}
                  onClick={() => setShowModal(false)}>Cancel</button>
                <button type="submit" style={{ ...s.smBtn, background: '#e94560', color: '#fff', padding: '8px 16px' }}>Create</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Members Modal */}
      {memberModal && (
        <div style={s.overlay}>
          <div style={s.modal}>
            <h2 style={{ marginBottom: 16, color: '#1a1a2e' }}>Manage Members — {memberModal.name}</h2>
            <div style={{ marginBottom: 16 }}>
              <strong style={{ fontSize: 13 }}>Current Members:</strong>
              {memberModal.members?.length === 0 && <p style={{ color: '#aaa', fontSize: 13 }}>No members yet</p>}
              {memberModal.members?.map(m => (
                <div key={m.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '6px 0', borderBottom: '1px solid #f0f0f0' }}>
                  <span style={{ fontSize: 13 }}>{m.name} ({m.email})</span>
                  <button style={{ ...s.smBtn, background: '#ffe0e0', color: '#e94560' }}
                    onClick={() => handleRemoveMember(memberModal.id, m.id).then(() => {
                      setMemberModal(prev => ({ ...prev, members: prev.members.filter(x => x.id !== m.id) }));
                    })}>Remove</button>
                </div>
              ))}
            </div>
            <strong style={{ fontSize: 13 }}>Add Member:</strong>
            <div style={{ marginTop: 8 }}>
              {users.filter(u => !memberModal.members?.find(m => m.id === u.id)).map(u => (
                <div key={u.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '6px 0' }}>
                  <span style={{ fontSize: 13 }}>{u.name}</span>
                  <button style={{ ...s.smBtn, background: '#e8faf9', color: '#2ec4b6' }}
                    onClick={() => handleAddMember(memberModal.id, u.id).then(() => {
                      setMemberModal(prev => ({ ...prev, members: [...(prev.members || []), u] }));
                    })}>Add</button>
                </div>
              ))}
            </div>
            <div style={{ ...s.modalBtns, marginTop: 16 }}>
              <button style={{ ...s.smBtn, background: '#f0f0f0', color: '#333', padding: '8px 16px' }}
                onClick={() => { setMemberModal(null); load(); }}>Close</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default Projects;
