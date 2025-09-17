import React, {useEffect} from 'react';
import Router from 'next/router';
import {NextPageContext} from "next";
import {INextPageWithLayout} from "@/pages/_app";
import {store} from "@/store/makeStore";
import {selectCurrentToken, setCredentials} from "@/services/reducers/userReducer";
import cookies from "js-cookie";
import useGetStore from "@/hooks/useGetStore";
import useService from "@/hooks/useService";

export const redirectWithCtx = async (ctx: NextPageContext, url: string) => {
    if (ctx?.res) {
        ctx.res.writeHead(302, {Location: url});
        ctx.res.end();
    } else {
        await Router.push(url);
    }
}

/*
* Use with router which need authenticate before that router
* */
const withAuthSync = (WrappedComponent: INextPageWithLayout) => {
    const wrapper = (props:any)=>{
        const token = useGetStore(selectCurrentToken);
        const {router} = useService();
        useEffect(()=>{
            if(!cookies.get("token")){
                router.push("/auth/login");
            }
            else{
                if(!token){
                    store.dispatch(setCredentials({access_token:cookies.get("token")}));
                }
                if(props.router.state.pathname.includes("auth")){
                    router.push("/")
                }
            }
        },[token])
        if(!token) return null;
        return <WrappedComponent {...props} />;
    };
    wrapper.getLayout = WrappedComponent.getLayout ?? WrappedComponent.getLayout;

    return wrapper;
};

export default withAuthSync;
