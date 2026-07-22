import { NavLink } from 'react-router-dom'

export default function Sidebar() {
  return (
    <aside className="sidebar">
      <div className="brand">
        <span className="dot">●</span> CodePair
      </div>

      <div className="nav-section-label">Practice</div>
      <NavLink to="/" end className={({isActive}) => `nav-item ${isActive ? 'active' : ''}`}>
        <span className="icon">◆</span> Courses
      </NavLink>
      <NavLink to="/interview" className={({isActive}) => `nav-item ${isActive ? 'active' : ''}`}>
        <span className="icon">◆</span> Live Interview
      </NavLink>

      <div className="nav-section-label">Placement Tools</div>
      <NavLink to="/resume-match" className={({isActive}) => `nav-item ${isActive ? 'active' : ''}`}>
        <span className="icon">◆</span> Resume ↔ JD Match
      </NavLink>
    </aside>
  )
}
