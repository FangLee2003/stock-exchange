import React, {useEffect, useState} from 'react';
import Router from 'next/router';
import {NextPageContext} from "next";
import {INextPageWithLayout} from "@/pages/_app";
import {selectCurrentToken, selectUserBasic, setCredentials} from "@/services/reducers/userReducer";
import cookies from "js-cookie";
import useGetStore from "@/hooks/useGetStore";
import useService from "@/hooks/useService";
import {store} from "@/store/makeStore";
import useUserApi from "@/hooks/useUserApi";

export const redirectWithCtx = async (ctx: NextPageContext, url: string) => {
    if (ctx?.res) {
        ctx.res.writeHead(302, {Location: url});
        ctx.res.end();
    } else {
        await Router.push(url);
    }
}

/*
* Use with router otp
* */
const withAuthSync:any = (WrappedComponent: INextPageWithLayout) => {
    const wrapper = (props: any) => {
        // eslint-disable-next-line
        const user: any = useGetStore(selectUserBasic);
        // eslint-disable-next-line
        const {router} = useService();
        // eslint-disable-next-line
        useEffect(()=>{
            if(!user?.email){
                router.push("/auth/login");
            }
        },[user])
        if(!user?.email) return null;
        return <WrappedComponent {...props} />;
    };
    wrapper.getLayout = WrappedComponent.getLayout ?? WrappedComponent.getLayout;

    return wrapper;
};

export default withAuthSync;
