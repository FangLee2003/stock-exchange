import React, {createContext, useContext, useState} from "react";
import {ReactFCWithChildren} from "@/types";
import {ITabContext, ITabProps} from "@/types/ITab";

const TabContext = createContext<any>(null);
export const useTabContext = () => useContext<ITabContext<{ id: string}>>(TabContext);
const ReactTab: ReactFCWithChildren<ITabProps> = ({children, initial = {}}) => {
    const [value, setData] = useState(initial);
    const handleChange = (item: any) => {
        setData(item);
    }
    return (
        <TabContext.Provider value={{data: value, setData, handleChange}}>
            {children}
        </TabContext.Provider>
    )
};

export default ReactTab;
