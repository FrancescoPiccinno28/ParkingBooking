import React from "react";
import { useState } from "react";

const MyFunctionComponent = (props) => {

    const [count, setCount] = useState(0);


    console.log(props); // Questo mostrerà l'intero oggetto delle props
    const n = Math.floor(Math.random() * 10) + 1;


    return (
        <>
            <HeadLine number={n} name={props.name}/>
            <button onClick={() => props.updateMessage(props.text)}>Click me!</button>
            {props.children}
            <button onClick={()=>setCount(count+1)}>Cliccato {count} volte</button>
        </>
    );
};

const HeadLine = ({ number,name }) => <h1>Ciao {name}, Function component {number} !!!</h1>;

export default MyFunctionComponent;