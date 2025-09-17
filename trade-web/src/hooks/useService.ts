import {useTranslation} from "react-i18next";
import {useRouter} from "next/router";
import i18n from "i18next";
import {toast} from "react-toastify";
import get from "lodash.get";
import * as yup from "yup";
import {useAppDispatch} from "@/store";

const Accepts = ["00"]
const useService = () => {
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
        isVerifyError?: boolean,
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
                isVerifyError: false,
                data: payload.error,
                notify: (message?:string) => {
                    if(!message){
                        toast.error(get(payload, 'data.error') || get(payload, 'error.message'), {
                            type: "warning",
                        })
                    }else{
                        toast.success(message, {
                            type: "info",
                        });
                    }
                }
            };
        }

        const {data} = payload;
        return {
            status: Accepts.includes(get(data, `responseCode`)),
            code: get(data, `responseCode`),
            data,
            isVerifyError: get(data, `responseCode`) === "06",
            notify: (message?:string) => {
                if(!message){
                    toast.success(get(data, `message${prefix}`), {
                        type: Accepts.includes(get(data, `responseCode`)) ? "success" : "error",
                    });
                }else{
                    toast.success(message, {
                        type: "info",
                    });
                }
            }
        };
    }
    return {
        t: (value: string, options?: any) => `${t(`${value}`, options)}`,
        i18n,
        translate: {
            user: (value: string, options?: any) => `${t(`user.${value}`, options)}`,
            auth: (value: string, options?: any) => `${t(`auth.${value}`, options)}`,
            validate: (value: string, options?: any) => `${t(`validate.${value}`, options)}`,
            notify: (value: string, options?: any) => `${t(`notify.${value}`, options)}`,
            form: (value: string, options?: any) => `${t(`form.${value}`, options)}`,
            header: (value: string, options?: any) => `${t(`header.${value}`, options)}`,
            account: (value: string, options?: any) => `${t(`user.account.${value}`, options)}`,
            footer: (value: string, options?: any) => `${t(`footer.${value}`, options)}`,
            contact_us: (value: string, options?: any) => `${t(`contact_us.${value}`, options)}`,
            about: (value: string, options?: any) => `${t(`about.${value}`, options)}`,
            treeIb: (value: string, options?: any) => `${t(`treeIb.${value}`, options)}`,
            trade: (value: string, options?: any) => `${t(`trade.${value}`, options)}`,
            master: (value: string, options?: any) => `${t(`master.${value}`, options)}`,
        },
        router,
        dispatch,
        callApi
    }
};

export default useService;
