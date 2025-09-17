import React, {useState} from 'react';
import {ReactFCWithChildren} from "@/types";

const ShowBox:ReactFCWithChildren<{title:any,isShow?:boolean}> = ({children,title,isShow=false}) => {
    const [show,setShow] = useState(isShow);
    const open = ()=>{
        setShow((prev:boolean)=>!prev);
    };
    return (
        <React.Fragment>
            <div className={"w-full flex space-x-2 hover:text-primary cursor-pointer"} onClick={open}>
                {title && title}
                <i className={`bi ${show ?"bi-caret-right":"bi-caret-down"}`}></i>
            </div>
            {show && children}
        </React.Fragment>
    );
};

export default ShowBox;