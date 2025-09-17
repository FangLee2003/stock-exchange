import {useTranslation} from "react-i18next";
import {useRouter} from "next/router";
import i18n from "i18next";
import {toast} from "react-toastify";
import get from "lodash.get";
import * as yup from "yup";
import {useAppDispatch} from "@/store";
import {statusAccepts} from "@/config/constants";

const UseService = () => {
    // i18n
    const {t} = useTranslation("translation");
    const {
        setLocale
    } = yup;
    // redux
    const dispatch = useAppDispatch();
    // router
    const router = useRouter();
    // api
    const callApi: (callFunction: any) => Promise<{
        code: string;
        data: any;
        status: boolean,
        notify: () => void,
    }> = async (callFunction: () => any) => {
        const prefix = i18n.language === "vn" ? 'Vi' : 'En';
        const action = callFunction();
        let payload = await dispatch(action);
        if (get(payload, 'data.error') || get(payload, 'error.message')) {
            return {
                status: false,
                code: "",
                data: payload.error,
                notify: () => {
                    console.log(get(payload, 'data.error') || get(payload, 'error.message'));
                    toast.error(get(payload, 'data.error') || get(payload, 'error.message'), {
                        type: "warning",
                    })
                }
            };
        }
        const {data} = payload;
        return {
            status: statusAccepts.includes(get(data, `responseCode`)),
            code: get(data, `responseCode`),
            data,
            notify: () => {
                toast.success(get(data, `message${prefix}`), {
                    type: statusAccepts.includes(get(data, `responseCode`)) ? "success" : "error",
                });
            }
        };
    }
    return {
        t: (value: string, options?: any) => `${t(`${value}`, options)}`,
        translate: {
            user: (value: string, options?: any) => `${t(`user.${value}`, options)}`,
            treeIb: (value: string, options?: any) => `${t(`treeIb.${value}`, options)}`,
            auth: (value: string, options?: any) => `${t(`auth.${value}`, options)}`,
            validate: (value: string, options?: any) => `${t(`validate.${value}`, options)}`,
            notify: (value: string, options?: any) => `${t(`notify.${value}`, options)}`,
            table: (value: string, options?: any) => `${t(`table.${value}`, options)}`,
            form: (value: string, options?: any) => `${t(`form.${value}`, options)}`,
            header: (value: string, options?: any) => `${t(`header.${value}`, options)}`,
            sidebar: (value: string, options?: any) => `${t(`sidebar.${value}`, options)}`,
            footer: (value: string, options?: any) => `${t(`footer.${value}`, options)}`,
        },
        router,
        dispatch,
        callApi
    }
};

export default UseService;
