import React, {useMemo, useState} from 'react';
import get from "lodash.get";
import useService from "@/hooks/useService";

export default function AccountTabs({tab_titles, children}: { tab_titles: Array<any>, children: React.ReactNode }) {
    const {router} = useService();
    const type = useMemo(()=>get(router,'query.type') || 'live',[get(router,'query.type')]);
    return (
        <div className='w-full'>
            <div className="mb-4">
                <ul className="flex justify-center">
                    {tab_titles.map((item:any, index:number) =>
                        <li key={index}
                            className={`w-1/2 md:w-[300px] text-center border-b ${item.id.includes(type) ? "text-white border-b-2 border-white active" : "text-normal border-normal"}`}>
                            <button
                                onClick={() => router.push({pathname:router.pathname,query:{type:item.id}},router.pathname)}
                                className={`inline-block w-auto h-full md:w-40 text-[12px] md:text-lg px-4 py-3 uppercase`}
                                aria-current="page"
                            >
                                {item.text}
                            </button>
                        </li>
                    )}
                </ul>
            </div>
            <div >
                {children}
            </div>
        </div>
    );
}
