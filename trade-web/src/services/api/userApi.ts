import {IChangePasswordPayload, IGenericResponse, IUploadAvatarPayload, IUserBasic, IUserProfile} from "src/types";
import {checkAccepts} from "@/utils/help";
import Router from "next/router";
import {isEmpty} from "@firebase/util";
import {baseApi} from "@/services/api/base/baseApi";

export const userApi = baseApi.setup({
    reducerPath:"userApi"
}).injectEndpoints({
    endpoints: (builder) => ({
        getProfile: builder.mutation<IGenericResponse<any>, null>({
            query() {
                return {
                    url: 'user/get-user-profile',
                    method: 'GET',
                };
            },
            transformResponse(result: any, meta: any, arg: any) {
                if (Router.pathname === "/") {
                    const type = Router.query?.type || 'live';
                    const groups = !result.data?.transactionAccounts ? [] : result.data.transactionAccounts.filter((item: any) => item.groupType.toLowerCase() === type);
                    if (isEmpty(groups)) {
                        Router.push({pathname: "/account/addition", query: {type}}, "/account/addition");
                    }

                }
                if (checkAccepts(result)) {
                    return {
                        ...result,
                        data: {
                            ...result.data,
                            ...arg,
                        }
                    }
                }
            }
        }),
        updateProfile: builder.mutation<IGenericResponse<any>,
            IUserProfile>({
            query(data) {
                return {
                    url: 'user/update-user-profile',
                    method: 'POST',
                    body: data,
                };
            },
        }),
        updateBasicUser: builder.mutation<IGenericResponse<any>,
            Partial<IUserBasic>>({
            query(data) {
                return {
                    url: 'user/change-basic-information',
                    method: 'POST',
                    body: data,
                };
            },
        }),
        uploadAvatar: builder.mutation<IGenericResponse<any>, IUploadAvatarPayload>({
            query(data) {
                return {
                    url: 'user/upload-avatar',
                    method: 'POST',
                    body: data,
                };
            },
        }),
        changePassword: builder.mutation<IGenericResponse<any>, IChangePasswordPayload>({
            query(data) {
                return {
                    url: 'user/change-password',
                    method: 'POST',
                    body: data,
                };
            },
        }),
    }),
});

export const {
    getProfile, updateProfile
} = userApi.endpoints;
