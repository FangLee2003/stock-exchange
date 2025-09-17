import React, {useMemo} from 'react';
import useService from "@/hooks/useService";
import {snakeToCamel} from "@/utils/help";

const Breadcrumbs = () => {
    const {router,translate} = useService();
    const bread = useMemo(()=>router.pathname.split("/").filter((item:any)=>item !==""),[router]);
    return (
        <nav
            className="relative flex w-full flex-wrap items-center justify-between "
            data-te-navbar-ref>
            <div className="flex w-full flex-wrap items-center justify-between">
                <nav className="bg-grey-light w-full rounded-md" aria-label="breadcrumb">
                    <ol className="list-reset flex">
                        {bread.map((item:any, index:number)=>{
                            return (
                                <li>
                                    <a
                                        className="text-neutral-500 hover:text-neutral-600 dark:text-neutral-200 hover:underline cursor-pointer"
                                    >{translate.sidebar(snakeToCamel(item))} {bread[index+1] ?"/":""}</a
                                    >
                                </li>
                            )
                        })}
                    </ol>
                </nav>
            </div>
        </nav>
    );
};

export default Breadcrumbs;