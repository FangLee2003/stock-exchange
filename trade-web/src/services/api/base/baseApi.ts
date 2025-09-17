import {createApi} from '@reduxjs/toolkit/query/react';
import {baseQuery} from "@/services/api/base/baseQuery";
import {TagType} from "@/types/enums";

export const tagTypes:string[]= Object.keys(TagType);
export const baseApi= {
    setup:(options: Partial<Parameters<typeof createApi>[0]>)=>{
        const api = createApi({
            reducerPath: 'baseApi',
            baseQuery: baseQuery,
            tagTypes: tagTypes,
            endpoints: (builder) => ({
            }),
            ...options
        });
        return api
    },
};
