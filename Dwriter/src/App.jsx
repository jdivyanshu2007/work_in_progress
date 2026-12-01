import { useState } from 'react'
import heroImg from './assets/hero.png'
import reactLogo from './assets/react.svg'
import viteLogo from './assets/vite.svg'
import './App.css'

function App() {
  const [input, setInput] = useState()
  const [Response, setResponse] = useState("Enter Email To Get Response.")
  async function handleSubmit(){
    try{
      const response = await fetch("http://localhost:8080/api/email/generate",{
        method:"POST",
        headers:{
          "Content-Type":"application/json"
        },
        body:JSON.stringify({
          "emailContent":input
        })
      })
      const data = await response.text();
      setResponse(data);

    }catch(error){
      const data = "something went wrong"
      console.log(error)
      setResponse(data);
    }
  }
  return (
    <>
      <h1>DWritter</h1>
      <input type="text" placeholder="Enter your text here..." value = {input} onChange={(e) => {setInput(e.target.value)}} className = "input-field"/>
      <button onClick = {handleSubmit}>Submit</button>
      <h1>{Response}</h1>
    </>
    
  )
}

export default App
