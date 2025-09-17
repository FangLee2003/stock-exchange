// Import necessary modules
import useService from "@/hooks/useService";
import Link from "@/UI/Link";
import PopupField from "@/UI/Popup/PopupField";
import useFormService from "@/hooks/useFormService";

import omit from "lodash.omit";
import cookies from "js-cookie";
import Logo from "@/components/Logo";
import React from "react";

export default function HeaderMobileMenu() {
    const {values} = useFormService();
    const {translate, router} = useService();
    const {isOpen} = values;
    const items = [
        {
            type: 'profile',
            href: '/user/profile'
        },
        {
            type: 'tree-ib',
            href: '/user/tree-ib'
        },
        {
            type: 'contact',
            href: '/about/contact',
        },
        {
            type: 'review',
            href: '/about/review',
        },
        {
            type: 'logout',
            href: '/auth/login',
            onClick: async () => {
                await cookies.remove("token");
                await router.push('/auth/login')
            }
        }
    ];
    const id = "mobile-mobile";
    return (
        <PopupField id={id}>
            <button
                className="block w-full px-3 py-2 md:p-0 text-gray-700 hover:text-blue-700 flex items-center justify-between w-full md:w-auto"
            >
                <i style={{fontSize: 20}} className="bi bi-list"></i>
            </button>
            <div
                className="z-10 absolute overflow-y-auto right-2 xs:w-96 flex flex-col items-center text-gray-700 text-sm mt-1 py-1 bg-white border border-gray-200 shadow rounded">
                <div className={"h-13 my-5"}>
                    <Logo className={"h-8"}/>
                </div>
                <ul className={"w-full"}>
                    {items.map((item: any, index: number) =>
                        <Link key={index} url={item.href}
                              className="w-full hover:bg-gray-100 block px-5 py-2 border-b-2 last:border-0" {...omit(item, ['href', 'type'])}>
                            <div className='flex justify-center my-2'>
                                <label
                                    className='text-center uppercase'> {translate.header(item.type)}</label>
                            </div>
                        </Link>
                    )}
                </ul>
            </div>
        </PopupField>
    );
}
