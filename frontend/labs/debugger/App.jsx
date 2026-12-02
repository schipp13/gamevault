import { useState } from 'react'

export default function App() {
  const [count, setCount] = useState(0)
  function handleCountClick() {
    setCount(previous => previous + 1)
  }
  return <main><h1>GameVault debugger lab</h1><button onClick={handleCountClick}>Count: {count}</button></main>
}
