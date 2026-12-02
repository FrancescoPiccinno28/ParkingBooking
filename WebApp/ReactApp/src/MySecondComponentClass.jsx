import React from "react";
import  MyComponentClass from './MyComponentClass.jsx'


const n = Math.floor(Math.random()*10)+1;


class MySecondComponentClass extends React.Component {

    

    render(){
        return(
        <>
        <h1>Ciao, sono il secondo componente</h1>
        <MyComponentClass/>
        </>
        )
    }

}

export default MySecondComponentClass