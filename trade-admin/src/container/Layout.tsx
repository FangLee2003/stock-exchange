import React, {useMemo} from 'react';
import {ReactFCWithChildren} from "src/utils/types";
import SideBar from "@/container/SideBar";
import Header from "@/container/Header";
import useService from "@/hooks/useService";
import get from "lodash.get";
import {snakeToCamel} from "@/utils/help";

const Layout: ReactFCWithChildren<any> = ({children}) => {
    const {router,translate} = useService();
    const key = useMemo(()=>router.pathname.split("/"),[router.pathname]);

    return (
        <div>
            <Header/>
            <aside id="logo-sidebar"
                   className="fixed top-0 left-0 z-40 w-[260px] h-screen pt-[56px] transition-transform -translate-x-full bg-white border-r border-gray-200 sm:translate-x-0 dark:bg-gray-800 dark:border-gray-700"
                   aria-label="Sidebar">
                <div className="h-full px-3 pb-4 overflow-y-auto bg-white dark:bg-gray-800">
                    <SideBar/>
                </div>
            </aside>
            <div className="p-4 sm:ml-64 pt-20 min-h-screen ">
                {get(key,'1') && (
                    <div className={"my-3 font-bold text-neutral-700 text-3xl"}>
                        {translate.sidebar(snakeToCamel(get(key,'1')))}
                    </div>
                )}

                {children}
            </div>
        </div>
    );
};

export default Layout;
