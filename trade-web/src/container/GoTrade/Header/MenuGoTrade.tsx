// Import necessary modules
import useService from "@/hooks/useService";
import Link from "@/UI/Link";
import PopupField from "@/UI/Popup/PopupField";
import useFormService from "@/hooks/useFormService";

import omit from "lodash.omit";
import cookies from "js-cookie";
import Logo from "@/components/Logo";
import React, {useMemo} from "react";
import HeaderLanguage from "@/container/Web/Header/Language";
import SelectLanguage from "@/components/GoTrade/SelectLanguage";
import useScreen from "@/hooks/useScreen";

export default function MenuGoTrade() {
    const {values,setValue} = useFormService();
    const {translate, router} = useService();
    const {isOpen} = values;
    const {isTable} = useScreen();
    const addItems = [
        {
            type: 'position',
            href: '/go-trade/position',
        },
        {
            type: 'history',
            href: '/go-trade/history',
        },
    ]
    const items = useMemo(()=>{
       return [
           {
               type: 'profile',
               href: '/user/profile'
           },
           {
               type: 'contact',
               href: '/about/contact',
           },
           ...(isTable ?addItems:[]),
           {
               type: 'logout',
               href: '/auth/login',
               onClick: async () => {
                   await cookies.remove("token");
                   await router.push('/auth/login')
               }
           }
       ]
    },[isTable]);
    const id = "mobile-mobile";
    const callBack = ()=>{
        setValue("isOpen",[])
    }
    return (
        <PopupField id={id}  onClick={()=>{}}>
            <button
                className="block w-full px-3 py-2 md:p-0 text-gray-700 hover:text-blue-700 flex items-center justify-between w-full md:w-auto"
            >
                <i className="bi bi-list text-white px-2"></i>
            </button>
            <div
                className="z-[100] absolute right-2 xs:w-64 flex flex-col items-center text-gray-700 text-sm mt-1 py-1 bg-trade-accent shadow rounded">
                <div className={"h-13 my-5"}>
                    <Logo className={"h-8"}/>
                </div>
                <ul className={"w-full"}>
                    {items.map((item: any, index: number) =>
                        <Link key={index} url={item.href}
                              callBack={callBack}
                              className={`w-full block px-5 py-2`} {...omit(item, ['href', 'type'])}>
                            <div className={`flex justify-start my-2 hover:text-primary   ${router.pathname.includes(item.type) ? 'text-primary' : 'text-white'}`}>
                                <label
                                    className='text-center uppercase'> {translate.header(item.type)}</label>
                            </div>
                        </Link>
                    )}
                    <div className="w-full block px-5 py-2">
                        <SelectLanguage />
                    </div>
                </ul>
            </div>
        </PopupField>
    );
}
