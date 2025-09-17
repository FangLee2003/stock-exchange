import {BaseQueryFn, FetchArgs, FetchBaseQueryError} from "@reduxjs/toolkit/dist/query/react";
import {setCredentials} from "@/services/reducers/userReducer";

const BASE_URL = process.env.BASE_URL as string;

export const baseQuery: BaseQueryFn<
    string | FetchArgs,
    unknown,
    FetchBaseQueryError
> = async (args, api, extraOptions) => {
    // @ts-ignore
    const {method, url, body} = args;
    var myHeaders = new Headers();
    myHeaders.append("Content-Type", `application/json`);
    // @ts-ignore
    let token = api.getState().user.token;
    let raw = body
    if (token !== null) {
        myHeaders.append("Authorization", `Bearer ${token}`);
        raw = JSON.stringify(body);
    }
    var requestOptions = {
        method,
        headers: myHeaders,
        body: raw,
        redirect: 'follow',
    };
    //@ts-ignore
    const result = await fetch(`${BASE_URL}/${url}`, {...requestOptions});
    if (result.status === 401) {
        api.dispatch(setCredentials({access_token: ""}));
    }
    return {data: await result.json()}
}
