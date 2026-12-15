import { useState } from 'react'
import { LogOut } from 'lucide-react'
import { useAuth } from '../contexts/AuthContext'

const orders = [
  { id: 'PO-1048', product: 'Gear Housing A', progress: 82, due: 'Dec 18', status: 'On track' },
  { id: 'PO-1049', product: 'Drive Shaft B', progress: 64, due: 'Dec 19', status: 'Attention' },
  { id: 'PO-1051', product: 'Valve Body C', progress: 91, due: 'Dec 20', status: 'On track' },
]

const machines = [
  { name: 'CNC-01', state: 'Running', metric: '94%' },
  { name: 'CNC-04', state: 'Setup', metric: '78%' },
  { name: 'Press-02', state: 'Running', metric: '89%' },
]

export default function DashboardPage() {
  const [period, setPeriod] = useState('Today')
  const { session, logout } = useAuth()
  const displayName = session?.user?.fullName || 'User'
  const initials = displayName.split(' ').map((part) => part[0]).join('').slice(0, 2).toUpperCase()
  const role = session?.user?.role
  const navigation = [
    { label: 'Overview', icon: '⌂', roles: ['ADMIN', 'PLANNER', 'SUPERVISOR', 'INSPECTOR'] },
    { label: 'Orders', icon: '▦', roles: ['ADMIN', 'PLANNER'] },
    { label: 'Production', icon: '⚙', roles: ['ADMIN', 'PLANNER', 'SUPERVISOR'] },
    { label: 'Quality', icon: '✓', roles: ['ADMIN', 'INSPECTOR'] },
    { label: 'Dispatch', icon: '↗', roles: ['ADMIN', 'PLANNER'] },
  ].filter((item) => item.roles.includes(role))

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand"><span className="brand-mark">M</span><span>Manuflow</span></div>
        <nav aria-label="Primary navigation">
          {navigation.map((item, index) => (
            <button key={item.label} className={`nav-item ${index === 0 ? 'active' : ''}`}>
              <span>{item.icon}</span> {item.label}
            </button>
          ))}
        </nav>
        <div className="user">
          <span className="avatar">{initials}</span>
          <div><strong>{displayName}</strong><small>{session?.user?.role || 'Staff'}</small></div>
          <button className="logout-button" type="button" onClick={logout} aria-label="Sign out" title="Sign out"><LogOut size={17} /></button>
        </div>
      </aside>

      <main className="main">
        <header className="topbar">
          <div><p className="eyebrow">Production control</p><h1>Operations overview</h1></div>
          <div className="period" aria-label="Reporting period">
            {['Today', 'Week', 'Month'].map((item) => (
              <button key={item} className={period === item ? 'selected' : ''} onClick={() => setPeriod(item)}>{item}</button>
            ))}
          </div>
        </header>

        <section className="metrics" aria-label="Key metrics">
          <article><p>Orders completed</p><strong>24</strong><span className="good">+12% vs last period</span></article>
          <article><p>Accepted output</p><strong>8,742</strong><span>units</span></article>
          <article><p>Reject rate</p><strong>1.8%</strong><span className="good">-0.4 points</span></article>
          <article><p>Overall OEE</p><strong>87%</strong><span className="good">Above 85% target</span></article>
        </section>

        <section className="content-grid">
          <article className="panel orders-panel">
            <div className="panel-header"><div><p className="eyebrow">Production plan</p><h2>Active orders</h2></div><button className="text-button">View all</button></div>
            <div className="table">
              <div className="table-head"><span>Order</span><span>Progress</span><span>Due</span><span>Status</span></div>
              {orders.map((order) => (
                <div className="table-row" key={order.id}>
                  <div><strong>{order.id}</strong><small>{order.product}</small></div>
                  <div className="progress-cell"><div className="progress-track"><span style={{ width: `${order.progress}%` }} /></div><b>{order.progress}%</b></div>
                  <span>{order.due}</span>
                  <span className={`status ${order.status === 'Attention' ? 'attention' : ''}`}>{order.status}</span>
                </div>
              ))}
            </div>
          </article>

          <article className="panel machine-panel">
            <div className="panel-header"><div><p className="eyebrow">Shop floor</p><h2>Machines</h2></div><button className="icon-button" aria-label="Open machines">↗</button></div>
            <div className="machine-list">
              {machines.map((machine) => (
                <div className="machine" key={machine.name}>
                  <div className="machine-state"><span className={machine.state === 'Running' ? 'live' : 'setup'} /><div><strong>{machine.name}</strong><small>{machine.state}</small></div></div>
                  <b>{machine.metric}</b>
                </div>
              ))}
            </div>
          </article>
        </section>
      </main>
    </div>
  )
}
