import React from "react";

const n = Math.floor(Math.random()*10)+1;


class MyComponentClass extends React.Component {

    func(){
        alert("Hai cliccato l\'immagine");
    }

    render(){

        const pic = {
            title: 'immagine randomica',
            url: 'https://picsum.photos/200?rand='+Math.random()
        }



        return  (
            <>
                <h1>Hello World! {n}</h1>
                <img src={pic.url} title={pic.title} onClick={this.func}/>
            </>
            
        )
    }

}

export default MyComponentClass