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
import get from "lodash.get";
import {getProfile} from "@/services/api/userApi";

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
    const wrapper = (props: any) => {
        // eslint-disable-next-line
        const [isWait,setIsWait] = useState(false);
        // eslint-disable-next-line
        const {getProfile} = useUserApi()
        // eslint-disable-next-line
        const token = useGetStore(selectCurrentToken);
        // eslint-disable-next-line
        const basic = useGetStore(selectUserBasic);
        // eslint-disable-next-line
        const {router} = useService();

        // eslint-disable-next-line
        useEffect(() => {
            if (!cookies.get("token")) {
                router.push("/auth/login");
            } else {
                if (!token) {
                    // @ts-ignore
                    store.dispatch(setCredentials({access_token: cookies.get("token")}));
                }
                if (router.pathname.includes("auth")) {
                    router.push("/");
                }
                setIsWait(true);
            }
            if ((token && !isWait) || (token &&  !get(basic,'verifyOTP'))) {
                // @ts-ignore
                store.dispatch(getProfile.initiate());
            }
        }, [token]);
        if(!isWait) return null;
        return <WrappedComponent {...props} />;
    };
    wrapper.getLayout = WrappedComponent.getLayout ?? WrappedComponent.getLayout;

    return wrapper;
};

export default withAuthSync;
