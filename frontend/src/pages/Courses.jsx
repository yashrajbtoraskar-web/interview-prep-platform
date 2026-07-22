import { useEffect, useState } from 'react'
import { API_URL } from '../config.js'

const SAMPLE_COURSES = [
  { id: 1, title: 'Arrays & Two Pointers', category: 'Data Structures', difficulty: 'Beginner', description: 'Sliding window, prefix sums, and two-pointer patterns that show up in ~30% of interview rounds.', lessonCount: 8, progressPercent: 0 },
  { id: 2, title: 'Trees & Graphs', category: 'Data Structures', difficulty: 'Intermediate', description: 'DFS/BFS traversal, topological sort, union-find — the backbone of most "hard" interview questions.', lessonCount: 10, progressPercent: 0 },
  { id: 3, title: 'Dynamic Programming', category: 'Algorithms', difficulty: 'Advanced', description: 'From 1D DP to knapsack variants, with a framework for spotting DP problems under pressure.', lessonCount: 12, progressPercent: 0 },
  { id: 4, title: 'System Design Basics', category: 'System Design', difficulty: 'Intermediate', description: 'Load balancers, caching, database sharding — how to structure a 45-minute design round.', lessonCount: 6, progressPercent: 0 },
  { id: 5, title: 'Behavioral & STAR Method', category: 'Behavioral', difficulty: 'Beginner', description: 'Structuring answers to "tell me about a time..." questions using real project stories.', lessonCount: 5, progressPercent: 0 },
]

export default function Courses() {
  const [courses, setCourses] = useState(SAMPLE_COURSES)
  const [usingBackend, setUsingBackend] = useState(false)

  useEffect(() => {
    fetch(`${API_URL}/courses`)
      .then(res => { if (!res.ok) throw new Error('backend not reachable'); return res.json() })
      .then(data => { if (Array.isArray(data) && data.length) { setCourses(data); setUsingBackend(true) } })
      .catch(() => { /* keep sample data — backend not running yet */ })
  }, [])

  return (
    <div>
      <div className="page-eyebrow">/ practice / courses</div>
      <h1 className="page-title">Course Library</h1>
      <p className="page-subtitle">
        Structured tracks by topic. {usingBackend ? 'Live from your Spring Boot + MySQL backend.' : 'Showing sample data — start the backend to see live progress tracking.'}
      </p>

      <div className="course-grid">
        {courses.map(c => (
          <div className="course-card" key={c.id}>
            <span className={`tag difficulty-${c.difficulty}`}>{c.difficulty}</span>
            <h3 className="course-title">{c.title}</h3>
            <p className="course-desc">{c.description}</p>
            <div style={{display:'flex', justifyContent:'space-between', fontFamily:'var(--font-mono)', fontSize:'11px', color:'var(--text-faint)', marginBottom:6}}>
              <span>{c.category}</span>
              <span>{c.lessonCount} lessons</span>
            </div>
            <div className="progress-track">
              <div className="progress-fill" style={{width: `${c.progressPercent}%`}} />
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}
