import { useState } from 'react'
import reactLogo from './assets/react.svg'
import viteLogo from '/vite.svg'
import './App.css'

import  MyComponentClass from './MyComponentClass.jsx'
import MySecondComponentClass from './MySecondComponentClass.jsx'
import MyFunctionComponent from './MyFunctionComponent.jsx'
import Counter from './Counter.jsx'
import Toggle from './Toggle.jsx'
import ArrayHome from './ArrayHome.jsx'
import EmailInput from './EmailInputExample.jsx'
import Login from './login.jsx'

function alertFunction(text){
    alert(text);
}

function App() {
    const [count, setCount] = useState(0)

    return(
      <>
      ciao! 
      <hr width ='80%' />
      <MyComponentClass/>
      <hr width ='80%' />
      <MySecondComponentClass/>
      <hr width ='80%' />
      
      <MyFunctionComponent updateMessage={alertFunction} name="Roberto" text="Testo passato da App.tsx">
          <h3>Sono un child di MyFunctionComponent</h3>
      </MyFunctionComponent>
      <hr width ='80%' />
        <Counter/>
        <hr width ='80%' />
      <Toggle/>
      <hr width ='80%' />
        <ArrayHome/>
        <hr width ='80%' />
        <EmailInput/>
        <hr width ='80%' />
        <Login/>
        <br/> <br/><br/> <br/><br/>

      </>
    )
}

export default App
