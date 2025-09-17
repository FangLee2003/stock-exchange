import React from 'react';
import useScreen from "@/hooks/useScreen";
import {ReactFCWithChildren} from "@/types";
import dynamic from "next/dynamic";

const IsMobile: ReactFCWithChildren<any> = ({children}) => {
    const {isTable} = useScreen();

    return (
        <React.Fragment>
            {isTable && children}
        </React.Fragment>
    );
};
export default dynamic(() => Promise.resolve(IsMobile), {
    ssr: false
})