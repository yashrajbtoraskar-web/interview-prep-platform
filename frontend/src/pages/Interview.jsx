import { useEffect, useRef, useState } from 'react'
import Editor from '@monaco-editor/react'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { WS_URL } from '../config.js'

const DEFAULT_CODE = `// Two Sum
// Given an array of integers, return indices of the two numbers
// that add up to a specific target.

public static int[] solve(int[] nums, int target) {
    // TODO: implement
    return new int[]{};
}
`

export default function Interview() {
  const [roomId] = useState('demo-room')
  const [role, setRole] = useState('candidate') // 'candidate' | 'interviewer'
  const [connected, setConnected] = useState(false)
  const [code, setCode] = useState(DEFAULT_CODE)
  const [output, setOutput] = useState('Run your code to see results here.')
  const [comments, setComments] = useState([])
  const [commentDraft, setCommentDraft] = useState('')

  const clientRef = useRef(null)
  const isRemoteUpdate = useRef(false)

  useEffect(() => {
    const client = new Client({
      webSocketFactory: () => new SockJS(WS_URL),
      reconnectDelay: 3000,
      onConnect: () => {
        setConnected(true)
        client.subscribe(`/topic/interview/${roomId}`, (message) => {
          const payload = JSON.parse(message.body)
          if (payload.type === 'CODE_UPDATE') {
            isRemoteUpdate.current = true
            setCode(payload.content)
          } else if (payload.type === 'COMMENT') {
            setComments(prev => [...prev, payload])
          } else if (payload.type === 'RUN_RESULT') {
            setOutput(payload.content)
          }
        })
      },
      onDisconnect: () => setConnected(false),
      onStompError: () => setConnected(false),
    })
    client.activate()
    clientRef.current = client
    return () => client.deactivate()
  }, [roomId])

  const handleCodeChange = (value) => {
    setCode(value)
    if (isRemoteUpdate.current) { isRemoteUpdate.current = false; return }
    clientRef.current?.publish({
      destination: `/app/interview/${roomId}/code`,
      body: JSON.stringify({ sender: role, type: 'CODE_UPDATE', content: value }),
    })
  }

  const runCode = () => {
    setOutput('Running...')
    clientRef.current?.publish({
      destination: `/app/interview/${roomId}/run`,
      body: JSON.stringify({ sender: role, type: 'RUN', content: code }),
    })
  }

  const sendComment = () => {
    if (!commentDraft.trim()) return
    clientRef.current?.publish({
      destination: `/app/interview/${roomId}/comment`,
      body: JSON.stringify({ sender: role, type: 'COMMENT', content: commentDraft }),
    })
    setCommentDraft('')
  }

  return (
    <div>
      <div className="page-eyebrow">/ practice / live-interview</div>
      <div style={{display:'flex', justifyContent:'space-between', alignItems:'flex-start'}}>
        <div>
          <h1 className="page-title">Live Mock Interview</h1>
          <p className="page-subtitle">
            Open this page in two browser tabs — one as Interviewer, one as Candidate — and watch code sync live.
          </p>
        </div>
        <div style={{display:'flex', gap:10, alignItems:'center'}}>
          <span className="role-pill">
            <span className="live-dot" style={{marginRight:6, opacity: connected ? 1 : 0.25}} />
            {connected ? 'Connected' : 'Connecting…'}
          </span>
          <select
            value={role}
            onChange={e => setRole(e.target.value)}
            className="btn"
            style={{cursor:'pointer'}}
          >
            <option value="candidate">Candidate</option>
            <option value="interviewer">Interviewer</option>
          </select>
        </div>
      </div>

      <div className="interview-layout">
        <div className="panel problem-panel">
          <h3>Two Sum</h3>
          <p>
            Given an array <code>nums</code> and an integer <code>target</code>, return the indices
            of the two numbers that add up to <code>target</code>. Assume exactly one solution exists.
          </p>
          <p><strong>Example:</strong><br/>
            Input: <code>nums=[2,7,11,15], target=9</code><br/>
            Output: <code>[0,1]</code>
          </p>
          <p style={{marginTop:16}}>
            <strong>Comments</strong>
          </p>
          <div style={{display:'flex', flexDirection:'column', gap:8, marginBottom:10}}>
            {comments.length === 0 && <span style={{color:'var(--text-faint)'}}>No comments yet.</span>}
            {comments.map((c, i) => (
              <div key={i} style={{background:'var(--bg-panel-raised)', padding:'8px 10px', borderRadius:6, fontSize:12.5}}>
                <strong style={{color:'var(--accent-violet)'}}>{c.sender}:</strong> {c.content}
              </div>
            ))}
          </div>
          <div style={{display:'flex', gap:6}}>
            <input
              value={commentDraft}
              onChange={e => setCommentDraft(e.target.value)}
              onKeyDown={e => e.key === 'Enter' && sendComment()}
              placeholder="Leave inline feedback…"
              style={{flex:1, background:'var(--bg-inset)', border:'1px solid var(--line)', borderRadius:5, color:'var(--text-primary)', padding:'7px 9px', fontSize:12.5}}
            />
            <button className="btn" onClick={sendComment}>Send</button>
          </div>
        </div>

        <div className="panel editor-wrap">
          <div className="panel-header">
            <div className="traffic-lights"><span className="r"/><span className="y"/><span className="g"/></div>
            <span>Solution.java — room: {roomId}</span>
            <span>{role}</span>
          </div>
          <div className="editor-body">
            <Editor
              height="100%"
              defaultLanguage="java"
              theme="vs-dark"
              value={code}
              onChange={handleCodeChange}
              options={{ fontSize: 13.5, fontFamily: 'JetBrains Mono', minimap: { enabled: false } }}
            />
          </div>
          <div className="run-bar">
            <span style={{fontFamily:'var(--font-mono)', fontSize:12, color:'var(--text-faint)'}}>
              Ctrl+Enter to run (demo sandbox)
            </span>
            <button className="btn btn-primary" onClick={runCode}>▶ Run Code</button>
          </div>
          <div className="output-box">{output}</div>
        </div>
      </div>
    </div>
  )
}
