import React, {HTMLAttributes, PropsWithChildren} from 'react';
import {useRouter} from "next/router";
import {useDispatch} from "react-redux";

type ILinkProps = {
    url: string,
    query?:object,
    callBack?:()=>void
} & HTMLAttributes<HTMLDivElement>

// @ts-ignore
const Link: React.FC<PropsWithChildren<ILinkProps>> = ({children, url,query ={},callBack, ...props}: React.DetailedHTMLProps<React.AnchorHTMLAttributes<HTMLAnchorElement>, HTMLAnchorElement>) => {
    const router = useRouter();
    const click = () => {
        router.push({pathname:url,query},url);
        if(callBack){
            callBack();
        }
    };

    return (
        // @ts-ignore
        <div role={"button"} onClick={click} {...props}>
            {children}
        </div>
    );
};

export default Link;
