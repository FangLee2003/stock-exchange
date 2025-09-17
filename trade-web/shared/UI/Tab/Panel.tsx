import React, {HTMLAttributes, memo} from 'react';
import {useTabContext} from "@/UI/Tab/ReactTab";

const TabPanel: React.FC<HTMLAttributes<HTMLButtonElement> & { item: any, children?: JSX.Element }> = ({
                                                                                                           children,
                                                                                                           title = "", item,
                                                                                                           ...props
                                                                                                       }) => {
    const {data} = useTabContext();
    return (
        <React.Fragment>
            {(data.id === item.id && children) ? children : null}
        </React.Fragment>
    );
};

// export default memo(TabPanel,(prevProps, nextProps)=>{
//     return prevProps.item.id ===nextProps.item.id
// });

export default TabPanel
