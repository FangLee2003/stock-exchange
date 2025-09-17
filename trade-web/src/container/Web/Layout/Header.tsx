import React, {useMemo, useState} from "react";
import HeaderNotification from "@/container/Web/Header/Notification";
import useService from "@/hooks/useService";
import Logo from "@/components/Logo";
import styles from './Layout.module.scss'
import useGetStore from "@/hooks/useGetStore";
import {selectUserBasic, selectUserProfile} from "@/services/reducers/userReducer";
import HeaderLanguage from "@/container/Web/Header/Language";
import HeaderMobileMenu from "@/container/Web/Header/MobileMenu";
import Link from "@/UI/Link";
import PopupProvider from "@/UI/Popup/PopupProvider";
import DropDown from "@/UI/DropDown";

export default function Header() {
    const [isOpen, setIsOpen] = useState(false);
    const {t, translate, router, i18n} = useService();
    const user = useGetStore(selectUserBasic);
    const profile = useGetStore(selectUserProfile);
    const hasIdProfile = useMemo(()=>Boolean(profile?.id),[profile]);
    const status = useMemo(()=>profile?.verifyIdentity,[profile]);
    const menu_items = [
        {
            ...(user ? {text: user ? user.email : "",} : {}),
            key: 'profile',
            href: '/user/profile',
            image: '/user.png'
        },
        {
            key: 'tree-ib',
            href: '/user/tree-ib',
            image: '/handshake.png'
        },
        {
            key: 'tradingCopy',
            href: '/copy-trading',
            image: '/copy.png'
        },
    ]

    return (
        <header className={styles["l-header"]}>
            <PopupProvider>
                <div className={styles["l-header__container"]}>
                    <Link url="/" className="flex">
                        <Logo className="h-8 w-auto"/>
                    </Link>

                    <nav className={"md:block md:w-auto"} id="mobile-menu">
                        <ul className="flex-row flex md:space-x-8 md:mt-0 md:text-sm md:font-medium items-center">
                            {menu_items.map((item: any, index: number) => {
                                return (
                                    <li key={index} className={"max_md:hidden"}>
                                        {item.submenu ? (<DropDown name={item.text} items={item.submenu}/>) : (
                                            <a
                                                role={"button"}
                                                onClick={() => {
                                                    router.push(item.href)
                                                }}
                                                className={`flex gap-1 md:bg-transparent text-gray-700 ${router.pathname.includes(item.key) ? 'text-primary' : ''} md:hover:text-primary block pl-3 pr-4 py-2 md:p-0 rounded focus:outline-none`}
                                                aria-current="page"
                                            >
                                                {item.image && <img src={item.image} className="h-5 w-auto"/>}
                                                {item.text ?? translate.header(item.key)}
                                                {(item.key ==="profile" && profile) ? <div className={"text-accent"}>{status ==="APPROVE" ?<i className="bi bi-check-circle-fill text-secondary"></i>:translate.header(!hasIdProfile?"notVerify":(status ==="REJECT" ?status:"notVerify"))}</div>:null}
                                            </a>)}
                                    </li>
                                )
                            })}

                            <li className={""}>
                                <HeaderLanguage/>
                            </li>
                            <li className={"max_md:hidden"}>
                                <HeaderNotification/>
                            </li>
                            <li>
                                <HeaderMobileMenu/>
                            </li>
                        </ul>
                    </nav>
                </div>
            </PopupProvider>
        </header>
    )
}
