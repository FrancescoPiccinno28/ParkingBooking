import React,{useState} from 'react'

function ArrayHome(){

    const staticItems = ['item1','item2','item3']

    const [items, setItems]= useState([])

    const clickHandler= ({target}) => {
        setItems(prev => [target.value, ...prev])
    }

    return(
        <>
            {staticItems.map((item) =>  <button value={item} key={item} onClick={clickHandler}>{item}</button>)}
            <ul>
                {
                    items.map((item,index) => <li key={index}>{item}</li>)
                }
            </ul>
        </>
    )

}
export default ArrayHome