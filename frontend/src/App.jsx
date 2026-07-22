import { HashRouter, Routes, Route } from 'react-router-dom'
import Sidebar from './components/Sidebar.jsx'
import Courses from './pages/Courses.jsx'
import Interview from './pages/Interview.jsx'
import ResumeMatch from './pages/ResumeMatch.jsx'

export default function App() {
  return (
    <HashRouter>
      <div className="app-shell">
        <Sidebar />
        <main className="main-content">
          <Routes>
            <Route path="/" element={<Courses />} />
            <Route path="/interview" element={<Interview />} />
            <Route path="/resume-match" element={<ResumeMatch />} />
          </Routes>
        </main>
      </div>
    </HashRouter>
  )
}
