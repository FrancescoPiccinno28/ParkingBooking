import React, {useState} from 'react'

export default function Login(){

    const[formState,setFormState]=useState({})

    const handleChange = ({target}) =>{
        const {name, value} = target;
        setFormState((prev)=>({
                ...prev, [name]:value        
            })
        )
    }

    const loginFunction = () => {
        console.log('username: '+formState.username);
        console.log('password: '+formState.password);
    }

    return(
        <>
            <form>
                Username: <input type='text' name='username' onChange={handleChange} value={formState.username || ''}></input>
                Password: <input type='password' name='password' onChange={handleChange} value={formState.password || ''}></input>
            </form>
            <button onClick={loginFunction}>Login</button>
        </>
    )
}