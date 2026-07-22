import { useState } from 'react'
import { API_URL } from '../config.js'

export default function ResumeMatch() {
  const [resumeText, setResumeText] = useState('')
  const [jdText, setJdText] = useState('')
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const runMatch = async () => {
    if (!resumeText.trim() || !jdText.trim()) {
      setError('Paste both your resume text and the job description first.')
      return
    }
    setError('')
    setLoading(true)
    try {
      const res = await fetch(`${API_URL}/resume-match`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ resumeText, jobDescription: jdText }),
      })
      if (!res.ok) throw new Error('backend not reachable')
      const data = await res.json()
      setResult(data)
    } catch (e) {
      setError('Could not reach the backend. Make sure Spring Boot is running on :8080.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div>
      <div className="page-eyebrow">/ placement-tools / resume-match</div>
      <h1 className="page-title">Resume ↔ Job Description Match</h1>
      <p className="page-subtitle">
        Hand-written TF-IDF + cosine similarity engine (no external ML API) — scores your resume
        against a job description and surfaces missing keywords.
      </p>

      <div className="match-grid">
        <div className="panel" style={{padding:16}}>
          <div style={{fontFamily:'var(--font-mono)', fontSize:12, color:'var(--text-muted)', marginBottom:8}}>YOUR_RESUME.txt</div>
          <textarea
            className="match-textarea"
            placeholder="Paste your resume text here…"
            value={resumeText}
            onChange={e => setResumeText(e.target.value)}
          />
        </div>
        <div className="panel" style={{padding:16}}>
          <div style={{fontFamily:'var(--font-mono)', fontSize:12, color:'var(--text-muted)', marginBottom:8}}>JOB_DESCRIPTION.txt</div>
          <textarea
            className="match-textarea"
            placeholder="Paste the job description here…"
            value={jdText}
            onChange={e => setJdText(e.target.value)}
          />
        </div>
      </div>

      <div style={{marginTop:16, display:'flex', alignItems:'center', gap:12}}>
        <button className="btn btn-primary" onClick={runMatch} disabled={loading}>
          {loading ? 'Scoring…' : '⚡ Calculate Match Score'}
        </button>
        {error && <span style={{color:'var(--accent-red)', fontSize:13}}>{error}</span>}
      </div>

      {result && (
        <div className="panel" style={{marginTop:24, padding:20}}>
          <div className="score-ring-wrap" style={{marginBottom:20}}>
            <div className="score-number">{result.matchScore}%</div>
            <div>
              <div style={{fontWeight:600, marginBottom:4}}>Match Score</div>
              <div style={{color:'var(--text-muted)', fontSize:13}}>
                Cosine similarity between your resume and the job description's weighted term vectors.
              </div>
            </div>
          </div>

          <div style={{display:'grid', gridTemplateColumns:'1fr 1fr', gap:24}}>
            <div>
              <div style={{fontFamily:'var(--font-mono)', fontSize:12, color:'var(--accent-red)', marginBottom:8}}>MISSING KEYWORDS</div>
              {result.missingKeywords.length === 0
                ? <span style={{color:'var(--text-faint)', fontSize:13}}>None — strong coverage.</span>
                : result.missingKeywords.map((k, i) => <span key={i} className="keyword-chip missing">{k}</span>)}
            </div>
            <div>
              <div style={{fontFamily:'var(--font-mono)', fontSize:12, color:'var(--accent-live)', marginBottom:8}}>MATCHED KEYWORDS</div>
              {result.matchedKeywords.length === 0
                ? <span style={{color:'var(--text-faint)', fontSize:13}}>No overlap found.</span>
                : result.matchedKeywords.map((k, i) => <span key={i} className="keyword-chip matched">{k}</span>)}
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
