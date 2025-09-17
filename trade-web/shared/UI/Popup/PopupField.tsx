import React, {HTMLAttributes} from 'react';
import useFormService from "@/hooks/useFormService";
import {ReactEvent, ReactFCWithChildren} from "src/types";
import {isEmpty} from "@firebase/util";

export type IPopupFieldProps = {
    id: string | any,
    children: JSX.Element | JSX.Element[] | any,
    callBeforePopup?: () => Promise<any> | any
} & HTMLAttributes<HTMLDivElement>

const PopupField: ReactFCWithChildren<IPopupFieldProps> = ({id, children, callBeforePopup, ...props}) => {
    const {setValue, values} = useFormService();
    const handleClick = async (e: ReactEvent) => {
        if (callBeforePopup) {
            await callBeforePopup();
        }
        if(!isEmpty(values["isOpen"])){
            setValue("isOpen", []);
        }else{
            if(id !=='requestIb'){
                setValue("isOpen", [id]);
            }
        }
    };
    const leave = (e: ReactEvent) => {
        setValue("isOpen", []);
    };
    return (
        <div>
            <a role={"button"} id={id}>
                <div onClick={handleClick}>
                    {children[0] ?? children[0]}
                </div>
                {
                    values.isOpen.includes(id) && <div onMouseLeave={leave} onClick={leave} {...props} >
                        {children[1]}
                    </div>
                }
            </a>
        </div>
    );
};

export default PopupField;
