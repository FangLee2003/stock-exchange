import React, {HTMLAttributes} from 'react';
import {useTabContext} from "@/UI/Tab/ReactTab";

const TabTitle: React.FC<HTMLAttributes<HTMLButtonElement> & { title: string, item: any, classNameActive?: string }> = ({
                                                                                                                            children,
                                                                                                                            title = "", item,
                                                                                                                            classNameActive = "",
                                                                                                                            className = "",
                                                                                                                            ...props
                                                                                                                        }) => {
    const {handleChange, data} = useTabContext();
    const handleClick = () => {
        handleChange(item);
    }
    return (
        <React.Fragment>
            <button {...props} onClick={handleClick}
                    className={`${className} ${(item.id === data.id) ? classNameActive : ''}`}>
                {title}
            </button>
        </React.Fragment>
    );
};

export default TabTitle;
