import React, {useEffect} from 'react';
import {sideBarOptions} from "@/container/layout.config";
import useService from "@/hooks/useService";
import Link from "@/UI/Link";
import {Menu, MenuItem, Sidebar as MySideBar, SubMenu} from 'react-pro-sidebar';
import {changeRouter, selectRouter} from "@/services/reducers/userReducer";
import useGetStore from "@/hooks/useGetStore";

const SideBar = () => {
    const {translate, router} = useService();
    const pathname = useGetStore(selectRouter);
    const  {dispatch} = useService();
    useEffect(() => {
        const handleRouteChange = (url:string, { shallow }:any) => {
            if(!shallow){
                dispatch(changeRouter(router.pathname));
            }
        };

        router.events.on('routeChangeComplete', handleRouteChange);

        return () => {
            router.events.off('routeChangeComplete', handleRouteChange);
        };
    }, [router]);
    return (
        <ul className="space-y-2 font-medium">
            <MySideBar className={"bg-white"} >
                <Menu
                    className={"bg-white"}
                >
                    {sideBarOptions.map((item, index) => {
                        let active = false;
                        if(item.children.length>0){
                            return (
                                <SubMenu defaultOpen={router.pathname.includes(item.router)} label={translate.sidebar(item.key)} icon={<div dangerouslySetInnerHTML={{__html: `${item.icon}`}}></div>}>
                                    {item.children.map((el,index)=>{
                                        active = router.pathname.includes(`${item.router}${el.router}`) || router.pathname.includes(`${el.router}`);
                                        return (
                                            <MenuItem className={active ?'bg-blue-300 text-white':''}>
                                                <Link key={index} url={`${item.router}${el.router}`}
                                                      className={`flex items-center p-2 text-gray-900 rounded-lg dark:text-white group`}>
                                                    <span className="ml-3">{translate.sidebar(el.key)}</span>
                                                </Link>
                                            </MenuItem>
                                        )
                                    })}
                                </SubMenu>
                            )
                        }
                        active = item.key ==='dashboard' ? router.pathname ==="/" :(router.pathname.includes(item.router) && item.key !=='dashboard');
                        return (
                            <MenuItem className={active ?'bg-blue-300 text-white':''}>
                                <Link key={index} url={item.router}
                                             className={`flex items-center p-2 text-gray-900 rounded-lg dark:text-white group`}>
                                    <div dangerouslySetInnerHTML={{__html: `${item.icon}`}}></div>
                                    <span className="ml-3">{translate.sidebar(item.key)}</span>
                                </Link>
                            </MenuItem>
                        )
                    })}
                </Menu>
            </MySideBar>
        </ul>
    );
};

export default SideBar;
