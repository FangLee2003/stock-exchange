import React, {forwardRef, useEffect, useImperativeHandle, useState} from 'react';
import useService from "@/hooks/useService";
import useFormService from "@/hooks/useFormService";
import {TypeProfileTab} from "@/types/enums";

function ProfileTabs({
                         tab_titles,
                         children
                     }: { tab_titles: Array<{ id: string, key: string }>, children: React.ReactNode[] },ref:any) {
    const [active, setActive] = useState(tab_titles[0].id);
    const {t} = useService();
    const {setValue, clearErrors,values} = useFormService();
    const activeTab = (item:any) => {
        setActive(item.id);
        setValue(TypeProfileTab.NAME, item.id);
        clearErrors();
    };
    useImperativeHandle(ref,()=>({
        activeTab,
        active
    }))
    return (
        <div>
            <div className="mb-4">
                <ul className="flex flex-shrink text-sm font-medium text-center text-gray-500 dark:text-gray-400">
                    {tab_titles?.map((item:any, index:number) =>
                        <li key={index} className="mr-2">
                            <button
                                type={"button"}
                                onClick={() => activeTab(item)}
                                className={`inline-block p-2 ${active === item.id ? "text-white bg-primary active" : "text-neutral-500"} rounded shadow`}
                                aria-current="page"
                            >
                                <i className="bi bi-person"></i> {t(item.key)}
                            </button>
                        </li>
                    )}
                </ul>
            </div>
            <div id="myTabContent">
                {tab_titles.map((item:any, index:number) => {
                    return (
                        <React.Fragment key={index}>
                            {children &&
                                <div
                                    key={index}
                                    className={`${active === item.id ? "" : "hidden"} p-2 rounded-lg"`}
                                    id={`${item.id}-tab`}
                                    role="tabpanel"
                                    aria-labelledby={`${item.id}-tab`}
                                >
                                    <div className="text-sm text-gray-500 dark:text-gray-400">
                                        {children[index]}
                                    </div>
                                </div>
                            }
                        </React.Fragment>
                    )
                })}
            </div>
        </div>
    );
};

export default forwardRef(ProfileTabs);
